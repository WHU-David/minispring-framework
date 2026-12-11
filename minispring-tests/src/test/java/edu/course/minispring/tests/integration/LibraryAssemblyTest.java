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
import edu.course.demo.library.service.LibraryService;
import edu.course.demo.library.store.BookStore;
import edu.course.minispring.context.MiniApplicationContext;
import edu.course.minispring.exception.InvalidBeanDefinitionException;
import edu.course.minispring.tests.support.RecordingLibraryNotice;
import edu.course.minispring.tests.support.RecordingTraceSink;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * T18: both library assemblies keep the same workflow when the notification channel
 * changes, and the @Monitored proxy still runs when the service is looked up by interface.
 */
class LibraryAssemblyTest {

    private static final List<String> BORROW_TRACE =
            List.of("log-enter", "timer-start", "timer-end", "log-exit");

    @Test
    void t18_smsConfigRegistersAdapterAndBorrowsThroughProxy() {
        RecordingTraceSink trace = new RecordingTraceSink();
        try (var ctx = new MiniApplicationContext(trace)) {
            LibrarySmsConfig.register(ctx);
            ctx.start();

            assertInstanceOf(SmsNoticeAdapter.class, ctx.getBean("smsNotice"));

            ctx.getBean(BookStore.class).add(new Book("b-1", "设计模式"));
            LibraryConfig.attachListeners(ctx);
            LibraryOperations library = ctx.getBean(LibraryOperations.class);

            assertTrue(Proxy.isProxyClass(library.getClass()));
            assertSame(library, ctx.getBean(LibraryOperations.class));
            assertEquals(14, library.borrow("s-1", BorrowerType.STUDENT, "b-1").loanDays());
            assertEquals(BookStatus.BORROWED, library.getBookStatus("b-1"));
            assertEquals(1, library.getBorrowRecordCount());
            assertEquals(1, ctx.getBean(AuditListener.class).entries().size());
            assertEquals(BORROW_TRACE, trace.lines());
        }
    }

    @Test
    void t18_emailConfigKeepsTheSameWorkflowAndNotifiesOnce() {
        RecordingTraceSink trace = new RecordingTraceSink();
        try (var ctx = new MiniApplicationContext(trace)) {
            LibraryEmailConfig.register(ctx);
            ctx.start();

            ctx.getBean(BookStore.class).add(new Book("b-2", "软件框架设计"));
            LibraryConfig.attachListeners(ctx);
            LibraryOperations library = ctx.getBean(LibraryOperations.class);

            assertTrue(Proxy.isProxyClass(library.getClass()));
            assertEquals(30, library.borrow("t-1", BorrowerType.TEACHER, "b-2").loanDays());
            assertEquals(BookStatus.BORROWED, library.getBookStatus("b-2"));
            assertEquals(1, ctx.getBean(AuditListener.class).entries().size());
            assertEquals(BORROW_TRACE, trace.lines());
        }
    }

    @Test
    void t18_onlyTheChannelChangesWhenTheAssemblySwitches() {
        RecordingTraceSink trace = new RecordingTraceSink();
        try (var ctx = new MiniApplicationContext(trace)) {
            // Same shared registration, different NoticeSender class: proves the seam.
            LibraryConfig.register(ctx, "recordingNotice", RecordingLibraryNotice.class);
            ctx.start();

            ctx.getBean(BookStore.class).add(new Book("b-3", "重构"));
            LibraryConfig.attachListeners(ctx);
            LibraryOperations library = ctx.getBean(LibraryOperations.class);
            RecordingLibraryNotice notices = ctx.getBean(RecordingLibraryNotice.class);

            assertTrue(Proxy.isProxyClass(library.getClass()));
            library.borrow("s-9", BorrowerType.STUDENT, "b-3");

            assertEquals(1, notices.count());
            assertEquals("s-9", notices.lastRecipient());
            assertEquals("借阅成功:b-3:14天", notices.lastMessage());
            assertEquals(BORROW_TRACE, trace.lines());
        }
    }

    @Test
    void t18_defaultContextRunsTheSmsAssembly() {
        try (var ctx = new MiniApplicationContext()) {
            LibrarySmsConfig.register(ctx);
            ctx.start();

            ctx.getBean(BookStore.class).add(new Book("b-1", "设计模式"));
            LibraryConfig.attachListeners(ctx);
            LibraryOperations library = ctx.getBean(LibraryOperations.class);

            assertTrue(Proxy.isProxyClass(library.getClass()));
            assertSame(library, ctx.getBean(LibraryOperations.class));
            assertEquals(14, library.borrow("s-1", BorrowerType.STUDENT, "b-1").loanDays());
            assertEquals(BookStatus.BORROWED, library.getBookStatus("b-1"));
            assertEquals(1, library.getBorrowRecordCount());
            assertEquals(1, ctx.getBean(AuditListener.class).entries().size());
            assertThrows(InvalidBeanDefinitionException.class, () -> ctx.getBean(LibraryService.class));
        }
    }
}
