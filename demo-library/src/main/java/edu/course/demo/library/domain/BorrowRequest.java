package edu.course.demo.library.domain;

import java.util.Objects;

/**
 * 借阅请求；构造时校验借阅者、身份和图书编号。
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
