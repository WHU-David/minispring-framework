package edu.course.minispring.scope;

import edu.course.minispring.definition.BeanDefinition;

import java.util.function.Supplier;

/**
 * 按作用域创建或复用对象。
 */
public interface Scope {

    /** 工厂把完整的创建流程交给 creator，由作用域决定何时调用它。 */
    <T> T get(BeanDefinition definition, Supplier<T> creator);
}
