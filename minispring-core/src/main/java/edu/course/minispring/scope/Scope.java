package edu.course.minispring.scope;

import edu.course.minispring.definition.BeanDefinition;

import java.util.function.Supplier;

/**
 * 按作用域创建或复用对象。
 */
public interface Scope {

    <T> T get(BeanDefinition definition, Supplier<T> creator);
}
