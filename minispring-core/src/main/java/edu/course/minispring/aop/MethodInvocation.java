package edu.course.minispring.aop;

import java.lang.reflect.Method;

/**
 * 单次代理调用的上下文；每次代理调用都创建新实例。
 */
public interface MethodInvocation {

    Object proceed() throws Throwable;

    Object getTarget();

    Method getMethod();

    Object[] getArguments();
}
