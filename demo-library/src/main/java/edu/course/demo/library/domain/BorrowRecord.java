package edu.course.demo.library.domain;

/**
 * Successful borrow record. The loan period is stored in days.
 */
public record BorrowRecord(String borrowerId, String bookId, int loanDays) {

    public BorrowRecord {
        if (borrowerId == null || borrowerId.isBlank()) {
            throw new IllegalArgumentException("borrowerId must not be blank");
        }
        if (bookId == null || bookId.isBlank()) {
            throw new IllegalArgumentException("bookId must not be blank");
        }
        if (loanDays <= 0) {
            throw new IllegalArgumentException("loanDays must be positive");
        }
    }
}
