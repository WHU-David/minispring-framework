package edu.course.minispring.definition;

import java.util.Collection;
import java.util.Optional;

/**
 * 保存 Bean 定义；注册只记录元数据，不创建对象。
 */
public interface BeanDefinitionRegistry {

    void register(BeanDefinition definition);

    Optional<BeanDefinition> find(String name);

    Collection<BeanDefinition> getAll();

    default boolean contains(String name) {
        return find(name).isPresent();
    }
}
