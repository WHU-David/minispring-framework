package edu.course.minispring.aop;

import java.lang.reflect.Method;

/**
 * One invocation context. A new context is created for every proxy call.
 */
public interface MethodInvocation {

    Object proceed() throws Throwable;

    Object getTarget();

    Method getMethod();

    Object[] getArguments();
}
