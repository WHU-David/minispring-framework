package edu.course.minispring.aop.interceptor;

import edu.course.minispring.aop.MethodInvocation;
import edu.course.minispring.aop.trace.TraceSink;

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
            trace.log("log-exit");
        }
    }
}
