package edu.course.demo.library.event;

import edu.course.demo.library.domain.BorrowRecord;

import java.util.Objects;

/**
 * 借阅成功后发布一次的事件，携带成功记录。
 */
public record BorrowSucceededEvent(BorrowRecord record) {

    public BorrowSucceededEvent {
        Objects.requireNonNull(record, "record must not be null");
    }
}
