package edu.course.demo.venue.api;

/**
 * Public venue operations used by callers and tests.
 */
public interface VenueOperations {

    String reserve(String activityId, String room, String leader);

    int getRegisteredCount();
}
