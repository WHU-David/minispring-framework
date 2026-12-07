package edu.course.minispring.tests.business;

import edu.course.demo.library.api.LibraryOperations;
import edu.course.demo.library.domain.Book;
import edu.course.demo.library.domain.state.MaintenanceState;
import edu.course.demo.library.event.BorrowEventListener;
import edu.course.demo.library.event.BorrowEventPublisher;
import edu.course.demo.library.event.BorrowSucceededEvent;
import edu.course.demo.library.listener.AuditListener;
import edu.course.demo.library.listener.NoticeListener;
import edu.course.demo.library.notice.NoticeSender;
import edu.course.demo.library.policy.BorrowPolicyRouter;
import edu.course.demo.library.policy.StudentPolicy;
import edu.course.demo.library.policy.TeacherPolicy;
import edu.course.demo.library.service.LibraryService;
import edu.course.demo.library.store.BookStore;
import edu.course.demo.library.store.BorrowRecordStore;
import edu.course.demo.library.workflow.BorrowWorkflow;
import edu.course.demo.library.workflow.ReturnWorkflow;

import java.util.ArrayList;
import java.util.List;

/**
 * 图书业务的手工装配夹具。
 *
 * <p>刻意不使用容器：C 的测试只验证业务规则，A/B 的进度不影响这里；
 * 监听器顺序由测试决定，便于验证失败隔离。
 */
final class LibraryTestFixture {

    final BookStore books = new BookStore();
    final BorrowRecordStore records = new BorrowRecordStore();
    final BorrowEventPublisher publisher = new BorrowEventPublisher();
    final RecordingSender sender = new RecordingSender();
    final AuditListener audit = new AuditListener();

    LibraryTestFixture() {
        books.add(new Book("b-1", "设计模式"));
        books.add(new Book("b-2", "软件框架设计"));
        books.add(new Book("b-3", "维修中的旧书", new MaintenanceState()));
    }

    /** 按传入顺序注册监听器；每个测试各自调用一次，互不影响。 */
    LibraryOperations serviceWith(BorrowEventListener... listeners) {
        for (BorrowEventListener listener : listeners) {
            publisher.addListener(listener);
        }
        BorrowPolicyRouter router = new BorrowPolicyRouter(new StudentPolicy(), new TeacherPolicy());
        return new LibraryService(
                new BorrowWorkflow(books, router, records, publisher),
                new ReturnWorkflow(books),
                books,
                records);
    }

    /** 常用顺序：通知在前、审计在后。 */
    LibraryOperations standardService() {
        return serviceWith(new NoticeListener(sender), audit);
    }

    /** 记录型通知器：只保存“收件人 + 正文”，不发送真实消息。 */
    static final class RecordingSender implements NoticeSender {

        final List<Sent> sent = new ArrayList<>();

        @Override
        public void send(String recipient, String message) {
            sent.add(new Sent(recipient, message));
        }

        record Sent(String recipient, String message) {
        }
    }

    /** 故意抛异常的监听器，用来证明一个监听器失败不会阻断后续监听器。 */
    static final class ThrowingListener implements BorrowEventListener {

        @Override
        public void onBorrowSucceeded(BorrowSucceededEvent event) {
            throw new IllegalStateException("simulated notice failure");
        }
    }
}
