package edu.course.minispring.tests.framework;

import edu.course.minispring.annotation.Monitored;
import edu.course.minispring.aop.trace.TraceSink;
import edu.course.minispring.context.MiniApplicationContext;
import edu.course.minispring.exception.InvalidBeanDefinitionException;
import edu.course.minispring.tests.support.ManagedContexts;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static edu.course.minispring.scope.ScopeType.SINGLETON;
import static org.junit.jupiter.api.Assertions.*;

public class AopTest {
    private static final List<String> INVOCATION_TRACE =
            List.of("log-enter", "timer-start", "target", "timer-end", "log-exit");

    interface Operations {
        String greet(String name);
        void fail();
        int hits();
        String greetInternally(String name);
    }

    public static class Calls {
        final List<String> trace = new ArrayList<>();
        final List<Long> timings = new ArrayList<>();
        final IllegalStateException failure = new IllegalStateException("target failed");
        int count;

    }

    public static class Service implements Operations {
        private final Calls calls;

        protected Service(Calls calls) {
            this.calls = calls;
        }

        @Override @Monitored public String greet(String name) {
            calls.count++;
            calls.trace.add("target");
            return "Hello " + name;
        }

        @Override @Monitored public void fail() {
            calls.count++;
            calls.trace.add("target");
            throw calls.failure;
        }

        @Override public int hits() {
            return calls.count;
        }

        @Override public String greetInternally(String name) {
            return greet(name);
        }

        @Override @Monitored public String toString() {
            return "service";
        }
    }

    public static class InheritedService extends Service {
        public InheritedService(Calls calls) {
            super(calls);
        }
    }

    public record Client(Operations operations) {
        public String greet(String name) {
            return operations.greet(name);
        }
    }

    @Test void t09_annotatedCallsReturnResultAndGetFreshInvocationState() {
        try (var context = context()) {
            var calls = context.getBean(Calls.class);
            var operations = context.getBean(Operations.class);
            assertEquals("Hello Lin", operations.greet("Lin"));
            assertEquals(INVOCATION_TRACE, calls.trace);
            assertEquals(1, operations.hits());
            assertEquals("service", operations.toString());
            assertTrue(operations.equals(operations));
            assertFalse(operations.equals(new Object()));
            assertEquals(System.identityHashCode(operations), operations.hashCode());
            assertEquals(INVOCATION_TRACE, calls.trace);

            calls.trace.clear();
            assertEquals("Hello Wu", operations.greet("Wu"));
            assertEquals(INVOCATION_TRACE, calls.trace);
            assertEquals(2, operations.hits());
            assertEquals(2, calls.timings.size());
            assertTrue(calls.timings.stream().allMatch(nanos -> nanos >= 0));

            calls.trace.clear();
            assertEquals("Hello Zhao", operations.greetInternally("Zhao"));
            assertEquals(List.of("target"), calls.trace);
        }
    }

    @Test void t10_originalFailurePropagatesAfterBothInterceptorsExit() {
        try (var context = context()) {
            var calls = context.getBean(Calls.class);
            var operations = context.getBean(Operations.class);
            assertSame(calls.failure, assertThrows(IllegalStateException.class, operations::fail));
            assertEquals(INVOCATION_TRACE, calls.trace);
            assertEquals(1, calls.timings.size());
            assertEquals(1, operations.hits());

            calls.trace.clear();
            assertEquals("Hello Lin", operations.greet("Lin"));
            assertEquals(INVOCATION_TRACE, calls.trace);
        }
    }

    @Test void t11_constructorInjectionReceivesTheProxyAndConcreteLookupReportsTypeError() {
        try (var context = context()) {
            var client = context.getBean(Client.class);
            assertSame(context.getBean(Operations.class), client.operations());
            assertEquals("Hello Lin", client.greet("Lin"));
            assertEquals(INVOCATION_TRACE, context.getBean(Calls.class).trace);
            var failure = assertThrows(InvalidBeanDefinitionException.class,
                    () -> context.getBean(InheritedService.class));
            assertTrue(failure.getMessage().contains("service"));
            assertTrue(failure.getMessage().contains(InheritedService.class.getName()));
        }
    }

    private static MiniApplicationContext context() {
        class RecordingTrace implements TraceSink {
            private Calls calls;

            @Override public void log(String message) {
                calls.trace.add(message);
            }

            @Override public void log(String message, long elapsedNanos) {
                log(message);
                calls.timings.add(elapsedNanos);
            }
        }

        var trace = new RecordingTrace();
        var context = ManagedContexts.withTrace(trace);
        context.register("calls", Calls.class, SINGLETON);
        context.register("service", InheritedService.class, SINGLETON);
        context.register("client", Client.class, SINGLETON);
        context.start();
        trace.calls = context.getBean(Calls.class);
        return context;
    }
}
