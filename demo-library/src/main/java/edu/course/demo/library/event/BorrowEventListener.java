package edu.course.demo.library.event;

/**
 * Business-level listener. Implementations must not change borrowing state.
 */
public interface BorrowEventListener {

    void onBorrowSucceeded(BorrowSucceededEvent event);
}
