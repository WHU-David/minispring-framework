package edu.course.demo.venue.config;

import edu.course.demo.venue.notice.CampusNoticeSender;
import edu.course.demo.venue.notice.EmailNoticeSender;
import edu.course.demo.venue.service.VenueService;
import edu.course.demo.venue.store.VenueStore;
import edu.course.minispring.context.MiniApplicationContext;
import edu.course.minispring.scope.ScopeType;

/**
 * 场地示例的显式注册；两个通知渠道都保留，邮件渠道由 {@code @Qualifier} 选中。
 */
public final class VenueConfig {

    private VenueConfig() {
    }

    public static void register(MiniApplicationContext context) {
        context.register("venueStore", VenueStore.class, ScopeType.SINGLETON);
        context.register("campusNotice", CampusNoticeSender.class, ScopeType.SINGLETON);
        context.register("emailNotice", EmailNoticeSender.class, ScopeType.SINGLETON);
        context.register("venueService", VenueService.class, ScopeType.SINGLETON);
    }
}
