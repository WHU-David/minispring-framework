package edu.course.minispring.tests.support;

import edu.course.minispring.aop.ProxyFactory;
import edu.course.minispring.aop.trace.TraceSink;
import edu.course.minispring.context.MiniApplicationContext;
import edu.course.minispring.lifecycle.DefaultLifecycleManager;
import edu.course.minispring.metrics.BeanAccessStats;
import edu.course.minispring.scope.PrototypeScope;
import edu.course.minispring.scope.SingletonScope;

import java.util.Map;

import static edu.course.minispring.scope.ScopeType.PROTOTYPE;
import static edu.course.minispring.scope.ScopeType.SINGLETON;

public final class ManagedContexts {
    private ManagedContexts() {}

    public static MiniApplicationContext withTrace(TraceSink trace) {
        var singletons = new SingletonScope();
        var lifecycle = new DefaultLifecycleManager();
        var proxies = new ProxyFactory(trace);
        return new MiniApplicationContext(Map.of(SINGLETON, singletons, PROTOTYPE, new PrototypeScope()),
                (target, definition) -> lifecycle.initializeAndExpose(target, definition,
                        () -> proxies.expose(target, definition)),
                factory -> factory, BeanAccessStats::empty, () -> {
                    try {
                        lifecycle.close();
                    } finally {
                        singletons.clear();
                    }
                });
    }
}
