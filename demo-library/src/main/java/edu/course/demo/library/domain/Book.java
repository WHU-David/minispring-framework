package edu.course.demo.library.domain;

import edu.course.demo.library.domain.state.AvailableState;
import edu.course.demo.library.domain.state.BookState;

import java.util.Objects;

/**
 * 图书实体：只保存编号、书名和当前状态对象。
 *
 * <p>借还能否执行、执行后变成什么状态，全部由 {@link BookState} 决定，
 * 这里不做任何状态判断，避免状态规则散落到实体里。
 */
public final class Book {

    private final String id;
    private final String title;

    /** 每次迁移都换成状态对象给出的新状态，不回写状态对象内部。 */
    private BookState state;

    /** 新书默认可用。 */
    public Book(String id, String title) {
        this(id, title, new AvailableState());
    }

    /** 预置状态用：测试或演示需要直接构造已借出、维修中的图书。 */
    public Book(String id, String title, BookState state) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("bookId must not be blank");
        }
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("title must not be blank");
        }
        this.id = id;
        this.title = title;
        this.state = Objects.requireNonNull(state, "state must not be null");
    }

    /** 委托当前状态判断；拒绝时状态对象抛异常，图书状态保持不变。 */
    public void borrow() {
        state = state.borrow();
    }

    /** 归还同样委托状态判断，非借出状态会被状态对象拒绝。 */
    public void returnBook() {
        state = state.returnBook();
    }

    public BookStatus status() {
        return state.status();
    }

    public String id() {
        return id;
    }

    public String title() {
        return title;
    }
}
