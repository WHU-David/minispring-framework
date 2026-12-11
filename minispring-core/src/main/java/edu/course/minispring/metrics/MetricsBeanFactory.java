package edu.course.minispring.metrics;

import edu.course.minispring.factory.BeanFactory;

import java.util.Objects;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Supplier;

/**
 * Decorator over {@link BeanFactory} that counts external getBean requests.
 *
 * <p>The delegate keeps all lookup, creation and injection logic; this class only adds
 * counters. Recursive constructor-dependency resolution happens inside
 * {@code DefaultBeanFactory} and therefore never reaches this decorator, so it is not
 * counted. The snapshot is computed from the two counters instead of keeping a third
 * counter, so {@code total = success + failed} always holds.</p>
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
     * Immutable snapshot of the counters. Reading it is not an access and is not counted.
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
