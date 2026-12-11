package edu.course.minispring.factory;

/**
 * 统一的 Bean 查找契约；内部递归依赖解析不得重复计入外部 getBean 请求。
 */
public interface BeanFactory {

    Object getBean(String name);

    <T> T getBean(Class<T> type);
}
