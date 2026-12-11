package edu.course.demo.library.notice;

import edu.course.demo.library.exception.NotificationException;
import edu.course.demo.library.legacy.LegacySmsClient;

import java.util.Objects;

/**
 * 把不可修改的 {@link LegacySmsClient} 适配为 {@link NoticeSender}。
 *
 * <p>适配器负责参数与返回值的转换；第三方返回 false 时抛出
 * {@link NotificationException}，不把 boolean 泄漏给业务层。</p>
 *
 * <p>已知限制：领域模型没有电话号码，recipient 会原样作为 phone 传入。</p>
 */
public final class SmsNoticeAdapter implements NoticeSender {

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
