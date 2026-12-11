package edu.course.minispring.factory;

import edu.course.minispring.annotation.Qualifier;
import edu.course.minispring.definition.BeanDefinition;
import edu.course.minispring.definition.BeanDefinitionRegistry;
import edu.course.minispring.exception.AmbiguousBeanException;
import edu.course.minispring.exception.BeanNotFoundException;
import edu.course.minispring.exception.CircularDependencyException;
import edu.course.minispring.exception.InvalidBeanDefinitionException;
import edu.course.minispring.injection.ConstructorResolver;
import edu.course.minispring.scope.Scope;
import edu.course.minispring.scope.ScopeType;
import java.lang.reflect.Parameter;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.function.BiFunction;

/**
 * 按注册定义查找、创建和装配对象；依赖递归解析不经过外部统计装饰器。
 */
public final class DefaultBeanFactory implements BeanFactory {
    private final BeanDefinitionRegistry registry;
    private final Map<ScopeType, Scope> scopes;
    private final BiFunction<Object, BeanDefinition, Object> initializeAndExpose;
    private final ConstructorResolver resolver = new ConstructorResolver();
    private final Deque<String> path = new ArrayDeque<>();

    public DefaultBeanFactory(BeanDefinitionRegistry registry, Map<ScopeType, Scope> scopes,
                              BiFunction<Object, BeanDefinition, Object> initializeAndExpose) {
        this.registry = registry;
        this.scopes = Map.copyOf(scopes);
        this.initializeAndExpose = initializeAndExpose;
    }

    private BeanDefinition named(String name) {
        return registry.find(name).orElseThrow(() -> new BeanNotFoundException("Unknown bean: " + name));
    }

    @Override
    public Object getBean(String name) {
        return obtain(named(name));
    }

    @Override
    public <T> T getBean(Class<T> type) {
        var candidates = registry.getAll().stream()
                .filter(d -> type.isAssignableFrom(d.beanClass())).toList();
        if (candidates.isEmpty()) {
            throw new BeanNotFoundException("No bean of type " + type.getName());
        }
        if (candidates.size() > 1) {
            throw new AmbiguousBeanException(type.getName() + " matches "
                    + candidates.stream().map(BeanDefinition::name).toList());
        }
        return typed(type, candidates.get(0));
    }

    /**
     * 先校验“注册实现类可赋值”，让 {@code @Qualifier} 指错同名 Bean 时在创建前失败；
     * 创建后再校验对外对象，代理不能转成实现类时给出可定位的类型错误（T06、T11）。
     */
    private <T> T typed(Class<T> type, BeanDefinition definition) {
        if (!type.isAssignableFrom(definition.beanClass())) {
            throw new InvalidBeanDefinitionException(definition.name() + " is incompatible with " + type.getName());
        }
        Object exposed = obtain(definition);
        if (!type.isInstance(exposed)) {
            throw new InvalidBeanDefinitionException(definition.name() + " exposes "
                    + exposed.getClass().getName() + ", requested " + type.getName());
        }
        return type.cast(exposed);
    }

    private Object dependency(Parameter parameter) {
        Qualifier qualifier = parameter.getAnnotation(Qualifier.class);
        return qualifier == null ? getBean(parameter.getType())
                : typed(parameter.getType(), named(qualifier.value()));
    }

    private Object obtain(BeanDefinition definition) {
        if (path.contains(definition.name())) {
            throw new CircularDependencyException(String.join(" -> ", path) + " -> " + definition.name());
        }
        path.addLast(definition.name());
        try {
            return scopes.get(definition.scopeType()).get(definition, () -> {
                Object target = resolver.create(definition.beanClass(), this::dependency);
                return initializeAndExpose.apply(target, definition);
            });
        } finally {
            path.removeLast();
        }
    }
}
