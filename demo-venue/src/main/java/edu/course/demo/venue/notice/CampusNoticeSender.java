package edu.course.demo.venue.notice;

/**
 * 模拟校园站内信；与邮件渠道并列注册，渠道选择由装配决定。
 */
public final class CampusNoticeSender implements NoticeSender {

    @Override
    public void send(String recipient, String message) {
        System.out.println("站内信:" + recipient + ":" + message);
    }
}
