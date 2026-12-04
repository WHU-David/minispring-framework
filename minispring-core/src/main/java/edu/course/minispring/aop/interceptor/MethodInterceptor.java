package edu.course.minispring.aop.interceptor;

import edu.course.minispring.aop.MethodInvocation;

/**
 * A single enhancement in the fixed interceptor chain.
 */
public interface MethodInterceptor {

    Object intercept(MethodInvocation invocation) throws Throwable;
}
