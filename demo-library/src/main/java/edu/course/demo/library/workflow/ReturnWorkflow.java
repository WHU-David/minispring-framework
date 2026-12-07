package edu.course.demo.library.workflow;

import edu.course.demo.library.domain.Book;
import edu.course.demo.library.domain.ReturnRequest;
import edu.course.demo.library.store.BookStore;

/**
 * 归还流程：只改变图书状态，不产生新记录，因此使用默认空钩子。
 *
 * <p>归还的产物是恢复可用的图书，调用方通常只关心“操作成功”。
 */
public final class ReturnWorkflow extends AbstractBorrowWorkflow<ReturnRequest, Book> {

    public ReturnWorkflow(BookStore bookStore) {
        super(bookStore);
    }

    @Override
    protected String bookIdOf(ReturnRequest request) {
        return request.bookId();
    }

    @Override
    protected Book doExecute(ReturnRequest request, Book book) {
        book.returnBook(); // 非借出状态由状态对象拒绝，状态保持不变
        return book;
    }
}
