package edu.course.minispring.tests.integration;

import edu.course.demo.library.api.LibraryOperations;
import edu.course.demo.library.config.LibraryConfig;
import edu.course.demo.library.config.LibraryEmailConfig;
import edu.course.demo.library.config.LibrarySmsConfig;
import edu.course.demo.library.domain.Book;
import edu.course.demo.library.domain.BookStatus;
import edu.course.demo.library.domain.BorrowerType;
import edu.course.demo.library.listener.AuditListener;
import edu.course.demo.library.notice.SmsNoticeAdapter;
import edu.course.demo.library.store.BookStore;
import edu.course.minispring.tests.support.RecordingLibraryNotice;
import edu.course.minispring.tests.support.TestContexts;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

/**
 * T18, business half: the two library assemblies are pure registration, so switching the
 * notification channel is a config change only — no workflow or listener is touched.
 *
 * <p>Scope: this runs on the test-collaborator context, so the {@code @Monitored} proxy
 * half of T18 is still pending B's {@code ProxyFactory}. Nothing here claims AOP works.</p>
 */
class LibraryAssemblyTest {

    @Test
    void t18_smsConfigRegistersAdapterAndBorrowsThroughContainer() {
        try (var ctx = TestContexts.plain()) {
            LibrarySmsConfig.register(ctx);
            ctx.start();

            assertInstanceOf(SmsNoticeAdapter.class, ctx.getBean("smsNotice"));

            ctx.getBean(BookStore.class).add(new Book("b-1", "设计模式"));
            LibraryConfig.attachListeners(ctx);
            LibraryOperations library = ctx.getBean(LibraryOperations.class);

            assertEquals(14, library.borrow("s-1", BorrowerType.STUDENT, "b-1").loanDays());
            assertEquals(BookStatus.BORROWED, library.getBookStatus("b-1"));
            assertEquals(1, library.getBorrowRecordCount());
            assertEquals(1, ctx.getBean(AuditListener.class).entries().size());
        }
    }

    @Test
    void t18_emailConfigKeepsTheSameWorkflowAndNotifiesOnce() {
        try (var ctx = TestContexts.plain()) {
            LibraryEmailConfig.register(ctx);
            ctx.start();

            ctx.getBean(BookStore.class).add(new Book("b-2", "软件框架设计"));
            LibraryConfig.attachListeners(ctx);
            LibraryOperations library = ctx.getBean(LibraryOperations.class);

            assertEquals(30, library.borrow("t-1", BorrowerType.TEACHER, "b-2").loanDays());
            assertEquals(BookStatus.BORROWED, library.getBookStatus("b-2"));
            assertEquals(1, ctx.getBean(AuditListener.class).entries().size());
        }
    }

    @Test
    void t18_onlyTheChannelChangesWhenTheAssemblySwitches() {
        try (var ctx = TestContexts.plain()) {
            // Same shared registration, different NoticeSender class: proves the seam.
            LibraryConfig.register(ctx, "recordingNotice", RecordingLibraryNotice.class);
            ctx.start();

            ctx.getBean(BookStore.class).add(new Book("b-3", "重构"));
            LibraryConfig.attachListeners(ctx);
            LibraryOperations library = ctx.getBean(LibraryOperations.class);
            RecordingLibraryNotice notices = ctx.getBean(RecordingLibraryNotice.class);

            library.borrow("s-9", BorrowerType.STUDENT, "b-3");

            assertEquals(1, notices.count());
            assertEquals("s-9", notices.lastRecipient());
            assertEquals("借阅成功:b-3:14天", notices.lastMessage());
        }
    }
}
