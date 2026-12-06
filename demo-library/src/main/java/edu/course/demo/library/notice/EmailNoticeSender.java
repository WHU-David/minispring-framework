package edu.course.demo.library.notice;

/**
 * Simulated email notice for library borrowing. One of the two interchangeable
 * {@code NoticeSender} implementations selected at assembly time.
 */
public class EmailNoticeSender implements NoticeSender {

    @Override
    public void send(String recipient, String message) {
        System.out.println("邮件模拟:" + recipient + ":" + message);
    }
}
