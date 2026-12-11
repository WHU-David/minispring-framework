package edu.course.minispring.exception;

/**
 * 回调签名非法或销毁阶段失败时抛出。
 */
public class LifecycleException extends MiniSpringException {

    public LifecycleException(String message) {
        super(message);
    }

    public LifecycleException(String message, Throwable cause) {
        super(message, cause);
    }
}
