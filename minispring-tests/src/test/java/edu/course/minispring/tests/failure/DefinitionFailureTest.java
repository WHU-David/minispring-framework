package edu.course.minispring.tests.failure;

import edu.course.minispring.exception.*;
import org.junit.jupiter.api.Test;
import static edu.course.minispring.tests.framework.ContainerTest.context;
import static edu.course.minispring.scope.ScopeType.SINGLETON;
import static org.junit.jupiter.api.Assertions.*;

/**
 * F01–F03：重复注册、缺失 Bean 与非法构造器定义。
 */
public class DefinitionFailureTest {
    public static class Multiple {
        public Multiple() {}
        public Multiple(String arg) {}
    }

    @Test void f01_duplicateRegistrationIsRejected() {
        try (var ctx = context()) {
            ctx.register("one", Object.class, SINGLETON);
            assertThrows(DuplicateBeanException.class, () -> ctx.register("one", Multiple.class, SINGLETON));
            ctx.start();
            assertEquals(Object.class, ctx.getBean("one").getClass());
        }
    }

    @Test void f02_missingBeanReportsNameAndType() {
        try (var ctx = context()) {
            ctx.start();
            assertTrue(assertThrows(BeanNotFoundException.class, () -> ctx.getBean("missing"))
                    .getMessage().contains("missing"));
            assertTrue(assertThrows(BeanNotFoundException.class, () -> ctx.getBean(Runnable.class))
                    .getMessage().contains("java.lang.Runnable"));
        }
    }

    @Test void f03_multiplePublicConstructorsAreReported() {
        try (var ctx = context()) {
            ctx.register("multiple", Multiple.class, SINGLETON);
            ctx.start();
            String message = assertThrows(InvalidBeanDefinitionException.class,
                    () -> ctx.getBean("multiple")).getMessage();
            assertTrue(message.contains("Multiple()"));
            assertTrue(message.contains("Multiple(java.lang.String)"));
        }
    }
}
