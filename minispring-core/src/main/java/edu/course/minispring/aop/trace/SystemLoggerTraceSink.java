package edu.course.minispring.aop.trace;

import static java.lang.System.Logger.Level.INFO;

/**
 * 通过 JDK System.Logger 输出轨迹，生产入口使用。
 */
public final class SystemLoggerTraceSink implements TraceSink {
    private static final System.Logger LOGGER = System.getLogger("edu.course.minispring.aop");

    @Override
    public void log(String message) {
        LOGGER.log(INFO, message);
    }

    @Override
    public void log(String message, long elapsedNanos) {
        LOGGER.log(INFO, "{0} ({1} ns)", message, elapsedNanos);
    }
}
