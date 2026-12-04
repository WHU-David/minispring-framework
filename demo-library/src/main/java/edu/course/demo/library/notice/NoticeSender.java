package edu.course.demo.library.notice;

/**
 * Library notification boundary. The email implementation and the SMS adapter
 * implement this same interface.
 */
public interface NoticeSender {

    void send(String recipient, String message);
}
