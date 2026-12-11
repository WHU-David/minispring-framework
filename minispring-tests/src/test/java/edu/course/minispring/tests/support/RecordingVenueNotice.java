package edu.course.minispring.tests.support;

import edu.course.demo.venue.notice.NoticeSender;

import java.util.ArrayList;
import java.util.List;

/**
 * 场地通知边界的记录型替身：不打印、不发送，测试改为断言捕获到的调用。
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
