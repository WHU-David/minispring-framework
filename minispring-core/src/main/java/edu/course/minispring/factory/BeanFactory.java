package edu.course.minispring.factory;

/**
 * Unified bean lookup contract. Implementations must not expose internal
 * recursive dependency resolution as external getBean requests.
 */
public interface BeanFactory {

    Object getBean(String name);

    <T> T getBean(Class<T> type);
}
