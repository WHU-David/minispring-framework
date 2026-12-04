package edu.course.minispring.exception;

public class ProxyCreationException extends MiniSpringException {

    public ProxyCreationException(String message) {
        super(message);
    }

    public ProxyCreationException(String message, Throwable cause) {
        super(message, cause);
    }
}
