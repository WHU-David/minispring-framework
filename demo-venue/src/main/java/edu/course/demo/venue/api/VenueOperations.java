package edu.course.demo.venue.api;

/**
 * 场地登记对外接口。
 */
public interface VenueOperations {

    String reserve(String activityId, String room, String leader);

    int getRegisteredCount();
}
