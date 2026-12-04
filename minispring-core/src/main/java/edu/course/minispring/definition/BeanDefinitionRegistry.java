package edu.course.minispring.definition;

import java.util.Collection;
import java.util.Optional;

/**
 * Stores bean definitions. Registration is not bean creation.
 */
public interface BeanDefinitionRegistry {

    void register(BeanDefinition definition);

    Optional<BeanDefinition> find(String name);

    Collection<BeanDefinition> getAll();

    default boolean contains(String name) {
        return find(name).isPresent();
    }
}
