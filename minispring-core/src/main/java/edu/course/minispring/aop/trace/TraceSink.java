package edu.course.minispring.aop.trace;

/**
 * Sink for observable interceptor trace lines. Tests use a recording
 * implementation; production uses the console implementation.
 */
public interface TraceSink {

    void log(String message);
}
