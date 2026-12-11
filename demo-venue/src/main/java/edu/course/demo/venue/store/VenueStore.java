package edu.course.demo.venue.store;

import java.util.ArrayList;
import java.util.List;

/**
 * 内存场次记录；每条成功登记保存为 {@code activityId:room}。
 */
public final class VenueStore {

    private final List<String> records = new ArrayList<>();

    public void save(String record) {
        records.add(record);
    }

    public int count() {
        return records.size();
    }

    /**
     * 只读记录快照，供测试核对保存内容。
     */
    public List<String> records() {
        return List.copyOf(records);
    }
}
