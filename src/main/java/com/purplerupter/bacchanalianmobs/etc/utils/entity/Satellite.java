package com.purplerupter.bacchanalianmobs.etc.utils.entity;

import com.purplerupter.bacchanalianmobs.BacchanalianMobs;
import net.minecraft.entity.Entity;

public class Satellite {
    public static final String ENTITY_SATELLITE_NBT_TAG = BacchanalianMobs.NBT_PREFIX + "ThisIsSatellite";

    public static boolean isSatellite(Entity mob) {
        if (mob.getEntityData().hasKey(ENTITY_SATELLITE_NBT_TAG)) {
            return true;
        }
        return false;
    }
}
