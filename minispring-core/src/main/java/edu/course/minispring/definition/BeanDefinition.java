package edu.course.minispring.definition;

import edu.course.minispring.scope.ScopeType;

import java.util.Objects;

/**
 * 注册元数据：名称、实现类和作用域；不可变，不持有 Bean 实例。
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
