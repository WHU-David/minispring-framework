package edu.course.demo.library.event;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 同步事件发布器：按登记顺序通知监听器，单个失败记录后继续（ADR-005）。
 */
public final class BorrowEventPublisher {

    private final List<BorrowEventListener> listeners = new ArrayList<>();
    private final List<Failure> failures = new ArrayList<>();

    /** 按顺序登记；装配层负责保证同一监听器只加一次。 */
    public void addListener(BorrowEventListener listener) {
        listeners.add(Objects.requireNonNull(listener, "listener must not be null"));
    }

    /** 发布一次成功事件；监听器异常不阻断后续监听器。 */
    public void publish(BorrowSucceededEvent event) {
        for (BorrowEventListener listener : listeners) {
            try {
                listener.onBorrowSucceeded(event);
            } catch (RuntimeException e) {
                failures.add(new Failure(listener.getClass().getSimpleName(), e));
            }
        }
    }

    /** 按发生顺序返回失败快照。 */
    public List<Failure> failures() {
        return List.copyOf(failures);
    }

    /** 一条监听器失败：监听器名称与异常。 */
    public record Failure(String listener, RuntimeException error) {
    }
}
