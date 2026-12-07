package edu.course.demo.library.store;

import edu.course.demo.library.domain.BorrowRecord;

import java.util.ArrayList;
import java.util.List;

/**
 * 内存借阅记录表：记录只增不减，数量等于历史成功借阅次数。
 *
 * <p>归还不会删除记录；图书状态由 {@code Book} 自己维护，记录表不做状态判断。
 */
public final class BorrowRecordStore {

    private final List<BorrowRecord> records = new ArrayList<>();

    public void add(BorrowRecord record) {
        records.add(record);
    }

    /** 对外只暴露数量，避免调用方绕过流程直接改记录。 */
    public int count() {
        return records.size();
    }
}
