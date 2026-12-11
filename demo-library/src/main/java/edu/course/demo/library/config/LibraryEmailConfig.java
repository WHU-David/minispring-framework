package edu.course.demo.library.config;

import edu.course.demo.library.notice.EmailNoticeSender;
import edu.course.minispring.context.MiniApplicationContext;

/**
 * 邮件装配：只替换通知渠道，其余注册复用 {@link LibraryConfig}。
 */
public final class LibraryEmailConfig {

    private LibraryEmailConfig() {
    }

    /** 注册邮件通知实现。 */
    public static void register(MiniApplicationContext context) {
        LibraryConfig.register(context, "emailNotice", EmailNoticeSender.class);
    }
}
