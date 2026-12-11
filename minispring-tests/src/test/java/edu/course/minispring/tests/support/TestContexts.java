package edu.course.minispring.tests.support;

import edu.course.minispring.context.MiniApplicationContext;
import edu.course.minispring.definition.BeanDefinition;
import edu.course.minispring.metrics.MetricsBeanFactory;
import edu.course.minispring.scope.Scope;
import edu.course.minispring.scope.ScopeType;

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
}
