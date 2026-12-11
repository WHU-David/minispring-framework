package edu.course.minispring.tests.support;

import edu.course.demo.venue.notice.NoticeSender;

import java.util.ArrayList;
import java.util.List;

/**
 * Recording test double for the venue notification boundary. It never prints or sends
 * anything; tests assert on the captured calls instead.
 */
public class RecordingVenueNotice implements NoticeSender {

    private final List<String> recipients = new ArrayList<>();
    private final List<String> messages = new ArrayList<>();

    @Override
    public void send(String recipient, String message) {
        recipients.add(recipient);
        messages.add(message);
    }

    public int count() {
        return messages.size();
    }

    public String lastRecipient() {
        return recipients.isEmpty() ? null : recipients.get(recipients.size() - 1);
    }

    public String lastMessage() {
        return messages.isEmpty() ? null : messages.get(messages.size() - 1);
    }

    public List<String> messages() {
        return List.copyOf(messages);
    }
}
