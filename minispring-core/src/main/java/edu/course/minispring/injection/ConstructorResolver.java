package edu.course.minispring.injection;

import edu.course.minispring.exception.*;
import java.lang.reflect.*;
import java.util.Arrays;
import java.util.function.Function;

public final class ConstructorResolver {
    public Object create(Class<?> type, Function<Parameter, Object> resolve) {
        Constructor<?>[] constructors = type.getConstructors();
        if (Modifier.isAbstract(type.getModifiers()) || constructors.length != 1) {
            throw new InvalidBeanDefinitionException(type.getName()
                    + " requires a concrete class with exactly one public constructor: "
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
