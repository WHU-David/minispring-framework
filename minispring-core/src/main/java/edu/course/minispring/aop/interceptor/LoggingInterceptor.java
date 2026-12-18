package edu.course.minispring.aop.interceptor;

import edu.course.minispring.aop.MethodInvocation;
import edu.course.minispring.aop.trace.TraceSink;

/**
 * 日志拦截器：进入和退出各记录一次，异常路径也通过 finally 退出。
 */
public final class LoggingInterceptor implements MethodInterceptor {
    private final TraceSink trace;

    public LoggingInterceptor(TraceSink trace) {
        this.trace = trace;
    }

    @Override
    public Object intercept(MethodInvocation invocation) throws Throwable {
        trace.log("log-enter");
        try {
            return invocation.proceed();
        } finally {
            // 即使后续调用抛异常，已经进入的日志层也会记录退出。
            trace.log("log-exit");
        }
    }
}
