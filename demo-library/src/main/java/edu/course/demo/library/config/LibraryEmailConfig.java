package edu.course.demo.library.config;

import edu.course.demo.library.notice.EmailNoticeSender;
import edu.course.minispring.context.MiniApplicationContext;

/**
 * Email variant of the library assembly: only the notification channel differs from
 * {@link LibrarySmsConfig}.
 */
public final class LibraryEmailConfig {

    private LibraryEmailConfig() {
    }

    public static void register(MiniApplicationContext context) {
        LibraryConfig.register(context, "emailNotice", EmailNoticeSender.class);
    }
}
