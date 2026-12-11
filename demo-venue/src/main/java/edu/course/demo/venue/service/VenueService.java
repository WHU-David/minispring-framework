package edu.course.demo.venue.service;

import edu.course.demo.venue.api.VenueOperations;
import edu.course.demo.venue.notice.NoticeSender;
import edu.course.demo.venue.store.VenueStore;
import edu.course.minispring.annotation.Monitored;
import edu.course.minispring.annotation.Qualifier;

import java.util.Objects;

/**
 * 场地登记流程：保存记录、生成回执、通知负责人、返回回执。
 * 通知渠道由装配决定，本类只依赖 {@link NoticeSender} 边界。
 */
public final class VenueService implements VenueOperations {

    private final VenueStore store;
    private final NoticeSender sender;

    public VenueService(VenueStore store, @Qualifier("emailNotice") NoticeSender sender) {
        this.store = Objects.requireNonNull(store, "store must not be null");
        this.sender = Objects.requireNonNull(sender, "sender must not be null");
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
