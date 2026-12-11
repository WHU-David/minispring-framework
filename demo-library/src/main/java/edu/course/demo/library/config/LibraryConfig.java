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
 * 两套图书装配共用的注册入口。
 *
 * <p>除通知渠道外，其余协作对象完全一致；调用方必须提供唯一的
 * {@link NoticeSender} 实现，否则按类型注入会歧义。</p>
 */
public final class LibraryConfig {

    private LibraryConfig() {
    }

    /** 注册共用协作对象；通知渠道由 noticeName/noticeType 指定。 */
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
     * 按固定顺序登记通知与审计监听器。
     *
     * <p>监听器装配放在入口层：发布器是业务对象，容器不提供集合注入或事件总线。
     * 调用方只调用一次，重复调用会让通知和审计各执行两次。</p>
     */
    public static void attachListeners(MiniApplicationContext context) {
        BorrowEventPublisher publisher = context.getBean(BorrowEventPublisher.class);
        publisher.addListener(context.getBean(NoticeListener.class));
        publisher.addListener(context.getBean(AuditListener.class));
    }
}
