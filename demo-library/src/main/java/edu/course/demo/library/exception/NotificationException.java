package edu.course.demo.library.exception;

/**
 * 通知渠道失败时抛出的业务异常，避免第三方布尔返回值泄漏到业务层。
 */
public final class NotificationException extends RuntimeException {

    public NotificationException(String message) {
        super(message);
    }
}
