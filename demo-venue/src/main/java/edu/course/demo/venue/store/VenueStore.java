package edu.course.demo.venue.store;

import java.util.ArrayList;
import java.util.List;

/**
 * In-memory venue register. Each successful registration is one record of the form
 * {@code activityId:room}.
 */
public class VenueStore {

    private final List<String> records = new ArrayList<>();

    public void save(String record) {
        records.add(record);
    }

    public int count() {
        return records.size();
    }

    /**
     * Read-only view of saved records, used by tests to prove the stored content.
     */
    public List<String> records() {
        return List.copyOf(records);
    }
}
