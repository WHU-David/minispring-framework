package edu.course.minispring.lifecycle;

import edu.course.minispring.definition.BeanDefinition;

/**
 * Applies init callbacks and destroys successfully initialized singleton
 * targets in reverse initialization order.
 */
public interface LifecycleManager {

    void initialize(Object target, BeanDefinition definition);

    void close();
}
