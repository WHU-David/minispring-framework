package edu.course.minispring.aop.trace;

/**
 * 拦截器可观察轨迹的输出端口。
 */
public interface TraceSink {

    void log(String message);

    default void log(String message, long elapsedNanos) {
        log(message);
    }
}
