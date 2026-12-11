package edu.course.demo.venue.notice;

/**
 * 场地通知边界；实现可以是邮件、站内信或测试记录器。
 */
public interface NoticeSender {

    void send(String recipient, String message);
}
