package edu.course.demo.venue.notice;

/**
 * Venue notification boundary. Implementations may be email or another
 * recording test double.
 */
public interface NoticeSender {

    void send(String recipient, String message);
}
