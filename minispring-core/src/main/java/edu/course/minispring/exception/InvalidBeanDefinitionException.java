package edu.course.minispring.exception;

public class InvalidBeanDefinitionException extends MiniSpringException {

    public InvalidBeanDefinitionException(String message) {
        super(message);
    }

    public InvalidBeanDefinitionException(String message, Throwable cause) {
        super(message, cause);
    }
}
