package edu.course.minispring.exception;

/**
 * 注册类不可实例化、构造器数量不为 1 或类型不匹配时抛出。
 */
public class InvalidBeanDefinitionException extends MiniSpringException {

    public InvalidBeanDefinitionException(String message) {
        super(message);
    }

    public InvalidBeanDefinitionException(String message, Throwable cause) {
        super(message, cause);
    }
}
