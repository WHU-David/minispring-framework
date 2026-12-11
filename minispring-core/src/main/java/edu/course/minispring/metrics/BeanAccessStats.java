package edu.course.minispring.metrics;

/**
 * 外部 getBean 请求的不可变统计快照。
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
}
