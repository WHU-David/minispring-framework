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
 * T14 与 V01/V02：场地示例运行在真正拥有 scope、lifecycle 和 JDK 代理的容器上，
 * 而不是测试自造的协作对象。
 *
 * <p>这里证明四件事：回执、落库记录与登记数量一致；{@code @Qualifier} 选中指定渠道；
 * {@code reserve} 上的轨迹固定四段；查询方法不经过拦截器。</p>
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
            // 两个渠道都注册着，只有记录型替身可观察；这里收到通知，
            // 就说明 @Qualifier("emailNotice") 确实选中了邮件渠道。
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
