package edu.course.demo.library.event;

/**
 * 借阅成功监听器；实现只处理通知、审计等副作用，不修改借阅状态。
 */
public interface BorrowEventListener {

    void onBorrowSucceeded(BorrowSucceededEvent event);
}
