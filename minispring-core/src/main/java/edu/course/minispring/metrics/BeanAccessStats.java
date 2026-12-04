package edu.course.minispring.metrics;

/**
 * Immutable snapshot of external getBean requests.
 */
public record BeanAccessStats(long totalRequests, long successfulRequests, long failedRequests) {

    public BeanAccessStats {
        if (totalRequests < 0 || successfulRequests < 0 || failedRequests < 0) {
            throw new IllegalArgumentException("Bean access counters must not be negative");
        }
        if (totalRequests != successfulRequests + failedRequests) {
            throw new IllegalArgumentException("totalRequests must equal successfulRequests + failedRequests");
        }
    }

    public static BeanAccessStats empty() {
        return new BeanAccessStats(0, 0, 0);
    }
}
