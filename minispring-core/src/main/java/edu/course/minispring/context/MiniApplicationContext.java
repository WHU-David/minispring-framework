package edu.course.minispring.context;

import edu.course.minispring.definition.*;
import edu.course.minispring.exception.ContainerClosedException;
import edu.course.minispring.factory.*;
import edu.course.minispring.metrics.BeanAccessStats;
import edu.course.minispring.scope.*;
import java.util.*;
import java.util.function.*;

public final class MiniApplicationContext implements AutoCloseable {
    private enum State { NEW, RUNNING, CLOSED }

    private State state = State.NEW;
    private final DefaultBeanDefinitionRegistry registry = new DefaultBeanDefinitionRegistry();
    private final BeanFactory external;
    private final Supplier<BeanAccessStats> stats;
    private final Runnable cleanup;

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
