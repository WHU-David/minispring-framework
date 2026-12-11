package edu.course.minispring.tests.business;

import edu.course.demo.library.api.LibraryOperations;
import edu.course.demo.library.domain.BorrowRecord;
import edu.course.demo.library.domain.BorrowerType;
import edu.course.demo.library.listener.NoticeListener;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * T16：成功事件的通知与审计各一次，失败不触发，单监听器失败不阻断后续（B06）。
 */
class LibraryBorrowEventTest {

    @Test
    void t16_successNotifiesOnceAndAuditsOnce() {
        LibraryTestFixture f = new LibraryTestFixture();
        LibraryOperations service = f.standardService();

        service.borrow("s-1", BorrowerType.STUDENT, "b-1");

        assertEquals(1, f.sender.count());
        assertEquals("s-1", f.sender.lastRecipient());
        assertEquals("借阅成功:b-1:14天", f.sender.lastMessage());
        assertEquals(1, f.audit.entries().size());
        assertEquals("b-1", f.audit.entries().get(0).bookId());
        assertTrue(f.publisher.failures().isEmpty());
    }

    @Test
    void t16_rejectedBorrowPublishesNothing() {
        LibraryTestFixture f = new LibraryTestFixture();
        LibraryOperations service = f.standardService();

        assertThrows(IllegalStateException.class,
                () -> service.borrow("s-1", BorrowerType.STUDENT, "b-3"));

        assertEquals(0, f.sender.count());
        assertTrue(f.audit.entries().isEmpty());
        assertTrue(f.publisher.failures().isEmpty());
    }

    @Test
    void t16_listenerFailureDoesNotBlockAudit() {
        LibraryTestFixture f = new LibraryTestFixture();
        // 故意让第一个监听器失败：后面的通知与审计仍必须执行，借阅结果仍为成功
        LibraryOperations service = f.serviceWith(
                new LibraryTestFixture.ThrowingListener(),
                new NoticeListener(f.sender),
                f.audit);

        BorrowRecord record = service.borrow("s-1", BorrowerType.STUDENT, "b-1");

        assertEquals("b-1", record.bookId());
        assertEquals(1, f.publisher.failures().size());
        assertEquals("ThrowingListener", f.publisher.failures().get(0).listener());
        assertEquals(1, f.sender.count());
        assertEquals(1, f.audit.entries().size());
    }
}
