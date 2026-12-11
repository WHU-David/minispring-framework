package edu.course.minispring.scope;

import edu.course.minispring.definition.BeanDefinition;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * 按 Bean 名称缓存最终对外对象；同一容器内重复获取返回同一引用。
 */
public final class SingletonScope implements Scope {
    private final Map<String, Object> instances = new HashMap<>();

    @Override
    @SuppressWarnings("unchecked")
    public <T> T get(BeanDefinition definition, Supplier<T> creator) {
        String name = definition.name();
        if (!instances.containsKey(name)) {
            // 解析依赖时可能已提前写入缓存，因此先判断名称是否存在。
            instances.put(name, creator.get());
        }
        return (T) instances.get(name);
    }

    public void clear() {
        instances.clear();
    }
}
