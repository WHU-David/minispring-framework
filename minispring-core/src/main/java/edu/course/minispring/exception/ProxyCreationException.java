package edu.course.minispring.exception;

/**
 * 需要增强却无法生成 JDK 代理时抛出。
 */
public class ProxyCreationException extends MiniSpringException {

    public ProxyCreationException(String message) {
        super(message);
    }

    public ProxyCreationException(String message, Throwable cause) {
        super(message, cause);
    }
}
