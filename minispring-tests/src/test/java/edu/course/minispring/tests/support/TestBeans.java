package edu.course.minispring.tests.support;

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
}
