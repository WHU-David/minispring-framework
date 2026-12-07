package edu.course.demo.library.listener;

import edu.course.demo.library.domain.BorrowRecord;
import edu.course.demo.library.event.BorrowEventListener;
import edu.course.demo.library.event.BorrowSucceededEvent;

import java.util.ArrayList;
import java.util.List;

/**
 * 借阅成功审计：把每次成功借阅原样留档，供查询与测试核对。
 *
 * <p>它只读事件、不改状态；即使通知监听器失败，审计也应照常执行。
 */
public final class AuditListener implements BorrowEventListener {

    private final List<BorrowRecord> entries = new ArrayList<>();

    @Override
    public void onBorrowSucceeded(BorrowSucceededEvent event) {
        entries.add(event.record());
    }

    /** 只读快照，调用方无法绕过流程改动审计记录。 */
    public List<BorrowRecord> entries() {
        return List.copyOf(entries);
    }
}
