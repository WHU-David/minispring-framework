package edu.course.demo.venue.notice;

/**
 * Simulated campus in-app notice. Kept registered next to the email channel so that
 * channel selection is an assembly decision, not a code branch in the service.
 */
public class CampusNoticeSender implements NoticeSender {

    @Override
    public void send(String recipient, String message) {
        System.out.println("站内信:" + recipient + ":" + message);
    }
}
