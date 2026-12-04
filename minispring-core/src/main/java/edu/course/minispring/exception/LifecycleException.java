package edu.course.minispring.exception;

public class LifecycleException extends MiniSpringException {

    public LifecycleException(String message) {
        super(message);
    }

    public LifecycleException(String message, Throwable cause) {
        super(message, cause);
    }
}
