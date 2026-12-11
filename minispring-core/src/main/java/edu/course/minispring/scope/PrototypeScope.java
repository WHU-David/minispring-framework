package edu.course.minispring.scope;

import edu.course.minispring.definition.BeanDefinition;

import java.util.function.Supplier;

public final class PrototypeScope implements Scope {
    @Override
    public <T> T get(BeanDefinition definition, Supplier<T> creator) {
        return creator.get();
    }
}
