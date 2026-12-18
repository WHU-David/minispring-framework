package edu.course.minispring.aop;

import edu.course.minispring.aop.interceptor.MethodInterceptor;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;

/**
 * 基于反射的调用上下文：按链顺序推进，业务目标只允许执行一次。
 */
final class ReflectiveMethodInvocation implements MethodInvocation {
    private final Object target;
    private final Method method;
    private final Object[] arguments;
    private final List<MethodInterceptor> interceptors;
    private int nextInterceptor;
    private boolean targetInvoked;

    ReflectiveMethodInvocation(Object target, Method method, Object[] arguments,
                               List<MethodInterceptor> interceptors) {
        this.target = target;
        this.method = method;
        this.arguments = arguments == null ? new Object[0] : arguments;
        this.interceptors = interceptors;
    }

    @Override
    public Object proceed() throws Throwable {
        if (nextInterceptor < interceptors.size()) {
            // 先移动索引，当前拦截器再调用 proceed() 时就会进入下一层。
            return interceptors.get(nextInterceptor++).intercept(this);
        }
        if (targetInvoked) {
            throw new IllegalStateException("Target already invoked: " + method);
        }
        // 链走完后只允许调用一次真实方法，即使它随后抛出异常。
        targetInvoked = true;
        try {
            if (!method.canAccess(target)) {
                method.trySetAccessible();
            }
            return method.invoke(target, arguments);
        } catch (InvocationTargetException failure) {
            // 反射会包装业务异常，这里把原始异常交还调用方。
            throw failure.getCause();
        }
    }

    @Override
    public Object getTarget() {
        return target;
    }

    @Override
    public Method getMethod() {
        return method;
    }

    @Override
    public Object[] getArguments() {
        return arguments;
    }
}
