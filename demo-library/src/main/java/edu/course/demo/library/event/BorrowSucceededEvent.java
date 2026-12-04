package edu.course.demo.library.event;

import edu.course.demo.library.domain.BorrowRecord;

import java.util.Objects;

/**
 * Published exactly once after a successful borrow.
 */
public record BorrowSucceededEvent(BorrowRecord record) {

    public BorrowSucceededEvent {
        Objects.requireNonNull(record, "record must not be null");
    }
}
