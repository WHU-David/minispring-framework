package edu.course.minispring.lifecycle;

import edu.course.minispring.definition.BeanDefinition;

import java.util.function.Supplier;

/**
 * Applies init callbacks, exposes the object callers should see, and destroys
 * successfully initialized singleton targets in reverse initialization order.
 */
public interface LifecycleManager {

    /**
     * Runs {@code @Init} on the raw target, then exposes it (for example through a proxy).
     * The raw singleton target is enlisted for destruction only after exposure succeeds.
     */
    <T> T initializeAndExpose(Object target, BeanDefinition definition, Supplier<T> expose);

    void close();
}
