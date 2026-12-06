package edu.course.minispring.tests.business;

import edu.course.demo.venue.service.VenueService;
import edu.course.demo.venue.store.VenueStore;
import edu.course.minispring.tests.support.RecordingVenueNotice;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Venue business rules, checked without a container: saving, receipt format, notice
 * content and count. Container wiring, {@code @Qualifier} selection and the
 * {@code @Monitored} proxy are covered by T14 (integration).
 */
class VenueServiceTest {

    @Test
    void venueRegistrationSavesReceiptAndNotifiesLeader() {
        VenueStore store = new VenueStore();
        RecordingVenueNotice notice = new RecordingVenueNotice();
        VenueService service = new VenueService(store, notice);

        String receipt = service.reserve("A-801", "教学楼 201", "小林");

        assertEquals("场地已登记:A-801:教学楼 201", receipt);
        assertEquals(List.of("A-801:教学楼 201"), store.records());
        assertEquals(1, service.getRegisteredCount());
        assertEquals("小林", notice.lastRecipient());
        assertEquals(receipt, notice.lastMessage());
        assertEquals(1, notice.count());
    }

    @Test
    void repeatedRegistrationsAccumulateOneRecordEach() {
        VenueStore store = new VenueStore();
        VenueService service = new VenueService(store, new RecordingVenueNotice());

        service.reserve("A-801", "教学楼 201", "小林");
        service.reserve("A-802", "体育馆", "小周");

        assertEquals(2, service.getRegisteredCount());
        assertEquals(List.of("A-801:教学楼 201", "A-802:体育馆"), store.records());
    }
}
