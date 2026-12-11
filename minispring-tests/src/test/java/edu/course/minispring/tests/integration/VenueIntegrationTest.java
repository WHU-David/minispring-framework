package edu.course.minispring.tests.integration;

import edu.course.demo.venue.api.VenueOperations;
import edu.course.demo.venue.config.VenueConfig;
import edu.course.demo.venue.notice.CampusNoticeSender;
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
 * T14 and V01/V02: the venue demo runs on a container that really owns scope, lifecycle
 * and the JDK proxy, not on test-collaborator scopes.
 *
 * <p>What is proven here: the receipt, the stored record and the registration count; the
 * {@code @Qualifier} channel choice; and the four-segment interceptor trace on
 * {@code reserve}, with query methods left untouched.</p>
 */
class VenueIntegrationTest {

    private static final List<String> TRACE =
            List.of("log-enter", "timer-start", "timer-end", "log-exit");

    @Test
    void t14_venueRegistrationSavesRecordReturnsReceiptAndTracesOnce() {
        var trace = new RecordingTraceSink();
        try (var ctx = new MiniApplicationContext(trace)) {
            VenueConfig.register(ctx);
            ctx.start();

            VenueOperations venue = ctx.getBean(VenueOperations.class);
            assertTrue(Proxy.isProxyClass(venue.getClass()), "reserve is @Monitored, so lookups return a proxy");

            String receipt = venue.reserve("A-801", "教学楼 201", "小林");

            assertEquals("场地已登记:A-801:教学楼 201", receipt);
            assertEquals(List.of("A-801:教学楼 201"), ctx.getBean(VenueStore.class).records());
            assertEquals(1, venue.getRegisteredCount());
            assertEquals(TRACE, trace.lines());
        }
    }

    @Test
    void t14_qualifierSelectsTheEmailChannelAndNoticeMatchesReceipt() {
        var trace = new RecordingTraceSink();
        try (var ctx = new MiniApplicationContext(trace)) {
            // Both channels stay registered; only the recording one is observable, so a
            // notification arriving here proves @Qualifier("emailNotice") picked it.
            ctx.register("venueStore", VenueStore.class, SINGLETON);
            ctx.register("campusNotice", CampusNoticeSender.class, SINGLETON);
            ctx.register("emailNotice", RecordingVenueNotice.class, SINGLETON);
            ctx.register("venueService", VenueService.class, SINGLETON);
            ctx.start();

            String receipt = ctx.getBean(VenueOperations.class).reserve("A-802", "体育馆", "小周");

            RecordingVenueNotice notices = ctx.getBean(RecordingVenueNotice.class);
            assertEquals(1, notices.count());
            assertEquals("小周", notices.lastRecipient());
            assertEquals(receipt, notices.lastMessage());
            assertEquals("场地已登记:A-802:体育馆", receipt);
        }
    }

    @Test
    void v02_twoLookupsShareOneProxyAndQueriesAreNotIntercepted() {
        var trace = new RecordingTraceSink();
        try (var ctx = new MiniApplicationContext(trace)) {
            VenueConfig.register(ctx);
            ctx.start();

            VenueOperations first = ctx.getBean(VenueOperations.class);
            VenueOperations second = ctx.getBean(VenueOperations.class);
            assertSame(first, second, "singleton must expose the same proxy to every caller");

            first.reserve("A-803", "图书馆报告厅", "小陈");
            assertEquals(TRACE, trace.lines(), "one call must produce exactly one four-segment trace");

            trace.clear();
            assertEquals(1, second.getRegisteredCount());
            assertTrue(trace.lines().isEmpty(), "getRegisteredCount is not @Monitored");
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
