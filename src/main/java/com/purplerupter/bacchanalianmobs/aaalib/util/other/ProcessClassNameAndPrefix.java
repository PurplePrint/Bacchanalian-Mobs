package com.purplerupter.bacchanalianmobs.aaalib.util.other;

public class ProcessClassNameAndPrefix {
    public static String processName(Class<?> clazz, String prefix) {
        return processNameString(clazz.getSimpleName(), prefix);
    }
    private static String processNameString(String className, String prefix) {
        return className.replace(prefix, "").toLowerCase();
    }
}
