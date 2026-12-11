package edu.course.minispring.context;

import edu.course.minispring.aop.ProxyFactory;
import edu.course.minispring.aop.trace.SystemLoggerTraceSink;
import edu.course.minispring.aop.trace.TraceSink;
import edu.course.minispring.definition.*;
import edu.course.minispring.exception.ContainerClosedException;
import edu.course.minispring.factory.*;
import edu.course.minispring.lifecycle.DefaultLifecycleManager;
import edu.course.minispring.metrics.BeanAccessStats;
import edu.course.minispring.metrics.MetricsBeanFactory;
import edu.course.minispring.scope.*;
import java.util.*;
import java.util.function.*;

import static edu.course.minispring.scope.ScopeType.PROTOTYPE;
import static edu.course.minispring.scope.ScopeType.SINGLETON;

public final class MiniApplicationContext implements AutoCloseable {
    private enum State { NEW, RUNNING, CLOSED }

    private State state = State.NEW;
    private final DefaultBeanDefinitionRegistry registry = new DefaultBeanDefinitionRegistry();
    private final BeanFactory external;
    private final Supplier<BeanAccessStats> stats;
    private final Runnable cleanup;

    /**
     * Production assembly: one scope pair, one lifecycle manager and one proxy factory per
     * context, with {@link MetricsBeanFactory} wrapped exactly once at the outer boundary.
     */
    public MiniApplicationContext() {
        this(new SystemLoggerTraceSink());
    }

    /**
     * Same production wiring with an explicit trace sink, used by tests that need to
     * inspect the interceptor sequence without capturing the system logger.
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

    public MiniApplicationContext(Map<ScopeType, Scope> scopes,
                                  BiFunction<Object, BeanDefinition, Object> initializeAndExpose,
                                  UnaryOperator<BeanFactory> decorate,
                                  Supplier<BeanAccessStats> stats, Runnable cleanup) {
        this.external = decorate.apply(new DefaultBeanFactory(registry, scopes, initializeAndExpose));
        this.stats = stats;
        this.cleanup = cleanup;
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
