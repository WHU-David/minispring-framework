package edu.course.demo.venue.config;

import edu.course.demo.venue.notice.CampusNoticeSender;
import edu.course.demo.venue.notice.EmailNoticeSender;
import edu.course.demo.venue.service.VenueService;
import edu.course.demo.venue.store.VenueStore;
import edu.course.minispring.context.MiniApplicationContext;
import edu.course.minispring.scope.ScopeType;

/**
 * Explicit registration for the venue demo. Both notice channels stay registered; the
 * email one is chosen by {@code @Qualifier("emailNotice")} on the service constructor.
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
