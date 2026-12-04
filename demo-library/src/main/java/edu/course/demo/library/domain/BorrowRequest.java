package edu.course.demo.library.domain;

import java.util.Objects;

/**
 * Input value for a borrow operation.
 */
public record BorrowRequest(String borrowerId, BorrowerType borrowerType, String bookId) {

    public BorrowRequest {
        if (borrowerId == null || borrowerId.isBlank()) {
            throw new IllegalArgumentException("borrowerId must not be blank");
        }
        Objects.requireNonNull(borrowerType, "borrowerType must not be null");
        if (bookId == null || bookId.isBlank()) {
            throw new IllegalArgumentException("bookId must not be blank");
        }
    }
}
