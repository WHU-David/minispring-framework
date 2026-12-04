package edu.course.minispring.scope;

import edu.course.minispring.definition.BeanDefinition;

import java.util.function.Supplier;

/**
 * Creates or reuses a bean according to its scope.
 */
public interface Scope {

    <T> T get(BeanDefinition definition, Supplier<T> creator);
}
