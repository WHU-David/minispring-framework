package edu.course.demo.venue.notice;

/**
 * 模拟邮件通知；以 {@code emailNotice} 注册，由 {@code @Qualifier} 选中。
 */
public final class EmailNoticeSender implements NoticeSender {

    @Override
    public void send(String recipient, String message) {
        System.out.println("邮件模拟:" + recipient + ":" + message);
    }
}
