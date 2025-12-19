package com.purplerupter.bacchanalianmobs.innovationai.pathfinding.navdata.oldimpl.pack;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

// TODO перенести в пакет общих утилит мода
public final class FlagLayout<T> {

    private final MethodHandle[] getters;
    private final int[] bitMasks;

    private FlagLayout(Class<T> iface) {
        List<MethodHandle> g = new ArrayList<>();

        try {
            MethodHandles.Lookup lookup = MethodHandles.lookup();

            for (Method m : iface.getMethods()) {
                if (m.isAnnotationPresent(BitFlagPackage.class)
                        && m.getReturnType() == boolean.class
                        && m.getParameterCount() == 0) {

                    g.add(lookup.unreflect(m));
                }
            }

        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        }

        if (g.size() > 32)
            throw new IllegalStateException("More than 32 flags");

        getters = g.toArray(new MethodHandle[0]);
        bitMasks = new int[getters.length];

        for (int i = 0; i < getters.length; i++) {
            bitMasks[i] = 1 << i;
        }
    }

    public int pack(T obj) {
        int flags = 0;
        try {
            for (int i = 0; i < getters.length; i++) {
                if ((boolean) getters[i].invoke(obj)) {
                    flags |= bitMasks[i];
                }
            }
            return flags;

        } catch (Throwable t) {
            throw new RuntimeException(t);
        }
    }

    // кэш
    private static final Map<Class<?>, FlagLayout<?>> CACHE = new ConcurrentHashMap<>();

    @SuppressWarnings("unchecked")
    public static <T> FlagLayout<T> of(Class<T> iface) {
        return (FlagLayout<T>) CACHE.computeIfAbsent(iface, FlagLayout::new);
    }
}