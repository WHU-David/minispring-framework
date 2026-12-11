package edu.course.minispring.exception;

/**
 * 框架语义异常的基类；调用时机与参数错误仍使用 JDK 标准异常。
 */
public class MiniSpringException extends RuntimeException {

    public MiniSpringException(String message) {
        super(message);
    }

    public MiniSpringException(String message, Throwable cause) {
        super(message, cause);
    }
}
