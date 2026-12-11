package edu.course.minispring.exception;

/**
 * 构造器执行或初始化回调失败时抛出，原始异常保留为 cause。
 */
public class BeanCreationException extends MiniSpringException {

    public BeanCreationException(String message) {
        super(message);
    }

    public BeanCreationException(String message, Throwable cause) {
        super(message, cause);
    }
}
