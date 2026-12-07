package edu.course.minispring.tests.business;

import edu.course.demo.library.api.LibraryOperations;
import edu.course.demo.library.domain.BookStatus;
import edu.course.demo.library.domain.BorrowRecord;
import edu.course.demo.library.domain.BorrowerType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * T15：借期、状态迁移与拒绝原子性（B01–B05，L01–L05）。
 *
 * <p>每个用例只证明一条规则；拒绝路径同时核对状态、记录数、通知与审计均未变化。
 */
class LibraryBorrowRulesTest {

    @Test
    void t15_studentBorrowsAvailableBookFor14Days() {
        LibraryTestFixture f = new LibraryTestFixture();
        LibraryOperations service = f.standardService();

        BorrowRecord record = service.borrow("s-1", BorrowerType.STUDENT, "b-1");

        assertEquals(14, record.loanDays());
        assertEquals("s-1", record.borrowerId());
        assertEquals("b-1", record.bookId());
        assertEquals(BookStatus.BORROWED, service.getBookStatus("b-1"));
        assertEquals(1, service.getBorrowRecordCount());
    }

    @Test
    void t15_teacherBorrowsAvailableBookFor30Days() {
        LibraryTestFixture f = new LibraryTestFixture();
        LibraryOperations service = f.standardService();

        BorrowRecord record = service.borrow("t-1", BorrowerType.TEACHER, "b-2");

        assertEquals(30, record.loanDays());
        assertEquals(BookStatus.BORROWED, service.getBookStatus("b-2"));
        assertEquals(1, service.getBorrowRecordCount());
    }

    @Test
    void t15_reborrowBorrowedBookIsRejected() {
        LibraryTestFixture f = new LibraryTestFixture();
        LibraryOperations service = f.standardService();
        service.borrow("s-1", BorrowerType.STUDENT, "b-1");
        int recordsBefore = service.getBorrowRecordCount();
        int noticesBefore = f.sender.sent.size();
        int auditsBefore = f.audit.entries().size();

        IllegalStateException error = assertThrows(IllegalStateException.class,
                () -> service.borrow("s-2", BorrowerType.STUDENT, "b-1"));

        assertTrue(error.getMessage().contains("BORROWED"));
        assertEquals(BookStatus.BORROWED, service.getBookStatus("b-1"));
        assertEquals(recordsBefore, service.getBorrowRecordCount());
        assertEquals(noticesBefore, f.sender.sent.size());
        assertEquals(auditsBefore, f.audit.entries().size());
    }

    @Test
    void t15_borrowMaintenanceBookIsRejected() {
        LibraryTestFixture f = new LibraryTestFixture();
        LibraryOperations service = f.standardService();

        IllegalStateException error = assertThrows(IllegalStateException.class,
                () -> service.borrow("s-1", BorrowerType.STUDENT, "b-3"));

        assertTrue(error.getMessage().contains("MAINTENANCE"));
        assertEquals(BookStatus.MAINTENANCE, service.getBookStatus("b-3"));
        assertEquals(0, service.getBorrowRecordCount());
        assertTrue(f.sender.sent.isEmpty());
        assertTrue(f.audit.entries().isEmpty());
    }

    @Test
    void t15_returnRestoresAvailableAndAllowsReborrow() {
        LibraryTestFixture f = new LibraryTestFixture();
        LibraryOperations service = f.standardService();
        service.borrow("s-1", BorrowerType.STUDENT, "b-1");

        service.returnBook("s-1", "b-1");

        assertEquals(BookStatus.AVAILABLE, service.getBookStatus("b-1"));
        BorrowRecord second = service.borrow("t-1", BorrowerType.TEACHER, "b-1");
        assertEquals(30, second.loanDays());
        assertEquals(BookStatus.BORROWED, service.getBookStatus("b-1"));
        assertEquals(2, service.getBorrowRecordCount());
    }

    @Test
    void t15_returnAvailableBookIsRejected() {
        LibraryTestFixture f = new LibraryTestFixture();
        LibraryOperations service = f.standardService();

        IllegalStateException error = assertThrows(IllegalStateException.class,
                () -> service.returnBook("s-1", "b-1"));

        assertTrue(error.getMessage().contains("AVAILABLE"));
        assertEquals(BookStatus.AVAILABLE, service.getBookStatus("b-1"));
    }

    @Test
    void t15_returnMaintenanceBookIsRejected() {
        LibraryTestFixture f = new LibraryTestFixture();
        LibraryOperations service = f.standardService();

        IllegalStateException error = assertThrows(IllegalStateException.class,
                () -> service.returnBook("s-1", "b-3"));

        assertTrue(error.getMessage().contains("MAINTENANCE"));
        assertEquals(BookStatus.MAINTENANCE, service.getBookStatus("b-3"));
    }
}
