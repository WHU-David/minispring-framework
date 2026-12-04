package edu.course.demo.library.api;

import edu.course.demo.library.domain.BookStatus;
import edu.course.demo.library.domain.BorrowRecord;
import edu.course.demo.library.domain.BorrowerType;

/**
 * Public library operations used by callers and tests.
 */
public interface LibraryOperations {

    BorrowRecord borrow(String borrowerId, BorrowerType borrowerType, String bookId);

    void returnBook(String borrowerId, String bookId);

    BookStatus getBookStatus(String bookId);

    int getBorrowRecordCount();
}
