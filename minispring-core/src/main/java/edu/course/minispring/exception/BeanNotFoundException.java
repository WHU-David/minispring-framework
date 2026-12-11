package edu.course.minispring.exception;

/**
 * 按名称或类型找不到 Bean 时抛出。
 */
public class BeanNotFoundException extends MiniSpringException {

    public BeanNotFoundException(String message) {
        super(message);
    }

    public BeanNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
