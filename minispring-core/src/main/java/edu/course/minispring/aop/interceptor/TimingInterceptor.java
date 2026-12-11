package edu.course.minispring.aop.interceptor;

import edu.course.minispring.aop.MethodInvocation;
import edu.course.minispring.aop.trace.TraceSink;

/**
 * 计时拦截器：用纳秒时钟测量目标调用耗时，异常路径也记录结束事件。
 */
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
