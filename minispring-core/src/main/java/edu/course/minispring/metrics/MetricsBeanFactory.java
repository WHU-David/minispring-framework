package edu.course.minispring.metrics;

import edu.course.minispring.factory.BeanFactory;

import java.util.Objects;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Supplier;

/**
 * {@link BeanFactory} 的统计装饰器，只统计外部 getBean 请求。
 *
 * <p>查找、创建和注入仍由被装饰对象完成。递归解析构造器依赖发生在
 * {@code DefaultBeanFactory} 内部，不经过本装饰器，因此不会重复计数。
 * 快照由成功、失败两个计数器相加得到，始终满足 {@code total = success + failed}。</p>
 */
public final class MetricsBeanFactory implements BeanFactory {

    private final BeanFactory delegate;
    private final AtomicLong successfulRequests = new AtomicLong();
    private final AtomicLong failedRequests = new AtomicLong();

    public MetricsBeanFactory(BeanFactory delegate) {
        this.delegate = Objects.requireNonNull(delegate, "delegate must not be null");
    }

    @Override
    public Object getBean(String name) {
        return recordAccess(() -> delegate.getBean(name));
    }

    @Override
    public <T> T getBean(Class<T> type) {
        return recordAccess(() -> delegate.getBean(type));
    }

    /**
     * 计数器快照；读取快照本身不算一次访问，不计数。
     */
    public BeanAccessStats snapshot() {
        long succeeded = successfulRequests.get();
        long failed = failedRequests.get();
        return new BeanAccessStats(succeeded + failed, succeeded, failed);
    }

    private <T> T recordAccess(Supplier<T> access) {
        try {
            T value = access.get();
            successfulRequests.incrementAndGet();
            return value;
        } catch (RuntimeException failure) {
            failedRequests.incrementAndGet();
            throw failure;
        }
    }
}
