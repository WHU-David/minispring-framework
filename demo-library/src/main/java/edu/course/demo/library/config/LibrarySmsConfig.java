package edu.course.demo.library.config;

import edu.course.demo.library.legacy.LegacySmsClient;
import edu.course.demo.library.notice.SmsNoticeAdapter;
import edu.course.minispring.context.MiniApplicationContext;
import edu.course.minispring.scope.ScopeType;

/**
 * 短信装配：注册不可修改的第三方客户端及其适配器。
 */
public final class LibrarySmsConfig {

    private LibrarySmsConfig() {
    }

    /** 注册短信客户端；适配器是唯一的 NoticeSender。 */
    public static void register(MiniApplicationContext context) {
        context.register("legacySmsClient", LegacySmsClient.class, ScopeType.SINGLETON);
        LibraryConfig.register(context, "smsNotice", SmsNoticeAdapter.class);
    }
}
