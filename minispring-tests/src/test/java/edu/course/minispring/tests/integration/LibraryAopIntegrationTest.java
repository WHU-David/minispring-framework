package edu.course.minispring.tests.integration;

import edu.course.demo.library.api.LibraryOperations;
import edu.course.demo.library.config.LibraryConfig;
import edu.course.demo.library.config.LibrarySmsConfig;
import edu.course.demo.library.domain.Book;
import edu.course.demo.library.domain.BookStatus;
import edu.course.demo.library.domain.BorrowRecord;
import edu.course.demo.library.domain.BorrowerType;
import edu.course.demo.library.listener.AuditListener;
import edu.course.demo.library.service.LibraryService;
import edu.course.demo.library.store.BookStore;
import edu.course.minispring.exception.InvalidBeanDefinitionException;
import edu.course.minispring.context.MiniApplicationContext;
import edu.course.minispring.tests.support.RecordingTraceSink;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * T18 (AOP half) and L06: the library demo, assembled with the SMS adapter, still runs on
 * a container that proxies {@code LibraryService.borrow}.
 *
 * <p>The SMS delivery itself is only observable through {@code pushText}, which the
 * unmodifiable third-party class does not record; that call is asserted in T17 with a mock.
 * Here the proof is the assembly: one borrow, one record, one audit entry, one
 * four-segment trace, and a clear type error for a concrete-class lookup.</p>
 */
class LibraryAopIntegrationTest {

    private static final List<String> TRACE =
            List.of("log-enter", "timer-start", "timer-end", "log-exit");

    @Test
    void t18_libraryBorrowWorksThroughSmsAssemblyAndIsProxied() {
        var trace = new RecordingTraceSink();
        try (var ctx = new MiniApplicationContext(trace)) {
            LibrarySmsConfig.register(ctx);
            ctx.start();
            ctx.getBean(BookStore.class).add(new Book("b-1", "设计模式"));
            LibraryConfig.attachListeners(ctx);

            LibraryOperations library = ctx.getBean(LibraryOperations.class);
            assertTrue(Proxy.isProxyClass(library.getClass()), "borrow is @Monitored, so lookups return a proxy");

            BorrowRecord record = library.borrow("s-1", BorrowerType.STUDENT, "b-1");

            assertEquals(14, record.loanDays());
            assertEquals(BookStatus.BORROWED, library.getBookStatus("b-1"));
            assertEquals(1, library.getBorrowRecordCount());
            assertEquals(TRACE, trace.lines());
            assertEquals(1, ctx.getBean(AuditListener.class).entries().size());

            InvalidBeanDefinitionException failure = assertThrows(InvalidBeanDefinitionException.class,
                    () -> ctx.getBean(LibraryService.class));
            assertTrue(failure.getMessage().contains("libraryService"));
        }
    }

    @Test
    void l06_queryAndReturnMethodsAreNotIntercepted() {
        var trace = new RecordingTraceSink();
        try (var ctx = new MiniApplicationContext(trace)) {
            LibrarySmsConfig.register(ctx);
            ctx.start();
            ctx.getBean(BookStore.class).add(new Book("b-2", "软件框架设计"));
            LibraryConfig.attachListeners(ctx);
            LibraryOperations library = ctx.getBean(LibraryOperations.class);

            library.borrow("s-2", BorrowerType.STUDENT, "b-2");
            trace.clear();

            assertEquals(BookStatus.BORROWED, library.getBookStatus("b-2"));
            assertEquals(1, library.getBorrowRecordCount());
            library.returnBook("s-2", "b-2");
            assertEquals(BookStatus.AVAILABLE, library.getBookStatus("b-2"));

            assertTrue(trace.lines().isEmpty(), "only borrow is @Monitored");
        }
    }
}
