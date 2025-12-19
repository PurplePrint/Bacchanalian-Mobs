package com.purplerupter.bacchanalianmobs.aaalib.util;

import net.minecraft.entity.Entity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.World;

import java.util.function.Consumer;

public class AsyncMCUtils {
    public static Runnable serverSynchronizedRunnable(final Runnable origin, final Entity entity) {
//        return serverSynchronizedRunnable(origin, entity.getEntityWorld());
        return serverSynchronizedRunnable(origin, entity.getServer());
    }

//    public static Runnable serverSynchronizedRunnable(final Runnable origin, final World world) {
//        return serverSynchronizedRunnable(origin, world.getMinecraftServer());
//    }

    public static Runnable serverSynchronizedRunnable(final Runnable origin, final MinecraftServer server) {
        return () -> server.addScheduledTask(origin);
    }


    public static <T> Consumer<T> serverSynchronizedConsumer(final Consumer<T> origin, final Entity entity) {
        return serverSynchronizedConsumer(origin, entity.getServer());
    }

    public static <T> Consumer<T> serverSynchronizedConsumer(final Consumer<T> origin, final MinecraftServer server) {
        return (T value) -> server.addScheduledTask(() -> origin.accept(value));
    }
}