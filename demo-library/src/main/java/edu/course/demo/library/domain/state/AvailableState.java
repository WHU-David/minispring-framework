package edu.course.demo.library.domain.state;

import edu.course.demo.library.domain.BookStatus;

/**
 * 可借状态：允许借阅，借出后转为 {@link BorrowedState}。
 * 归还无意义，沿用基类的拒绝行为。
 */
public final class AvailableState extends BookState {

    @Override
    public BookStatus status() {
        return BookStatus.AVAILABLE;
    }

    @Override
    public BookState borrow() {
        return new BorrowedState();
    }
}
