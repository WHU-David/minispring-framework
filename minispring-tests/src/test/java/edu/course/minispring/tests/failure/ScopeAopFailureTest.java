package edu.course.minispring.tests.failure;

import edu.course.minispring.annotation.Destroy;
import edu.course.minispring.annotation.Monitored;
import edu.course.minispring.context.MiniApplicationContext;
import edu.course.minispring.exception.ContainerClosedException;
import edu.course.minispring.exception.ProxyCreationException;
import org.junit.jupiter.api.Test;

import static edu.course.minispring.scope.ScopeType.SINGLETON;
import static org.junit.jupiter.api.Assertions.*;

/**
 * F04、F05：容器关闭后的查找，以及缺少接口时的代理失败。
 */
public class ScopeAopFailureTest {
    public static class Attempts {
        int created;
        int destroyed;
    }

    public record NoInterface(Attempts attempts) {
        public NoInterface {
            attempts.created++;
        }

        @Monitored public void businessMethod() {}

        @Destroy public void destroy() {
            attempts.destroyed++;
        }
    }

    @Test void f04_closedContextRejectsLookupByNameAndType() {
        try (var context = new MiniApplicationContext(message -> {})) {
            context.register("attempts", Attempts.class, SINGLETON);
            context.start();
            assertInstanceOf(Attempts.class, context.getBean("attempts"));
            context.close();
            assertThrows(ContainerClosedException.class, () -> context.getBean("attempts"));
            assertThrows(ContainerClosedException.class, () -> context.getBean(Attempts.class));
        }
    }

    @Test void f05_monitoredClassWithoutInterfaceFailsAndIsNeverCached() {
        try (var context = new MiniApplicationContext(message -> {})) {
            context.register("noInterface", NoInterface.class, SINGLETON);
            context.register("attempts", Attempts.class, SINGLETON);
            context.start();
            var attempts = context.getBean(Attempts.class);
            for (int index = 0; index < 2; index++) {
                var failure = assertThrows(ProxyCreationException.class, () -> context.getBean("noInterface"));
                assertTrue(failure.getMessage().contains("'noInterface'"));
                assertTrue(failure.getMessage().contains("requires an interface"));
            }
            assertEquals(2, attempts.created);
            context.close();
            assertEquals(0, attempts.destroyed);
        }
    }
}
