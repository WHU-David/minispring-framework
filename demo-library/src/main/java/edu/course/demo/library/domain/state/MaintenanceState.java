package edu.course.demo.library.domain.state;

import edu.course.demo.library.domain.BookStatus;

/**
 * 维修中状态：借阅与归还都沿用基类的拒绝行为，状态保持不变。
 */
public final class MaintenanceState extends BookState {

    @Override
    public BookStatus status() {
        return BookStatus.MAINTENANCE;
    }
}
