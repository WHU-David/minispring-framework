package edu.course.demo.library.domain;

/**
 * 成功借阅记录；loanDays 为借期天数。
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
