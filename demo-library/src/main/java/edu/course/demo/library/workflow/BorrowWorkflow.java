package edu.course.demo.library.workflow;

import edu.course.demo.library.domain.Book;
import edu.course.demo.library.domain.BorrowRecord;
import edu.course.demo.library.domain.BorrowRequest;
import edu.course.demo.library.event.BorrowEventPublisher;
import edu.course.demo.library.event.BorrowSucceededEvent;
import edu.course.demo.library.policy.BorrowPolicyRouter;
import edu.course.demo.library.store.BookStore;
import edu.course.demo.library.store.BorrowRecordStore;

import java.util.Objects;

/**
 * 借阅流程：取借期 → 委托状态迁移 → 写记录，提交成功后发布一次事件。
 *
 * <p>顺序有意如此：借期先算好，状态迁移失败时什么都不写；
 * 记录写入成功后才进入提交后钩子，所以拒绝路径的事件数必然为零。
 */
public final class BorrowWorkflow extends AbstractBorrowWorkflow<BorrowRequest, BorrowRecord> {

    private final BorrowPolicyRouter policyRouter;
    private final BorrowRecordStore recordStore;
    private final BorrowEventPublisher publisher;

    public BorrowWorkflow(BookStore bookStore, BorrowPolicyRouter policyRouter,
                          BorrowRecordStore recordStore, BorrowEventPublisher publisher) {
        super(bookStore);
        this.policyRouter = Objects.requireNonNull(policyRouter, "policyRouter must not be null");
        this.recordStore = Objects.requireNonNull(recordStore, "recordStore must not be null");
        this.publisher = Objects.requireNonNull(publisher, "publisher must not be null");
    }

    @Override
    protected String bookIdOf(BorrowRequest request) {
        return request.bookId();
    }

    @Override
    protected BorrowRecord doExecute(BorrowRequest request, Book book) {
        int loanDays = policyRouter.select(request.borrowerType()).loanDays();
        book.borrow(); // 状态对象拒绝时抛异常，记录与事件都不会发生
        BorrowRecord record = new BorrowRecord(request.borrowerId(), request.bookId(), loanDays);
        recordStore.add(record);
        return record;
    }

    @Override
    protected void afterCommitted(BorrowRequest request, Book book, BorrowRecord record) {
        publisher.publish(new BorrowSucceededEvent(record));
    }
}
