package edu.course.minispring.context;

import edu.course.minispring.aop.ProxyFactory;
import edu.course.minispring.aop.trace.SystemLoggerTraceSink;
import edu.course.minispring.aop.trace.TraceSink;
import edu.course.minispring.definition.BeanDefinition;
import edu.course.minispring.definition.DefaultBeanDefinitionRegistry;
import edu.course.minispring.exception.ContainerClosedException;
import edu.course.minispring.factory.BeanFactory;
import edu.course.minispring.factory.DefaultBeanFactory;
import edu.course.minispring.lifecycle.DefaultLifecycleManager;
import edu.course.minispring.metrics.BeanAccessStats;
import edu.course.minispring.metrics.MetricsBeanFactory;
import edu.course.minispring.scope.PrototypeScope;
import edu.course.minispring.scope.Scope;
import edu.course.minispring.scope.ScopeType;
import edu.course.minispring.scope.SingletonScope;

import java.util.Map;
import java.util.function.Supplier;

import static edu.course.minispring.scope.ScopeType.PROTOTYPE;
import static edu.course.minispring.scope.ScopeType.SINGLETON;

/**
 * 容器对外外观：统一注册、启动、获取、统计和关闭入口。
 */
public final class MiniApplicationContext implements AutoCloseable {
    private enum State { NEW, RUNNING, CLOSED }

    private State state = State.NEW;
    private final DefaultBeanDefinitionRegistry registry = new DefaultBeanDefinitionRegistry();
    private final BeanFactory external;
    private final Supplier<BeanAccessStats> stats;
    private final Runnable cleanup;

    /**
     * 生产装配：每个 Context 各创建一套 scope、lifecycle 与 proxy 协作者，
     * {@link MetricsBeanFactory} 只在最外层包装一次。
     */
    public MiniApplicationContext() {
        this(new SystemLoggerTraceSink());
    }

    /**
     * 复用同一套生产装配，仅替换轨迹接收器；测试用它断言拦截器顺序。
     */
    public MiniApplicationContext(TraceSink trace) {
        var singletons = new SingletonScope();
        var lifecycle = new DefaultLifecycleManager();
        var proxies = new ProxyFactory(trace);
        Map<ScopeType, Scope> scopes = Map.of(
                SINGLETON, singletons,
                PROTOTYPE, new PrototypeScope());

        var base = new DefaultBeanFactory(registry, scopes,
                (target, definition) -> lifecycle.initializeAndExpose(target, definition,
                        () -> proxies.expose(target, definition)));
        var metrics = new MetricsBeanFactory(base);
        this.external = metrics;
        this.stats = metrics::snapshot;
        this.cleanup = () -> {
            try {
                lifecycle.close();
            } finally {
                singletons.clear();
            }
        };
    }

    public void register(String name, Class<?> beanClass, ScopeType scopeType) {
        if (state != State.NEW) {
            throw new IllegalStateException("Registration requires NEW context: " + state);
        }
        registry.register(new BeanDefinition(name, beanClass, scopeType));
    }

    public void start() {
        if (state == State.CLOSED) {
            throw new ContainerClosedException("Cannot restart closed context");
        }
        state = State.RUNNING;
    }

    private void requireRunning() {
        if (state == State.CLOSED) {
            throw new ContainerClosedException("Context is closed");
        }
        if (state != State.RUNNING) {
            throw new IllegalStateException("Start context before lookup");
        }
    }

    public Object getBean(String name) {
        requireRunning();
        return external.getBean(name);
    }

    public <T> T getBean(Class<T> type) {
        requireRunning();
        return external.getBean(type);
    }

    public BeanAccessStats getBeanAccessStats() {
        return stats.get();
    }

    public void close() {
        State previous = state;
        state = State.CLOSED;
        if (previous == State.RUNNING) {
            cleanup.run();
        }
    }
}
