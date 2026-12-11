package edu.course.minispring.aop.interceptor;

import edu.course.minispring.aop.MethodInvocation;
import edu.course.minispring.aop.trace.TraceSink;

public final class TimingInterceptor implements MethodInterceptor {
    private final TraceSink trace;

    public TimingInterceptor(TraceSink trace) {
        this.trace = trace;
    }

    @Override
    public Object intercept(MethodInvocation invocation) throws Throwable {
        trace.log("timer-start");
        long start = System.nanoTime();
        try {
            return invocation.proceed();
        } finally {
            trace.log("timer-end", System.nanoTime() - start);
        }
    }
}
