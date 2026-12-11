package edu.course.demo.library.listener;

import edu.course.demo.library.domain.BorrowRecord;
import edu.course.demo.library.event.BorrowEventListener;
import edu.course.demo.library.event.BorrowSucceededEvent;
import edu.course.demo.library.notice.NoticeSender;

import java.util.Objects;

/**
 * 借阅成功通知：把结果转成一句业务文案，交给注入的通知渠道。
 *
 * <p>渠道（邮件实现或短信适配器）在装配时决定，本类不判断渠道类型，
 * 因此切换渠道不需要改这里。
 */
public final class NoticeListener implements BorrowEventListener {

    private final NoticeSender sender;

    public NoticeListener(NoticeSender sender) {
        this.sender = Objects.requireNonNull(sender, "sender must not be null");
    }

    @Override
    public void onBorrowSucceeded(BorrowSucceededEvent event) {
        BorrowRecord record = event.record();
        sender.send(record.borrowerId(), "借阅成功:" + record.bookId() + ":" + record.loanDays() + "天");
    }
}
