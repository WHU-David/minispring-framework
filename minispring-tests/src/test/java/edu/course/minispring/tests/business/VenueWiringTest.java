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
 * Venue assembly through the real registry and factory: explicit registration, two
 * notice channels, {@code @Qualifier} selection and interface-type lookup.
 *
 * <p>Scope: this is the business half of V01. The same production wiring is used,
 * including the {@code @Monitored} proxy; the interceptor trace itself is asserted in
 * T14 by {@link edu.course.minispring.tests.integration.VenueIntegrationTest}.</p>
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
