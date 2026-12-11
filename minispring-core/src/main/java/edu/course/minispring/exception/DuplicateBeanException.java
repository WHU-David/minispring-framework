package edu.course.minispring.exception;

/**
 * 重复注册同名 Bean 时抛出，不覆盖已有定义。
 */
public class DuplicateBeanException extends MiniSpringException {

    public DuplicateBeanException(String message) {
        super(message);
    }
}
