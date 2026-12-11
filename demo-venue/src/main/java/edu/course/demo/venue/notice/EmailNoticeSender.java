package edu.course.demo.venue.notice;

/**
 * Simulated email notice for venue registration. Registered as {@code emailNotice} and
 * selected by {@code @Qualifier} in {@code VenueService}.
 */
public class EmailNoticeSender implements NoticeSender {

    @Override
    public void send(String recipient, String message) {
        System.out.println("邮件模拟:" + recipient + ":" + message);
    }
}
