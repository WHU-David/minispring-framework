package edu.course.minispring.context;

import edu.course.minispring.aop.ProxyFactory;
import edu.course.minispring.aop.trace.SystemLoggerTraceSink;
import edu.course.minispring.aop.trace.TraceSink;
import edu.course.minispring.definition.BeanDefinition;
import edu.course.minispring.definition.DefaultBeanDefinitionRegistry;
import edu.course.minispring.exception.ContainerClosedException;
import edu.course.minispring.factory.DefaultBeanFactory;
import edu.course.minispring.lifecycle.DefaultLifecycleManager;
import edu.course.minispring.lifecycle.LifecycleManager;
import edu.course.minispring.metrics.BeanAccessStats;
import edu.course.minispring.metrics.MetricsBeanFactory;
import edu.course.minispring.scope.PrototypeScope;
import edu.course.minispring.scope.Scope;
import edu.course.minispring.scope.ScopeType;
import edu.course.minispring.scope.SingletonScope;

import java.util.Map;

import static edu.course.minispring.scope.ScopeType.PROTOTYPE;
import static edu.course.minispring.scope.ScopeType.SINGLETON;

/**
 * 容器对外外观：统一注册、启动、获取、统计和关闭入口。
 */
public final class MiniApplicationContext implements AutoCloseable {
    private enum State { NEW, RUNNING, CLOSED }

    private final DefaultBeanDefinitionRegistry registry = new DefaultBeanDefinitionRegistry();
    private final SingletonScope singletons = new SingletonScope();
    private final LifecycleManager lifecycle = new DefaultLifecycleManager();
    private final MetricsBeanFactory metrics;
    private State state = State.NEW;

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
        var proxies = new ProxyFactory(trace);
        Map<ScopeType, Scope> scopes = Map.of(
                SINGLETON, singletons,
                PROTOTYPE, new PrototypeScope());

        var base = new DefaultBeanFactory(registry, scopes,
                (target, definition) -> lifecycle.initializeAndExpose(target, definition,
                        () -> proxies.expose(target, definition)));
        this.metrics = new MetricsBeanFactory(base);
    }

    public void register(String name, Class<?> beanClass, ScopeType scopeType) {
        if (state != State.NEW) {
            throw new IllegalStateException("Registration requires NEW context: " + state);
        }
        // 只保存名称、实现类和复用规则。工厂在启动后的获取请求中按需创建 Bean。
        registry.register(new BeanDefinition(name, beanClass, scopeType));
    }

    public void start() {
        if (state == State.CLOSED) {
            throw new ContainerClosedException("Cannot restart closed context");
        }
        // 启动后才接受获取请求。这里仅切换状态。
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
        return metrics.getBean(name);
    }

    public <T> T getBean(Class<T> type) {
        requireRunning();
        return metrics.getBean(type);
    }

    public BeanAccessStats getBeanAccessStats() {
        return metrics.snapshot();
    }

    /**
     * 只在 RUNNING 时执行一次实际清理；重复调用或 NEW 状态直接进入 CLOSED。
     * 即使某个 {@code @Destroy} 失败，也会先清空 singleton 缓存再抛出汇总异常。
     */
    public void close() {
        if (state != State.RUNNING) {
            state = State.CLOSED;
            return;
        }
        state = State.CLOSED;
        try {
            lifecycle.close();
        } finally {
            singletons.clear();
        }
    }
}
