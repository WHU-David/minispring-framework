package edu.course.demo.library.domain;

/**
 * 归还操作的输入值。
 *
 * <p>归还只以图书为准，借阅者标识随请求保留，用于调用方留痕；
 * 两者都在构造时校验，坏输入在进入流程前就被拒绝。
 */
public record ReturnRequest(String borrowerId, String bookId) {

    public ReturnRequest {
        if (borrowerId == null || borrowerId.isBlank()) {
            throw new IllegalArgumentException("borrowerId must not be blank");
        }
        if (bookId == null || bookId.isBlank()) {
            throw new IllegalArgumentException("bookId must not be blank");
        }
    }
}
