package com.purplerupter.bacchanalianmobs.aaalib.incapsulation;

import net.minecraft.entity.Entity;

import java.util.ArrayDeque;
import java.util.Deque;

public class EntityContainerPool {
    public static final int LIMIT = 64_000;
    private static final ThreadLocal<Deque<EntityContainer>> POOL = ThreadLocal.withInitial(ArrayDeque::new);

    public static EntityContainer retain(final Entity entity) {
        Deque<EntityContainer> deque = POOL.get();
        EntityContainer container = deque.pollFirst();

        if (container == null) {
            return new EntityContainer();
        }

        container.setEntity(entity);

        return container;
    }

    public static void release(final EntityContainer container) {
        if (POOL.get().size() < LIMIT) {
            POOL.get().offerFirst(container);
        }
    }
}
