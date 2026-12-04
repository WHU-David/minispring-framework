package edu.course.minispring.exception;

public class BeanNotFoundException extends MiniSpringException {

    public BeanNotFoundException(String message) {
        super(message);
    }

    public BeanNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
