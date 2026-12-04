package edu.course.minispring.definition;

import edu.course.minispring.scope.ScopeType;

import java.util.Objects;

/**
 * Immutable registration metadata. It does not hold a bean instance.
 */
public record BeanDefinition(String name, Class<?> beanClass, ScopeType scopeType) {

    public BeanDefinition {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Bean name must not be blank");
        }
        Objects.requireNonNull(beanClass, "beanClass must not be null");
        Objects.requireNonNull(scopeType, "scopeType must not be null");
    }
}
