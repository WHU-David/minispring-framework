package edu.course.demo.venue.service;

import edu.course.demo.venue.api.VenueOperations;
import edu.course.demo.venue.notice.NoticeSender;
import edu.course.demo.venue.store.VenueStore;
import edu.course.minispring.annotation.Monitored;
import edu.course.minispring.annotation.Qualifier;

/**
 * Venue registration flow: save the record, build the receipt, notify the leader, return
 * the receipt. Choosing the notification channel is an assembly concern; this class only
 * sees the {@link NoticeSender} boundary.
 */
public class VenueService implements VenueOperations {

    private final VenueStore store;
    private final NoticeSender sender;

    public VenueService(VenueStore store, @Qualifier("emailNotice") NoticeSender sender) {
        this.store = store;
        this.sender = sender;
    }

    @Override
    @Monitored
    public String reserve(String activityId, String room, String leader) {
        String record = activityId + ":" + room;
        store.save(record);
        String receipt = "场地已登记:" + record;
        sender.send(leader, receipt);
        return receipt;
    }

    @Override
    public int getRegisteredCount() {
        return store.count();
    }
}
