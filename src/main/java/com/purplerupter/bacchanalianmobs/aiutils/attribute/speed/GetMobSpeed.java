package com.purplerupter.bacchanalianmobs.aiutils.attribute.speed;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.SharedMonsterAttributes;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;

public class GetMobSpeed {
    public static double getMobSpeed(EntityLiving mob) {
        return getMobSpeed(mob, false);
    }

    public static double getMobSpeed(EntityLiving mob, boolean useBaseValue) {
        if (mob == null) {
            return fallback();
        }

        final boolean flying = mob.getEntityAttribute(SharedMonsterAttributes.FLYING_SPEED) != null;
        final boolean land = mob.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED) != null;

        if (flying && !land) {
            double value = useBaseValue
                    ? mob.getEntityAttribute(SharedMonsterAttributes.FLYING_SPEED).getBaseValue()
                    : mob.getEntityAttribute(SharedMonsterAttributes.FLYING_SPEED).getAttributeValue();
            if (debug) { System.out.println("Flying speed: " + value); }
            return value;

        } else if (land) {
            if (land && flying) {
                if (debug) { System.out.println("Wow! This mob " + mob + " able to both movement types: land and flying!"); }
            }

            double value = useBaseValue
                    ? mob.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).getBaseValue()
                    : mob.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).getAttributeValue();
            if (debug) { System.out.println("Land movement speed: " + value); }
            return value;

        } else {
            return fallback();
        }
    }

    private static double fallback() {
        if (debug) { System.out.println("Some trouble happens with getting movement speed!"); }
        return Double.MIN_VALUE;
    }
}