package edu.course.minispring.scope;

import edu.course.minispring.definition.BeanDefinition;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * 按 Bean 名称缓存最终对外对象；同一容器内重复获取返回同一引用。
 */
public final class SingletonScope implements Scope {
    // 每个容器持有自己的缓存。键是注册名称，值是调用方最终拿到的对象，可能是代理。
    private final Map<String, Object> instances = new HashMap<>();

    @Override
    @SuppressWarnings("unchecked")
    public <T> T get(BeanDefinition definition, Supplier<T> creator) {
        String name = definition.name();
        if (!instances.containsKey(name)) {
            // 创建本 Bean 期间会创建并缓存它的依赖，等于在 creator.get() 里回写本表；
            // computeIfAbsent 的映射函数修改同一 Map 会抛 ConcurrentModificationException，
            // 因此先判断、后写入。
            // creator 完成依赖装配、初始化和按需代理后，put 才会保存结果。
            instances.put(name, creator.get());
        }
        return (T) instances.get(name);
    }

    public void clear() {
        instances.clear();
    }
}
