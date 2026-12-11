package edu.course.minispring.exception;

/**
 * 构造器依赖成环时抛出，消息含完整依赖路径。
 */
public class CircularDependencyException extends MiniSpringException {

    public CircularDependencyException(String message) {
        super(message);
    }
}
