package edu.course.demo.library.workflow;

import edu.course.demo.library.domain.Book;
import edu.course.demo.library.store.BookStore;

import java.util.Objects;

/**
 * 借还共用的流程骨架：定位图书 → 执行 → 提交后回调。
 *
 * <p>顺序写在 {@link #execute} 里且为 final，子类只能填“执行”，
 * 需要提交后动作（例如发布事件）时覆写 {@link #afterCommitted}。
 * 执行步骤抛异常时，提交后回调不会发生，这是“拒绝零副作用”的结构保证。
 *
 * @param <I> 请求类型：借阅为 BorrowRequest，归还为 ReturnRequest
 * @param <R> 执行产物：借阅产出记录，归还产出恢复后的图书
 */
public abstract class AbstractBorrowWorkflow<I, R> {

    private final BookStore bookStore;

    protected AbstractBorrowWorkflow(BookStore bookStore) {
        this.bookStore = Objects.requireNonNull(bookStore, "bookStore must not be null");
    }

    public final R execute(I request) {
        Book book = bookStore.require(bookIdOf(request)); // 校验：图书必须存在
        R result = doExecute(request, book);              // 执行：状态迁移，可能带借期与记录
        afterCommitted(request, book, result);            // 提交后：默认空，借阅覆写发布事件
        return result;
    }

    /** 从请求中取出目标图书编号；两种请求都带 bookId。 */
    protected abstract String bookIdOf(I request);

    /** 真正改变图书状态的地方；拒绝时直接抛异常，后续步骤不会执行。 */
    protected abstract R doExecute(I request, Book book);

    /** 提交成功后的扩展点，默认什么也不做。 */
    protected void afterCommitted(I request, Book book, R result) {
    }
}
