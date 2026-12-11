package edu.course.minispring.tests.framework;

import edu.course.minispring.annotation.Destroy;
import edu.course.minispring.annotation.Init;
import edu.course.minispring.annotation.Monitored;
import edu.course.minispring.context.MiniApplicationContext;
import edu.course.minispring.exception.BeanCreationException;
import edu.course.minispring.exception.ContainerClosedException;
import edu.course.minispring.exception.LifecycleException;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;

import static edu.course.minispring.scope.ScopeType.PROTOTYPE;
import static edu.course.minispring.scope.ScopeType.SINGLETON;
import static org.junit.jupiter.api.Assertions.*;

/**
 * T02、T03、T08：作用域身份、初始化与逆序销毁、失败回调的处理。
 */
public class ScopeLifecycleTest {
    interface ResourcePort {
        Events events();
    }

    public static class Events {
        final List<String> steps = new ArrayList<>();
        final IllegalArgumentException initFailure = new IllegalArgumentException("first init");
        int attempts;
    }

    public static class Resource implements ResourcePort {
        private final Events events;

        public Resource(Events events) {
            this.events = events;
            events.steps.add("construct resource");
        }

        @Init public void init() {
            events.steps.add("init resource");
        }

        @Destroy public void destroy() {
            events.steps.add("destroy resource");
        }

        @Override @Monitored public Events events() {
            return events;
        }
    }

    public record Client(ResourcePort resource) {
        @Init public void init() {
            resource.events().steps.add("init client");
        }

        @Destroy public void destroy() {
            resource.events().steps.add("destroy client");
            throw new IllegalStateException("client failed");
        }
    }

    public record Dependent(Client client, Events events) {
        @Destroy public void destroy() {
            events.steps.add("destroy dependent");
            throw new IllegalStateException("dependent failed");
        }
    }

    public record Temporary(ResourcePort resource) {
        @Init public void init() {
            resource.events().steps.add("init temporary");
        }

        @Destroy public void destroy() {
            resource.events().steps.add("destroy temporary");
        }
    }

    public record Flaky(Events events) {
        @Init public void init() {
            if (++events.attempts == 1) {
                throw events.initFailure;
            }
        }

        @Destroy public void destroy() {
            events.steps.add("destroy flaky");
        }
    }

    public static class InvalidInit {
        @Init private void init() {}
    }

    public static class InvalidDestroy {
        @Destroy public void destroy(String argument) {}
    }

    @Test void t02_singletonCachesExposedProxyPerContext() {
        try (var context = resourceContext(); var other = resourceContext()) {
            context.start();
            other.start();
            Events events = context.getBean(Events.class);
            assertTrue(events.steps.isEmpty());
            ResourcePort resource = context.getBean(ResourcePort.class);
            assertTrue(Proxy.isProxyClass(resource.getClass()));
            assertSame(resource, context.getBean("resource"));
            assertNotSame(resource, other.getBean(ResourcePort.class));
            assertEquals(List.of("construct resource", "init resource"), events.steps);
        }
    }

    @Test void t03_prototypesInitializeEachTimeAndReuseSingletonDependency() {
        try (var context = resourceContext()) {
            context.register("temporary", Temporary.class, PROTOTYPE);
            context.start();
            Events events = context.getBean(Events.class);
            var first = context.getBean(Temporary.class);
            var second = (Temporary) context.getBean("temporary");
            assertNotSame(first, second);
            assertSame(first.resource(), second.resource());
            assertSame(first.resource(), context.getBean(ResourcePort.class));
            context.close();
            assertEquals(List.of("construct resource", "init resource", "init temporary",
                    "init temporary", "destroy resource"), events.steps);
        }
    }

    @Test void t08_closeDestroysOriginalTargetsInReverseOrderAndReportsAllFailures() {
        try (var context = new MiniApplicationContext(message -> {})) {
            context.register("dependent", Dependent.class, SINGLETON);
            context.register("client", Client.class, SINGLETON);
            context.register("resource", Resource.class, SINGLETON);
            context.register("events", Events.class, SINGLETON);
            context.start();
            Events events = context.getBean(Dependent.class).events();
            LifecycleException failure = assertThrows(LifecycleException.class, context::close);
            Throwable[] errors = failure.getSuppressed();
            assertEquals(2, errors.length);
            assertTrue(errors[0].getMessage().contains("dependent"));
            assertEquals("dependent failed", errors[0].getCause().getMessage());
            assertTrue(errors[1].getMessage().contains("client"));
            assertEquals("client failed", errors[1].getCause().getMessage());
            assertDoesNotThrow(context::close);
            assertThrows(ContainerClosedException.class, () -> context.getBean("resource"));
            assertEquals(List.of("construct resource", "init resource", "init client",
                    "destroy dependent", "destroy client", "destroy resource"), events.steps);
        }
    }

    @Test void t08_failedInitCanRetryAndOnlySuccessfulTargetIsDestroyed() {
        try (var context = new MiniApplicationContext(message -> {})) {
            context.register("flaky", Flaky.class, SINGLETON);
            context.register("events", Events.class, SINGLETON);
            context.start();
            Events events = context.getBean(Events.class);
            var failure = assertThrows(BeanCreationException.class, () -> context.getBean("flaky"));
            assertTrue(failure.getMessage().contains("flaky"));
            assertSame(events.initFailure, failure.getCause());
            assertSame(context.getBean(Flaky.class), context.getBean("flaky"));
            assertEquals(2, events.attempts);
            context.close();
            assertEquals(List.of("destroy flaky"), events.steps);
        }
    }

    @Test void t08_invalidLifecycleSignaturesReportBeanAndAnnotation() {
        try (var context = new MiniApplicationContext(message -> {})) {
            context.register("invalidInit", InvalidInit.class, SINGLETON);
            context.register("invalidDestroy", InvalidDestroy.class, PROTOTYPE);
            context.start();
            var init = assertThrows(LifecycleException.class, () -> context.getBean("invalidInit"));
            var destroy = assertThrows(LifecycleException.class, () -> context.getBean("invalidDestroy"));
            assertTrue(init.getMessage().contains("'invalidInit' @Init"));
            assertTrue(destroy.getMessage().contains("'invalidDestroy' @Destroy"));
        }
    }

    @Test void t08_defaultContextAlsoDestroysInitializedSingletons() {
        Events events;
        try (var context = new MiniApplicationContext()) {
            context.register("events", Events.class, SINGLETON);
            context.register("resource", Resource.class, SINGLETON);
            context.start();
            events = context.getBean(Events.class);
            assertTrue(Proxy.isProxyClass(context.getBean(ResourcePort.class).getClass()));
        }
        assertEquals(List.of("construct resource", "init resource", "destroy resource"), events.steps);
    }

    private static MiniApplicationContext resourceContext() {
        var context = new MiniApplicationContext(message -> {});
        context.register("events", Events.class, SINGLETON);
        context.register("resource", Resource.class, SINGLETON);
        return context;
    }
}
