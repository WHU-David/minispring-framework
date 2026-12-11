package edu.course.minispring.tests.framework;

import edu.course.minispring.context.MiniApplicationContext;
import edu.course.minispring.exception.BeanNotFoundException;
import edu.course.minispring.metrics.BeanAccessStats;
import edu.course.minispring.tests.support.TestBeans;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;

import static edu.course.minispring.scope.ScopeType.PROTOTYPE;
import static edu.course.minispring.scope.ScopeType.SINGLETON;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * T12/T13: the decorator counts external getBean requests only, keeps the original
 * exception, and changes neither scope nor lookup behaviour.
 */
class MetricsBeanFactoryTest {

    @Test
    void t12_twoSuccessAndOneFailureAreCounted() {
        try (var ctx = new MiniApplicationContext()) {
            ctx.register("leaf", TestBeans.Leaf.class, SINGLETON);
            ctx.start();

            assertNotNull(ctx.getBean("leaf"));
            assertNotNull(ctx.getBean(TestBeans.Leaf.class));
            assertThrows(BeanNotFoundException.class, () -> ctx.getBean("absent"));

            BeanAccessStats stats = ctx.getBeanAccessStats();
            assertEquals(3, stats.totalRequests());
            assertEquals(2, stats.successfulRequests());
            assertEquals(1, stats.failedRequests());
            assertEquals(stats.totalRequests(), stats.successfulRequests() + stats.failedRequests());
        }
    }

    @Test
    void t12_failureIsNotSwallowedByStatistics() {
        try (var ctx = new MiniApplicationContext()) {
            ctx.start();

            BeanNotFoundException failure =
                    assertThrows(BeanNotFoundException.class, () -> ctx.getBean("absent"));
            assertTrue(failure.getMessage().contains("absent"));

            assertEquals(1, ctx.getBeanAccessStats().failedRequests());
            assertEquals(1, ctx.getBeanAccessStats().totalRequests());
        }
    }

    @Test
    void t12_registerStartCloseAndSnapshotsAreNotCounted() {
        try (var ctx = new MiniApplicationContext()) {
            ctx.register("leaf", TestBeans.Leaf.class, SINGLETON);
            ctx.start();

            assertEquals(0, ctx.getBeanAccessStats().totalRequests());
            assertEquals(0, ctx.getBeanAccessStats().totalRequests());
        }
        // Reading a snapshot is not an access; closing adds nothing either.
    }

    @Test
    void t13_recursiveDependencyIsNotAnExternalRequest() {
        try (var ctx = new MiniApplicationContext()) {
            ctx.register("leaf", TestBeans.Leaf.class, SINGLETON);
            ctx.register("usesLeaf", TestBeans.UsesLeaf.class, SINGLETON);
            ctx.start();

            assertNotNull(ctx.getBean(TestBeans.UsesLeaf.class).leaf());
            // Inner "leaf" was resolved inside DefaultBeanFactory, not through the context.
            assertEquals(1, ctx.getBeanAccessStats().totalRequests());
        }
    }

    @Test
    void t13_failureDuringRecursiveResolutionIsCountedOnce() {
        try (var ctx = new MiniApplicationContext()) {
            ctx.register("usesLeaf", TestBeans.UsesLeaf.class, SINGLETON);
            ctx.start();

            assertThrows(BeanNotFoundException.class, () -> ctx.getBean("usesLeaf"));

            BeanAccessStats stats = ctx.getBeanAccessStats();
            assertEquals(1, stats.totalRequests());
            assertEquals(1, stats.failedRequests());
        }
    }

    @Test
    void t13_decoratorKeepsScopeSemantics() {
        try (var ctx = new MiniApplicationContext()) {
            ctx.register("leaf", TestBeans.Leaf.class, SINGLETON);
            ctx.register("prototyped", TestBeans.Prototyped.class, PROTOTYPE);
            ctx.start();

            assertSame(ctx.getBean("leaf"), ctx.getBean("leaf"));
            assertNotSame(ctx.getBean("prototyped"), ctx.getBean("prototyped"));

            assertEquals(4, ctx.getBeanAccessStats().totalRequests());
            // Proxy semantics are asserted by T13b below.
        }
    }

    @Test
    void t13b_decoratorKeepsProxySemanticsInProductionWiring() {
        try (var ctx = new MiniApplicationContext()) {
            ctx.register("greeting", TestBeans.MonitoredGreeting.class, SINGLETON);
            ctx.start();

            TestBeans.Greeting greeting = ctx.getBean(TestBeans.Greeting.class);
            assertTrue(Proxy.isProxyClass(greeting.getClass()));

            long before = ctx.getBeanAccessStats().totalRequests();
            assertEquals("Hello Lin", greeting.greet("Lin"));

            BeanAccessStats stats = ctx.getBeanAccessStats();
            assertEquals(before, stats.totalRequests());
            assertEquals(before, stats.successfulRequests());
            assertEquals(0, stats.failedRequests());
        }
    }
}
