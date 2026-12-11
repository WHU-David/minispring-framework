package edu.course.minispring.tests.support;

import edu.course.minispring.annotation.Monitored;

/**
 * Minimal beans for framework tests. They carry no business meaning; each one isolates
 * one container rule.
 */
public final class TestBeans {

    private TestBeans() {
    }

    /** No dependencies. Used for lookup, singleton identity and prototype identity. */
    public static class Leaf {
    }

    /** Constructor dependency used to prove recursive resolution is not counted. */
    public record UsesLeaf(Leaf leaf) {
    }

    /** Separate type so a prototype bean is not confused with a singleton one. */
    public static class Prototyped {
    }

    /** Interface needed by the JDK proxy used in the metrics/proxy integration test. */
    public interface Greeting {
        String greet(String name);
    }

    /** A bean with one monitored method and no dependencies. */
    public static class MonitoredGreeting implements Greeting {
        @Override
        @Monitored
        public String greet(String name) {
            return "Hello " + name;
        }
    }
}
