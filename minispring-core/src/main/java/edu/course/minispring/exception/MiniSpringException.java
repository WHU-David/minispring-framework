package edu.course.minispring.exception;

/**
 * Base type for all framework-level failures.
 */
public class MiniSpringException extends RuntimeException {

    public MiniSpringException(String message) {
        super(message);
    }

    public MiniSpringException(String message, Throwable cause) {
        super(message, cause);
    }
}
