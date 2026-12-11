package edu.course.minispring.tests.support;

import edu.course.minispring.aop.ProxyFactory;
import edu.course.minispring.aop.trace.TraceSink;
import edu.course.minispring.context.MiniApplicationContext;
import edu.course.minispring.definition.BeanDefinition;
import edu.course.minispring.lifecycle.DefaultLifecycleManager;
import edu.course.minispring.metrics.MetricsBeanFactory;
import edu.course.minispring.scope.PrototypeScope;
import edu.course.minispring.scope.Scope;
import edu.course.minispring.scope.ScopeType;
import edu.course.minispring.scope.SingletonScope;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Contexts assembled from test collaborators while the production scopes (owner B) are
 * not available yet. The scope collaborators keep the documented semantics: singleton
 * caches one exposed object per bean name, prototype delegates on every request.
 */
public final class TestContexts {

    private TestContexts() {
    }

    public static Scope singletonScope() {
        return new Scope() {
            private final Map<String, Object> cache = new HashMap<>();

            @Override
            @SuppressWarnings("unchecked")
            public <T> T get(BeanDefinition definition, Supplier<T> creator) {
                if (!cache.containsKey(definition.name())) {
                    cache.put(definition.name(), creator.get());
                }
                return (T) cache.get(definition.name());
            }
        };
    }

    public static Scope prototypeScope() {
        // Scope#get is a generic method, so it cannot be written as a lambda.
        return new Scope() {
            @Override
            public <T> T get(BeanDefinition definition, Supplier<T> creator) {
                return creator.get();
            }
        };
    }

    public static Map<ScopeType, Scope> scopes() {
        Map<ScopeType, Scope> scopes = new EnumMap<>(ScopeType.class);
        scopes.put(ScopeType.SINGLETON, singletonScope());
        scopes.put(ScopeType.PROTOTYPE, prototypeScope());
        return scopes;
    }

    /**
     * Context whose external getBean requests pass through {@link MetricsBeanFactory}.
     * The decorator is installed by the production-style {@code decorate} hook, so the
     * statistics are read through {@code ctx.getBeanAccessStats()}.
     */
    public static MiniApplicationContext withMetrics() {
        MetricsBeanFactory[] installed = new MetricsBeanFactory[1];
        return new MiniApplicationContext(scopes(),
                (target, definition) -> target,
                factory -> {
                    installed[0] = new MetricsBeanFactory(factory);
                    return installed[0];
                },
                () -> installed[0].snapshot(),
                () -> {
                });
    }

    /**
     * Context without the decorator, for assertions about counting only.
     */
    public static MiniApplicationContext plain() {
        return new MiniApplicationContext(scopes(),
                (target, definition) -> target,
                factory -> factory,
                edu.course.minispring.metrics.BeanAccessStats::empty,
                () -> {
                });
    }

    /**
     * Context with the real scope, lifecycle and proxy components plus the metrics decorator:
     * used to prove the decorator does not change proxy or scope semantics (T13b).
     */
    public static MiniApplicationContext managedWithMetrics(TraceSink trace) {
        SingletonScope singletons = new SingletonScope();
        DefaultLifecycleManager lifecycle = new DefaultLifecycleManager();
        ProxyFactory proxies = new ProxyFactory(trace);
        MetricsBeanFactory[] installed = new MetricsBeanFactory[1];
        return new MiniApplicationContext(
                Map.of(ScopeType.SINGLETON, singletons, ScopeType.PROTOTYPE, new PrototypeScope()),
                (target, definition) -> lifecycle.initializeAndExpose(target, definition,
                        () -> proxies.expose(target, definition)),
                factory -> {
                    installed[0] = new MetricsBeanFactory(factory);
                    return installed[0];
                },
                () -> installed[0].snapshot(),
                () -> {
                    try {
                        lifecycle.close();
                    } finally {
                        singletons.clear();
                    }
                });
    }
}
