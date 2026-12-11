package edu.course.demo.library.store;

import edu.course.demo.library.domain.Book;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * 内存图书表：负责存取和重复编号校验，不参与状态判断。
 */
public final class BookStore {

    /** 保持插入顺序，便于演示输出稳定；业务不依赖该顺序。 */
    private final Map<String, Book> books = new LinkedHashMap<>();

    /** 上架图书；编号重复直接报错，避免静默覆盖。 */
    public void add(Book book) {
        Objects.requireNonNull(book, "book must not be null");
        if (books.putIfAbsent(book.id(), book) != null) {
            throw new IllegalArgumentException("duplicate book id: " + book.id());
        }
    }

    /** 按编号取书；不存在时直接拒绝错误输入。 */
    public Book require(String bookId) {
        Book book = books.get(bookId);
        if (book == null) {
            throw new IllegalArgumentException("unknown book id: " + bookId);
        }
        return book;
    }
}
