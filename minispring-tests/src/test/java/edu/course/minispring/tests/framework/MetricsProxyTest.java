package edu.course.minispring.tests.framework;

import edu.course.minispring.annotation.Monitored;
import edu.course.minispring.exception.InvalidBeanDefinitionException;
import edu.course.minispring.tests.support.RecordingTraceSink;
import edu.course.minispring.tests.support.TestContexts;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.List;

import static edu.course.minispring.scope.ScopeType.PROTOTYPE;
import static edu.course.minispring.scope.ScopeType.SINGLETON;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * T13b: the metrics decorator must not change proxy or scope semantics.
 *
 * <p>Every assertion here compares behaviour with the decorator installed against the
 * contract T09/T11 already pinned down: same cached proxy for a singleton, a fresh proxy
 * per prototype request, the four-segment interceptor trace, and a clear type error when
 * a proxied bean is requested by its implementation class.</p>
 */
class MetricsProxyTest {

    private static final List<String> TRACE =
            List.of("log-enter", "timer-start", "timer-end", "log-exit");

    interface Greeter {
        String greet(String name);
    }

    public static class GreeterImpl implements Greeter {
        private int calls;

        @Override
        @Monitored
        public String greet(String name) {
            calls++;
            return "hi " + name;
        }
    }

    @Test
    void t13b_decoratorKeepsSingletonProxyIdentityAndTracesEveryCall() {
        var trace = new RecordingTraceSink();
        try (var ctx = TestContexts.managedWithMetrics(trace)) {
            ctx.register("greeter", GreeterImpl.class, SINGLETON);
            ctx.start();

            Greeter first = ctx.getBean(Greeter.class);
            Greeter second = ctx.getBean(Greeter.class);

            assertTrue(Proxy.isProxyClass(first.getClass()), "exposed object must stay a JDK proxy");
            assertSame(first, second, "decorator must not replace or re-create the cached proxy");
            assertEquals(2, ctx.getBeanAccessStats().totalRequests());

            trace.clear();
            assertEquals("hi Lin", first.greet("Lin"));
            assertEquals(TRACE, trace.lines());
        }
    }

    @Test
    void t13b_decoratorDoesNotCachePrototypeProxies() {
        var trace = new RecordingTraceSink();
        try (var ctx = TestContexts.managedWithMetrics(trace)) {
            ctx.register("greeter", GreeterImpl.class, PROTOTYPE);
            ctx.start();

            Greeter first = ctx.getBean(Greeter.class);
            Greeter second = ctx.getBean(Greeter.class);

            assertNotSame(first, second, "prototype requests must keep returning new objects");
            assertEquals(2, ctx.getBeanAccessStats().totalRequests());
            assertEquals(0, ctx.getBeanAccessStats().failedRequests());

            trace.clear();
            first.greet("Lin");
            second.greet("Wu");
            assertEquals(8, trace.lines().size(), "both prototypes must be intercepted");
            assertEquals(TRACE, trace.lines().subList(0, 4));
            assertEquals(TRACE, trace.lines().subList(4, 8));
        }
    }

    @Test
    void t13b_concreteTypeLookupStillReportsClearTypeError() {
        var trace = new RecordingTraceSink();
        try (var ctx = TestContexts.managedWithMetrics(trace)) {
            ctx.register("greeter", GreeterImpl.class, SINGLETON);
            ctx.start();
            ctx.getBean(Greeter.class);

            InvalidBeanDefinitionException failure = assertThrows(InvalidBeanDefinitionException.class,
                    () -> ctx.getBean(GreeterImpl.class));
            assertTrue(failure.getMessage().contains("greeter"));
            assertTrue(failure.getMessage().contains(GreeterImpl.class.getName()));

            assertEquals(2, ctx.getBeanAccessStats().totalRequests());
            assertEquals(1, ctx.getBeanAccessStats().failedRequests());
        }
    }
}
