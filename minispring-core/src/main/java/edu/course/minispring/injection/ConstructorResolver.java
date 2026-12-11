package edu.course.minispring.injection;

import edu.course.minispring.exception.BeanCreationException;
import edu.course.minispring.exception.InvalidBeanDefinitionException;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Modifier;
import java.lang.reflect.Parameter;
import java.util.Arrays;
import java.util.function.Function;

/**
 * 解析唯一 public 构造器并创建目标对象；依赖参数由工厂递归解析。
 */
public final class ConstructorResolver {
    public Object create(Class<?> type, Function<Parameter, Object> resolve) {
        Constructor<?>[] constructors = type.getConstructors();
        int modifiers = type.getModifiers();
        if (!Modifier.isPublic(modifiers) || Modifier.isAbstract(modifiers) || constructors.length != 1) {
            throw new InvalidBeanDefinitionException(type.getName()
                    + " requires a public concrete class with exactly one public constructor: "
                    + Arrays.toString(constructors));
        }
        Constructor<?> constructor = constructors[0];
        Object[] arguments = Arrays.stream(constructor.getParameters()).map(resolve).toArray();
        try {
            if (!constructor.canAccess(null)) {
                constructor.setAccessible(true);
            }
            return constructor.newInstance(arguments);
        } catch (InvocationTargetException ex) {
            throw new BeanCreationException("Constructor failed: " + type.getName(), ex.getCause());
        } catch (ReflectiveOperationException ex) {
            throw new BeanCreationException("Cannot construct " + type.getName(), ex);
        }
    }
}
