package edu.course.demo.library.domain;

/** 图书的对外状态；具体借还行为由状态对象负责。 */
public enum BookStatus {
    AVAILABLE,
    BORROWED,
    MAINTENANCE
}
