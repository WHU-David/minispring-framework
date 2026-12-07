package edu.course.demo.library.store;

import edu.course.demo.library.domain.Book;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 内存图书表：按编号保存图书，由容器管理为单例。
 *
 * <p>只做存取，不判断状态、不创建记录；换数据库时才需要改本类。
 */
public final class BookStore {

    /** LinkedHashMap 只为演示时输出顺序稳定，业务不依赖顺序。 */
    private final Map<String, Book> books = new LinkedHashMap<>();

    /** 上架一本图书；编号重复立即报错，避免静默覆盖已有图书。 */
    public void add(Book book) {
        if (books.putIfAbsent(book.id(), book) != null) {
            throw new IllegalArgumentException("duplicate book id: " + book.id());
        }
    }

    /** 取图书；编号不存在说明调用方给了错误输入，直接报错而不是返回 null。 */
    public Book require(String bookId) {
        Book book = books.get(bookId);
        if (book == null) {
            throw new IllegalArgumentException("unknown book id: " + bookId);
        }
        return book;
    }
}
