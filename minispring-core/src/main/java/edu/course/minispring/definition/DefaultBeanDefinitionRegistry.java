package edu.course.minispring.definition;

import edu.course.minispring.exception.DuplicateBeanException;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 保持注册顺序的定义表；同名注册直接拒绝。
 */
public final class DefaultBeanDefinitionRegistry implements BeanDefinitionRegistry {
    private final Map<String, BeanDefinition> definitions = new LinkedHashMap<>();

    public void register(BeanDefinition definition) {
        if (definitions.putIfAbsent(definition.name(), definition) != null) {
            throw new DuplicateBeanException("Duplicate bean: " + definition.name());
        }
    }

    public Optional<BeanDefinition> find(String name) {
        return Optional.ofNullable(definitions.get(name));
    }

    public Collection<BeanDefinition> getAll() {
        return List.copyOf(definitions.values());
    }
}
