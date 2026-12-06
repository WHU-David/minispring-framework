package edu.course.demo.library.notice;

import edu.course.demo.library.exception.NotificationException;
import edu.course.demo.library.legacy.LegacySmsClient;

import java.util.Objects;

/**
 * Adapts the immutable third-party SMS client to the {@link NoticeSender} boundary.
 *
 * <p>{@code LegacySmsClient} keeps its class declaration and public method signature; the
 * adapter owns the impedance mismatch (recipient vs. phone argument, boolean result vs.
 * exception). Switching channels therefore only changes assembly, not the borrowing
 * workflow or the notice listener.</p>
 *
 * <p>Known limitation: the domain model has no phone number, so the {@code recipient}
 * identifier is passed through as {@code phone} unchanged.</p>
 */
public class SmsNoticeAdapter implements NoticeSender {

    private final LegacySmsClient client;

    public SmsNoticeAdapter(LegacySmsClient client) {
        this.client = Objects.requireNonNull(client, "client must not be null");
    }

    @Override
    public void send(String recipient, String message) {
        if (!client.pushText(recipient, message)) {
            throw new NotificationException("SMS push failed for recipient " + recipient);
        }
    }
}
