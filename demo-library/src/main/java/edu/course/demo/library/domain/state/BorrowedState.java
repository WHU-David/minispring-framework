package edu.course.demo.library.domain.state;

import edu.course.demo.library.domain.BookStatus;

/**
 * 已借出状态：允许归还，归还后回到 {@link AvailableState}。
 * 重复借阅沿用基类的拒绝行为。
 */
public final class BorrowedState extends BookState {

    @Override
    public BookStatus status() {
        return BookStatus.BORROWED;
    }

    @Override
    public BookState returnBook() {
        return new AvailableState();
    }
}
