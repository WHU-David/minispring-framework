package edu.course.minispring.aop.trace;

/**
 * Sink for observable interceptor trace lines.
 */
public interface TraceSink {

    void log(String message);

    default void log(String message, long elapsedNanos) {
        log(message);
    }
}
