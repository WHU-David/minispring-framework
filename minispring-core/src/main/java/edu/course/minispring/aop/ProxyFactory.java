package edu.course.minispring.aop;

import edu.course.minispring.annotation.Monitored;
import edu.course.minispring.aop.interceptor.LoggingInterceptor;
import edu.course.minispring.aop.interceptor.MethodInterceptor;
import edu.course.minispring.aop.interceptor.TimingInterceptor;
import edu.course.minispring.aop.trace.TraceSink;
import edu.course.minispring.definition.BeanDefinition;
import edu.course.minispring.exception.ProxyCreationException;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * 为标了 {@code @Monitored} 的 public 方法生成 JDK 接口代理；
 * 每次调用创建新的调用上下文，按“日志外、计时内”的顺序执行。
 */
public final class ProxyFactory {
    private final List<MethodInterceptor> interceptors;

    public ProxyFactory(TraceSink trace) {
        Objects.requireNonNull(trace, "trace");
        interceptors = List.of(new LoggingInterceptor(trace), new TimingInterceptor(trace));
    }

    public Object expose(Object target, BeanDefinition definition) {
        Class<?> targetType = target.getClass();
        boolean monitored = Arrays.stream(targetType.getMethods()).anyMatch(ProxyFactory::isMonitored);
        if (!monitored) {
            return target;
        }

        Set<Class<?>> interfaces = new LinkedHashSet<>();
        for (Class<?> type = targetType; type != null; type = type.getSuperclass()) {
            interfaces.addAll(Arrays.asList(type.getInterfaces()));
        }
        String bean = "Bean '" + definition.name() + "' (" + targetType.getName() + ")";
        if (interfaces.isEmpty()) {
            throw new ProxyCreationException(bean + " requires an interface for @Monitored methods");
        }
        try {
            return Proxy.newProxyInstance(targetType.getClassLoader(), interfaces.toArray(Class<?>[]::new),
                    (proxy, method, arguments) -> invoke(proxy, target, method, arguments));
        } catch (IllegalArgumentException | SecurityException failure) {
            throw new ProxyCreationException("Cannot create JDK proxy for " + bean, failure);
        }
    }

    private Object invoke(Object proxy, Object target, Method method, Object[] arguments) throws Throwable {
        if (method.getDeclaringClass() == Object.class) {
            return switch (method.getName()) {
                case "equals" -> proxy == arguments[0];
                case "hashCode" -> System.identityHashCode(proxy);
                case "toString" -> target.toString();
                default -> throw new IllegalStateException("Unexpected Object method: " + method);
            };
        }

        Method implementation = target.getClass().getMethod(method.getName(), method.getParameterTypes());
        List<MethodInterceptor> chain = isMonitored(implementation) ? interceptors : List.of();
        return new ReflectiveMethodInvocation(target, implementation, arguments, chain).proceed();
    }

    private static boolean isMonitored(Method method) {
        return !Modifier.isStatic(method.getModifiers()) && method.isAnnotationPresent(Monitored.class);
    }
}
