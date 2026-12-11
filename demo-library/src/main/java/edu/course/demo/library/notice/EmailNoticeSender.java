package edu.course.demo.library.notice;

/**
 * 模拟邮件通知：把消息输出到标准输出。
 */
public final class EmailNoticeSender implements NoticeSender {

    @Override
    public void send(String recipient, String message) {
        System.out.println("邮件模拟:" + recipient + ":" + message);
    }
}
