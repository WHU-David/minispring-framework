package edu.course.demo.library.domain.state;

import edu.course.demo.library.domain.BookStatus;

/**
 * 图书状态基类：默认拒绝借阅与归还，子类只覆写被允许的那一个动作。
 *
 * <p>方法返回“下一个状态”而不是直接修改图书，保证迁移由状态决定、
 * 图书只负责持有状态；这样新增状态不需要改图书或流程。
 */
public abstract class BookState {

    /** 当前状态对应的枚举值，用于对外展示与错误信息。 */
    public abstract BookStatus status();

    /** 默认拒绝借阅；允许的状态覆写并返回下一状态。 */
    public BookState borrow() {
        throw new IllegalStateException("book is " + status() + ", borrow rejected");
    }

    /** 默认拒绝归还；允许的状态覆写并返回下一状态。 */
    public BookState returnBook() {
        throw new IllegalStateException("book is " + status() + ", return rejected");
    }
}
