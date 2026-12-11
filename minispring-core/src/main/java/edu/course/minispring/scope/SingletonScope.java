package edu.course.minispring.scope;

import edu.course.minispring.definition.BeanDefinition;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

/** Caches the exposed object under its name in one container. */
public final class SingletonScope implements Scope {
    private final Map<String, Object> instances = new HashMap<>();

    @Override
    @SuppressWarnings("unchecked")
    public <T> T get(BeanDefinition definition, Supplier<T> creator) {
        String name = definition.name();
        if (!instances.containsKey(name)) {
            // Resolving dependencies may populate this map before the creator returns.
            instances.put(name, creator.get());
        }
        return (T) instances.get(name);
    }

    public void clear() {
        instances.clear();
    }
}
