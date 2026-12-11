package edu.course.minispring.tests.business;

import edu.course.demo.venue.api.VenueOperations;
import edu.course.demo.venue.config.VenueConfig;
import edu.course.demo.venue.notice.EmailNoticeSender;
import edu.course.demo.venue.notice.NoticeSender;
import edu.course.minispring.context.MiniApplicationContext;
import edu.course.minispring.exception.AmbiguousBeanException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * 用真实注册表与工厂装配场地示例：显式注册、两个通知渠道、
 * {@code @Qualifier} 选择，以及按接口类型获取。
 *
 * <p>范围说明：这里是 V01 的业务半边，装配与生产一致，包含 {@code @Monitored} 代理；
 * 拦截器轨迹本身由 T14 的 {@link edu.course.minispring.tests.integration.VenueIntegrationTest}
 * 断言。</p>
 */
class VenueWiringTest {

    @Test
    void v01_venueConfigRegistersQualifierAndInterfaceLookup() {
        try (var ctx = new MiniApplicationContext(message -> {})) {
            VenueConfig.register(ctx);
            ctx.start();

            VenueOperations operations = ctx.getBean(VenueOperations.class);

            assertEquals("场地已登记:A-801:教学楼 201",
                    operations.reserve("A-801", "教学楼 201", "小林"));
            assertEquals(1, operations.getRegisteredCount());
        }
    }

    @Test
    void v02_bothChannelsStayRegisteredSoTypeLookupIsAmbiguous() {
        try (var ctx = new MiniApplicationContext(message -> {})) {
            VenueConfig.register(ctx);
            ctx.start();

            assertInstanceOf(EmailNoticeSender.class, ctx.getBean("emailNotice"));
            assertThrows(AmbiguousBeanException.class, () -> ctx.getBean(NoticeSender.class));
        }
    }
}
