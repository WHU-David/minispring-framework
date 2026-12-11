package edu.course.demo.library.app;

import edu.course.demo.library.api.LibraryOperations;
import edu.course.demo.library.config.LibraryConfig;
import edu.course.demo.library.config.LibraryEmailConfig;
import edu.course.demo.library.config.LibrarySmsConfig;
import edu.course.demo.library.domain.Book;
import edu.course.demo.library.domain.BorrowRecord;
import edu.course.demo.library.domain.BorrowerType;
import edu.course.demo.library.domain.state.MaintenanceState;
import edu.course.demo.library.listener.AuditListener;
import edu.course.demo.library.store.BookStore;
import edu.course.minispring.context.MiniApplicationContext;

/**
 * Library demo entry point. The default channel is the SMS adapter; pass {@code email}
 * as the first argument to run the same workflow with the email implementation.
 */
public final class LibraryApplication {

    private LibraryApplication() {
    }

    public static void main(String[] args) {
        boolean email = args.length > 0 && "email".equalsIgnoreCase(args[0]);
        try (MiniApplicationContext context = new MiniApplicationContext()) {
            if (email) {
                LibraryEmailConfig.register(context);
            } else {
                LibrarySmsConfig.register(context);
            }
            context.start();

            seedBooks(context.getBean(BookStore.class));
            LibraryConfig.attachListeners(context);

            LibraryOperations library = context.getBean(LibraryOperations.class);
            BorrowRecord record = library.borrow("s-2026-001", BorrowerType.STUDENT, "b-1");

            System.out.println("通知渠道=" + (email ? "邮件" : "短信适配器"));
            System.out.println("借阅记录=" + record);
            System.out.println("借后状态=" + library.getBookStatus("b-1"));
            System.out.println("借阅记录数=" + library.getBorrowRecordCount());
            System.out.println("审计条数=" + context.getBean(AuditListener.class).entries().size());

            library.returnBook("s-2026-001", "b-1");
            System.out.println("归还后状态=" + library.getBookStatus("b-1"));
        }
    }

    private static void seedBooks(BookStore books) {
        books.add(new Book("b-1", "设计模式"));
        books.add(new Book("b-2", "软件框架设计"));
        books.add(new Book("b-3", "维修中的旧书", new MaintenanceState()));
    }
}
