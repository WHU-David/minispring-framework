package edu.course.demo.library.config;

import edu.course.demo.library.event.BorrowEventPublisher;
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
import edu.course.minispring.context.MiniApplicationContext;
import edu.course.minispring.scope.ScopeType;

/**
 * Explicit registration shared by both library assemblies.
 *
 * <p>Everything except the notification channel is identical between the email and the
 * SMS variant, so it is registered here once. The caller passes the single
 * {@link NoticeSender} to use: exactly one implementation must be registered per
 * container, otherwise {@code NoticeListener}'s type-based lookup would be ambiguous.</p>
 */
public final class LibraryConfig {

    private LibraryConfig() {
    }

    public static void register(MiniApplicationContext context, String noticeName,
                                Class<? extends NoticeSender> noticeType) {
        context.register("bookStore", BookStore.class, ScopeType.SINGLETON);
        context.register("borrowRecordStore", BorrowRecordStore.class, ScopeType.SINGLETON);
        context.register("studentPolicy", StudentPolicy.class, ScopeType.SINGLETON);
        context.register("teacherPolicy", TeacherPolicy.class, ScopeType.SINGLETON);
        context.register("borrowPolicyRouter", BorrowPolicyRouter.class, ScopeType.SINGLETON);
        context.register("borrowEventPublisher", BorrowEventPublisher.class, ScopeType.SINGLETON);
        context.register(noticeName, noticeType, ScopeType.SINGLETON);
        context.register("noticeListener", NoticeListener.class, ScopeType.SINGLETON);
        context.register("auditListener", AuditListener.class, ScopeType.SINGLETON);
        context.register("borrowWorkflow", BorrowWorkflow.class, ScopeType.SINGLETON);
        context.register("returnWorkflow", ReturnWorkflow.class, ScopeType.SINGLETON);
        context.register("libraryService", LibraryService.class, ScopeType.SINGLETON);
    }

    /**
     * Adds the two success listeners in a fixed order (notice first, audit second).
     *
     * <p>This stays in the entry layer on purpose: the publisher is a business object, and
     * MiniSpring does not provide collection injection or a framework-level event bus.</p>
     */
    public static void attachListeners(MiniApplicationContext context) {
        BorrowEventPublisher publisher = context.getBean(BorrowEventPublisher.class);
        publisher.addListener(context.getBean(NoticeListener.class));
        publisher.addListener(context.getBean(AuditListener.class));
    }
}
