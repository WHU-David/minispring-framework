package edu.course.minispring.aop.interceptor;

import edu.course.minispring.aop.MethodInvocation;

/**
 * 固定拦截器链中的一个增强节点。
 */
public interface MethodInterceptor {

    Object intercept(MethodInvocation invocation) throws Throwable;
}
