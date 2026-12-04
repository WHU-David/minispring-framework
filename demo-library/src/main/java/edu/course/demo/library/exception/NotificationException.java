package edu.course.demo.library.exception;

/**
 * Raised when a notification channel reports failure. The adapter must not
 * leak the third-party boolean result to the borrowing workflow.
 */
public class NotificationException extends RuntimeException {

    public NotificationException(String message) {
        super(message);
    }

    public NotificationException(String message, Throwable cause) {
        super(message, cause);
    }
}
