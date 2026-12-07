package edu.course.demo.library.service;

import edu.course.demo.library.api.LibraryOperations;
import edu.course.demo.library.domain.BookStatus;
import edu.course.demo.library.domain.BorrowRecord;
import edu.course.demo.library.domain.BorrowRequest;
import edu.course.demo.library.domain.BorrowerType;
import edu.course.demo.library.domain.ReturnRequest;
import edu.course.demo.library.store.BookStore;
import edu.course.demo.library.store.BorrowRecordStore;
import edu.course.demo.library.workflow.BorrowWorkflow;
import edu.course.demo.library.workflow.ReturnWorkflow;
import edu.course.minispring.annotation.Monitored;

import java.util.Objects;

/**
 * 借阅对外入口：只组装请求、转发查询，业务规则都在状态、策略与流程里。
 *
 * <p>构造器即装配声明，四个协作者都由容器按类型注入。
 */
public final class LibraryService implements LibraryOperations {

    private final BorrowWorkflow borrowWorkflow;
    private final ReturnWorkflow returnWorkflow;
    private final BookStore bookStore;
    private final BorrowRecordStore recordStore;

    public LibraryService(BorrowWorkflow borrowWorkflow, ReturnWorkflow returnWorkflow,
                          BookStore bookStore, BorrowRecordStore recordStore) {
        this.borrowWorkflow = Objects.requireNonNull(borrowWorkflow, "borrowWorkflow must not be null");
        this.returnWorkflow = Objects.requireNonNull(returnWorkflow, "returnWorkflow must not be null");
        this.bookStore = Objects.requireNonNull(bookStore, "bookStore must not be null");
        this.recordStore = Objects.requireNonNull(recordStore, "recordStore must not be null");
    }

    /** 唯一需要日志与耗时的业务方法；经容器获取接口时由代理增强。 */
    @Override
    @Monitored
    public BorrowRecord borrow(String borrowerId, BorrowerType borrowerType, String bookId) {
        return borrowWorkflow.execute(new BorrowRequest(borrowerId, borrowerType, bookId));
    }

    /** 归还只关心图书；归还人与借阅人是否一致不在本项目范围。 */
    @Override
    public void returnBook(String borrowerId, String bookId) {
        returnWorkflow.execute(new ReturnRequest(borrowerId, bookId));
    }

    @Override
    public BookStatus getBookStatus(String bookId) {
        return bookStore.require(bookId).status();
    }

    @Override
    public int getBorrowRecordCount() {
        return recordStore.count();
    }
}
