package com.purplerupter.bacchanalianmobs.aaalib.util.reflection;

import java.lang.reflect.Method;

public class ReflectionUtils {
    public static boolean invokeBooleanMethod(Object obj, String methodName) {
        try {
            Method method = obj.getClass().getDeclaredMethod(methodName);
            method.setAccessible(true); // позволяет вызвать private/protected
            Object result = method.invoke(obj);
            if (result instanceof Boolean) {
                return (Boolean) result;
            } else {
                throw new IllegalStateException("Method " + methodName + " did not return boolean");
            }

        } catch (Exception e) {
            throw new RuntimeException("Failed to invoke method '" + methodName + "' on " + obj.getClass(), e);
        }
    }
}
