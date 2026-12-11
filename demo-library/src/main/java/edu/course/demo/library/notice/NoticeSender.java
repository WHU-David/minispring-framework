package edu.course.demo.library.notice;

/**
 * 通知发送边界；邮件实现和短信适配器可互换。
 */
public interface NoticeSender {

    void send(String recipient, String message);
}
