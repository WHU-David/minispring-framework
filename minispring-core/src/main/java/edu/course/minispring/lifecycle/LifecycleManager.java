package edu.course.minispring.lifecycle;

import edu.course.minispring.definition.BeanDefinition;

import java.util.function.Supplier;

/**
 * 执行初始化回调、暴露调用方可见对象，并按初始化逆序销毁成功的 singleton 目标。
 */
public interface LifecycleManager {

    /**
     * 先对原始目标执行 {@code @Init}，再通过 expose 暴露（例如生成代理）；
     * 只有暴露成功后才把原始 singleton 目标登记到销毁队列。
     */
    <T> T initializeAndExpose(Object target, BeanDefinition definition, Supplier<T> expose);

    void close();
}
