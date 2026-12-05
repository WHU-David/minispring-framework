package edu.course.minispring.definition;

import edu.course.minispring.exception.DuplicateBeanException;
import java.util.*;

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
