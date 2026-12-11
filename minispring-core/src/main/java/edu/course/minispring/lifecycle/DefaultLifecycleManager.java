package edu.course.minispring.lifecycle;

import edu.course.minispring.annotation.Destroy;
import edu.course.minispring.annotation.Init;
import edu.course.minispring.definition.BeanDefinition;
import edu.course.minispring.exception.BeanCreationException;
import edu.course.minispring.exception.LifecycleException;
import edu.course.minispring.scope.ScopeType;

import java.lang.annotation.Annotation;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Deque;
import java.util.List;
import java.util.function.Supplier;

public final class DefaultLifecycleManager implements LifecycleManager {
    private record SingletonTarget(String name, Object target, List<Method> destroyMethods) {}

    private final Deque<SingletonTarget> initializedSingletons = new ArrayDeque<>();
    private boolean closed;

    @Override
    public void initialize(Object target, BeanDefinition definition) {
        initializeAndExpose(target, definition, () -> target);
    }

    /** Runs init on the target and enlists it for cleanup after successful exposure. */
    public <T> T initializeAndExpose(Object target, BeanDefinition definition, Supplier<T> expose) {
        if (closed) {
            throw new IllegalStateException("Lifecycle manager is closed");
        }

        List<Method> initMethods = callbacks(definition, Init.class);
        List<Method> destroyMethods = callbacks(definition, Destroy.class);
        for (Method method : initMethods) {
            try {
                invoke(target, method);
            } catch (Throwable failure) {
                throw new BeanCreationException(callbackFailed(definition.name(), method), failure);
            }
        }

        T exposed = expose.get();
        if (definition.scopeType() == ScopeType.SINGLETON) {
            initializedSingletons.addLast(new SingletonTarget(definition.name(), target, destroyMethods));
        }
        return exposed;
    }

    @Override
    public void close() {
        if (closed) {
            return;
        }
        closed = true;
        List<LifecycleException> failures = new ArrayList<>();
        while (!initializedSingletons.isEmpty()) {
            SingletonTarget singleton = initializedSingletons.removeLast();
            for (Method method : singleton.destroyMethods()) {
                try {
                    invoke(singleton.target(), method);
                } catch (Throwable failure) {
                    failures.add(new LifecycleException(callbackFailed(singleton.name(), method), failure));
                }
            }
        }
        if (!failures.isEmpty()) {
            String details = String.join(", ", failures.stream().map(Throwable::getMessage).toList());
            LifecycleException aggregate = new LifecycleException("Singleton destruction failed: " + details);
            failures.forEach(aggregate::addSuppressed);
            throw aggregate;
        }
    }

    private static List<Method> callbacks(BeanDefinition definition, Class<? extends Annotation> annotation) {
        // getMethods includes inherited public callbacks, so check hidden declarations for invalid visibility.
        for (Class<?> type = definition.beanClass(); type != null; type = type.getSuperclass()) {
            for (Method method : type.getDeclaredMethods()) {
                if (method.isAnnotationPresent(annotation) && !Modifier.isPublic(method.getModifiers())) {
                    throw invalidCallback(definition, annotation, method);
                }
            }
        }

        List<Method> methods = Arrays.stream(definition.beanClass().getMethods())
                .filter(method -> !method.isBridge() && method.isAnnotationPresent(annotation))
                .sorted(Comparator.comparing(Method::getName))
                .toList();
        for (Method method : methods) {
            if (Modifier.isStatic(method.getModifiers()) || method.getParameterCount() != 0
                    || method.getReturnType() != void.class) {
                throw invalidCallback(definition, annotation, method);
            }
        }
        return methods;
    }

    private static LifecycleException invalidCallback(BeanDefinition definition,
                                                      Class<? extends Annotation> annotation, Method method) {
        return new LifecycleException("Bean '" + definition.name() + "' @" + annotation.getSimpleName()
                + " method must be public, non-static, no-arg and void: " + method);
    }

    private static void invoke(Object target, Method method) throws Throwable {
        try {
            if (!method.canAccess(target)) {
                method.trySetAccessible();
            }
            method.invoke(target);
        } catch (InvocationTargetException failure) {
            throw failure.getCause();
        }
    }

    private static String callbackFailed(String name, Method method) {
        return "Bean '" + name + "' callback " + method.getName() + " failed";
    }
}
