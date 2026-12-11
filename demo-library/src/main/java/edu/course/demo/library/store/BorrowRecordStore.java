package edu.course.demo.library.store;

import edu.course.demo.library.domain.BorrowRecord;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 内存借阅记录表：记录只追加，不因归还而删除。
 */
public final class BorrowRecordStore {

    private final List<BorrowRecord> records = new ArrayList<>();

    /** 追加一条成功借阅记录。 */
    public void add(BorrowRecord record) {
        records.add(Objects.requireNonNull(record, "record must not be null"));
    }

    /** 返回历史成功借阅次数。 */
    public int count() {
        return records.size();
    }
}
