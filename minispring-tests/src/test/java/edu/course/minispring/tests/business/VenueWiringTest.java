package edu.course.minispring.tests.business;

import edu.course.demo.venue.api.VenueOperations;
import edu.course.demo.venue.config.VenueConfig;
import edu.course.demo.venue.notice.EmailNoticeSender;
import edu.course.demo.venue.notice.NoticeSender;
import edu.course.minispring.exception.AmbiguousBeanException;
import edu.course.minispring.tests.support.TestContexts;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Venue assembly through the real registry and factory: explicit registration, two
 * notice channels, {@code @Qualifier} selection and interface-type lookup.
 *
 * <p>Scope: this is the business half of V01. The {@code @Monitored} proxy and the
 * interceptor trace are asserted by T14 once B's ProxyFactory is wired into the context;
 * this test intentionally runs without a proxy.</p>
 */
class VenueWiringTest {

    @Test
    void venueConfigRegistersQualifierAndInterfaceLookup() {
        try (var ctx = TestContexts.plain()) {
            VenueConfig.register(ctx);
            ctx.start();

            VenueOperations operations = ctx.getBean(VenueOperations.class);

            assertEquals("场地已登记:A-801:教学楼 201",
                    operations.reserve("A-801", "教学楼 201", "小林"));
            assertEquals(1, operations.getRegisteredCount());
        }
    }

    @Test
    void bothChannelsStayRegisteredSoTypeLookupIsAmbiguous() {
        try (var ctx = TestContexts.plain()) {
            VenueConfig.register(ctx);
            ctx.start();

            assertInstanceOf(EmailNoticeSender.class, ctx.getBean("emailNotice"));
            assertThrows(AmbiguousBeanException.class, () -> ctx.getBean(NoticeSender.class));
        }
    }
}
