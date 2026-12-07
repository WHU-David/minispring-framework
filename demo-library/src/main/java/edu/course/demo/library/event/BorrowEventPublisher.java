package edu.course.demo.library.event;

import java.util.ArrayList;
import java.util.List;

/**
 * 同步事件发布器：按登记顺序通知监听器，单个失败不阻断后续（ADR-005）。
 *
 * <p>发布时借阅结果已经提交，所以这里不抛异常、不回滚，只把失败记下来，
 * 供审计与测试核对“通知失败但审计仍然执行”。
 */
public final class BorrowEventPublisher {

    private final List<BorrowEventListener> listeners = new ArrayList<>();
    private final List<Failure> failures = new ArrayList<>();

    /** 按加入顺序登记；装配入口负责保证同一个监听器只加一次。 */
    public void addListener(BorrowEventListener listener) {
        listeners.add(listener);
    }

    public void publish(BorrowSucceededEvent event) {
        for (BorrowEventListener listener : listeners) {
            try {
                listener.onBorrowSucceeded(event);
            } catch (RuntimeException e) {
                failures.add(new Failure(listener.getClass().getSimpleName(), e));
            }
        }
    }

    /** 累计失败快照，按发生顺序；不清空，便于一次装配内多次借阅后统一查看。 */
    public List<Failure> failures() {
        return List.copyOf(failures);
    }

    /** 一条监听器失败：谁失败、为什么失败。 */
    public record Failure(String listener, RuntimeException error) {
    }
}
