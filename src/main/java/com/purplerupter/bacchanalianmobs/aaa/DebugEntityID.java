package com.purplerupter.bacchanalianmobs.aaa;

import net.minecraft.entity.Entity;

import javax.annotation.Nullable;

public class DebugEntityID {
    public static String debugEntityID(@Nullable Entity entity) {
        if (entity == null) {
            return "NULL";
        }
        return entity.getClass().getSimpleName() + " / " + entity.getName() + " / " + entity.getEntityId();
    }
}