package edu.course.minispring.tests.integration;

import edu.course.demo.venue.api.VenueOperations;
import edu.course.demo.venue.config.VenueConfig;
import edu.course.demo.venue.service.VenueService;
import edu.course.demo.venue.store.VenueStore;
import edu.course.minispring.context.MiniApplicationContext;
import edu.course.minispring.tests.support.RecordingTraceSink;
import edu.course.minispring.tests.support.RecordingVenueNotice;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.List;

import static edu.course.minispring.scope.ScopeType.SINGLETON;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * T14: venue receipt, stored record, notification content and the @Monitored trace must
 * all be correct when the service is obtained through the container as an interface.
 */
class VenueIntegrationTest {

    @Test
    void t14_reserveProducesReceiptRecordNotificationAndTrace() {
        RecordingTraceSink trace = new RecordingTraceSink();
        try (var ctx = new MiniApplicationContext(trace)) {
            ctx.register("venueStore", VenueStore.class, SINGLETON);
            ctx.register("emailNotice", RecordingVenueNotice.class, SINGLETON);
            ctx.register("venueService", VenueService.class, SINGLETON);
            ctx.start();

            VenueOperations venue = ctx.getBean(VenueOperations.class);
            assertTrue(Proxy.isProxyClass(venue.getClass()));
            assertSame(venue, ctx.getBean(VenueOperations.class));

            assertEquals("场地已登记:A-801:教学楼 201",
                    venue.reserve("A-801", "教学楼 201", "小林"));
            assertEquals(1, venue.getRegisteredCount());
            assertEquals(List.of("A-801:教学楼 201"), ctx.getBean(VenueStore.class).records());

            RecordingVenueNotice notice = ctx.getBean(RecordingVenueNotice.class);
            assertEquals(1, notice.count());
            assertEquals("小林", notice.lastRecipient());
            assertEquals("场地已登记:A-801:教学楼 201", notice.lastMessage());
            assertEquals(List.of("log-enter", "timer-start", "timer-end", "log-exit"), trace.lines());
        }
    }

    @Test
    void t14_defaultContextRunsTheDeclaredVenueConfig() {
        try (var ctx = new MiniApplicationContext()) {
            VenueConfig.register(ctx);
            ctx.start();

            VenueOperations venue = ctx.getBean(VenueOperations.class);
            assertTrue(Proxy.isProxyClass(venue.getClass()));
            assertSame(venue, ctx.getBean(VenueOperations.class));
            assertEquals("场地已登记:A-801:教学楼 201",
                    venue.reserve("A-801", "教学楼 201", "小林"));
            assertEquals(1, venue.getRegisteredCount());
        }
    }
}
