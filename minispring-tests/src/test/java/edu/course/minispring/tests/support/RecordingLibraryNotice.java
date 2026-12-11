package edu.course.minispring.tests.support;

import edu.course.demo.library.notice.NoticeSender;

import java.util.ArrayList;
import java.util.List;

/**
 * 图书通知边界的记录型替身；借阅被拒绝时也用它证明通知没有被调用。
 */
public class RecordingLibraryNotice implements NoticeSender {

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
