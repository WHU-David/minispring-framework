package edu.course.demo.library.domain.state;

import edu.course.demo.library.domain.BookStatus;

/**
 * 维修中状态：借阅与归还都沿用基类的拒绝行为，状态保持不变。
 * 本类只声明状态值，正好说明“不允许的动作不需要写代码”。
 */
public final class MaintenanceState extends BookState {

    @Override
    public BookStatus status() {
        return BookStatus.MAINTENANCE;
    }
}
