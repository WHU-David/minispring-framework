package edu.course.minispring.exception;

/**
 * 按类型查找命中多个候选且无法唯一确定时抛出。
 */
public class AmbiguousBeanException extends MiniSpringException {

    public AmbiguousBeanException(String message) {
        super(message);
    }
}
