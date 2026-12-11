package edu.course.demo.library.config;

import edu.course.demo.library.legacy.LegacySmsClient;
import edu.course.demo.library.notice.SmsNoticeAdapter;
import edu.course.minispring.context.MiniApplicationContext;
import edu.course.minispring.scope.ScopeType;

/**
 * SMS variant of the library assembly.
 *
 * <p>The third-party client is registered as an ordinary bean and the adapter is the only
 * {@code NoticeSender}; neither the workflow nor the notice listener knows that the
 * channel changed.</p>
 */
public final class LibrarySmsConfig {

    private LibrarySmsConfig() {
    }

    public static void register(MiniApplicationContext context) {
        context.register("legacySmsClient", LegacySmsClient.class, ScopeType.SINGLETON);
        LibraryConfig.register(context, "smsNotice", SmsNoticeAdapter.class);
    }
}
