package edu.course.demo.library.api;

import edu.course.demo.library.domain.BookStatus;
import edu.course.demo.library.domain.BorrowRecord;
import edu.course.demo.library.domain.BorrowerType;

/**
 * 图书借阅对外接口：借书、归还、查询状态与成功记录数。
 * 调用方只依赖本接口，不依赖具体服务或代理实现。
 */
public interface LibraryOperations {

    BorrowRecord borrow(String borrowerId, BorrowerType borrowerType, String bookId);

    void returnBook(String borrowerId, String bookId);

    BookStatus getBookStatus(String bookId);

    int getBorrowRecordCount();
}
