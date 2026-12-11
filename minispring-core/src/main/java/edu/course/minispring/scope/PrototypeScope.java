package edu.course.minispring.scope;

import edu.course.minispring.definition.BeanDefinition;

import java.util.function.Supplier;

/**
 * 每次请求都委托创建新对象，不保存实例。
 */
public final class PrototypeScope implements Scope {
    @Override
    public <T> T get(BeanDefinition definition, Supplier<T> creator) {
        return creator.get();
    }
}
