package edu.course.minispring.tests.business;

import edu.course.demo.venue.service.VenueService;
import edu.course.demo.venue.store.VenueStore;
import edu.course.minispring.tests.support.RecordingVenueNotice;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * 场地业务规则：不依赖容器，检查保存内容、回执格式、通知内容与计数。
 * 容器装配、{@code @Qualifier} 选择与 {@code @Monitored} 代理由 T14（集成）覆盖。
 */
class VenueServiceTest {

    @Test
    void v01_savesReceiptAndNotifiesLeader() {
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
    void v01_repeatedRegistrationsAccumulateOneRecordEach() {
        VenueStore store = new VenueStore();
        VenueService service = new VenueService(store, new RecordingVenueNotice());

        service.reserve("A-801", "教学楼 201", "小林");
        service.reserve("A-802", "体育馆", "小周");

        assertEquals(2, service.getRegisteredCount());
        assertEquals(List.of("A-801:教学楼 201", "A-802:体育馆"), store.records());
    }
}
