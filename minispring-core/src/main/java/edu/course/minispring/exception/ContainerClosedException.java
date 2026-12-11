package edu.course.minispring.exception;

/**
 * 容器已关闭后仍尝试获取 Bean 时抛出。
 */
public class ContainerClosedException extends MiniSpringException {

    public ContainerClosedException(String message) {
        super(message);
    }
}
