package edu.course.minispring.tests.framework;

import edu.course.minispring.annotation.Qualifier;
import edu.course.minispring.context.MiniApplicationContext;
import edu.course.minispring.exception.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static edu.course.minispring.scope.ScopeType.SINGLETON;

/**
 * T01、T04–T07：注册与查找、构造器注入、{@code @Qualifier} 选择与循环依赖。
 */
public class ContainerTest {
    public static MiniApplicationContext context() {
        return new MiniApplicationContext(message -> {});
    }

    interface Port {}
    public static class First implements Port {}
    public static class Second implements Port {}
    public record Client(Port port) {}
    public record Selected(@Qualifier("second") Port port) {}
    public record Missing(@Qualifier("absent") Port port) {}
    public record Wrong(@Qualifier("wrong") Port port) {}
    public record A(B b) {}
    public record B(A a) {}
    public static class Flaky {
        static int attempts;
        public Flaky() {
            if (++attempts == 1) throw new IllegalArgumentException("first attempt");
        }
    }

    @Test void t01_lookupByNameAndInterfaceType() {
        try (var ctx = context()) {
            ctx.register("first", First.class, SINGLETON);
            assertThrows(IllegalStateException.class, () -> ctx.getBean("first"));
            ctx.start();
            ctx.start();
            assertSame(ctx.getBean("first"), ctx.getBean(Port.class));
            assertThrows(IllegalStateException.class, () -> ctx.register("late", Second.class, SINGLETON));
        }
    }

    @Test void t04_constructorDependencyIsInjected() {
        try (var ctx = context()) {
            ctx.register("client", Client.class, SINGLETON);
            ctx.register("first", First.class, SINGLETON);
            ctx.start();
            assertSame(ctx.getBean(Client.class).port(), ctx.getBean("first"));
        }
    }

    @Test void t05_ambiguousTypeWithoutQualifierIsReported() {
        try (var ctx = context()) {
            ctx.register("first", First.class, SINGLETON);
            ctx.register("second", Second.class, SINGLETON);
            ctx.register("client", Client.class, SINGLETON);
            ctx.start();
            assertThrows(AmbiguousBeanException.class, () -> ctx.getBean(Client.class));
        }
    }

    @Test void t06_qualifierSelectsByNameAndRejectsMismatch() {
        try (var ctx = context()) {
            ctx.register("first", First.class, SINGLETON);
            ctx.register("second", Second.class, SINGLETON);
            ctx.register("chosen", Selected.class, SINGLETON);
            ctx.register("missing", Missing.class, SINGLETON);
            ctx.register("wrong", Wrong.class, SINGLETON);
            ctx.start();
            assertSame(ctx.getBean("second"), ctx.getBean(Selected.class).port());
            assertThrows(BeanNotFoundException.class, () -> ctx.getBean(Missing.class));
            assertThrows(InvalidBeanDefinitionException.class, () -> ctx.getBean(Wrong.class));
        }
    }

    @Test void t07_circularPathIsReportedAndCreationPathResets() {
        try (var ctx = context()) {
            ctx.register("a", A.class, SINGLETON);
            ctx.register("b", B.class, SINGLETON);
            ctx.register("flaky", Flaky.class, SINGLETON);
            Flaky.attempts = 0;
            ctx.start();
            assertEquals(0, Flaky.attempts);
            for (int i = 0; i < 2; i++) {
                assertTrue(assertThrows(CircularDependencyException.class,
                        () -> ctx.getBean("a")).getMessage().contains("a -> b -> a"));
            }
            assertInstanceOf(IllegalArgumentException.class,
                    assertThrows(BeanCreationException.class, () -> ctx.getBean("flaky")).getCause());
            assertSame(ctx.getBean("flaky"), ctx.getBean("flaky"));
            assertEquals(2, Flaky.attempts);
        }
    }
}
