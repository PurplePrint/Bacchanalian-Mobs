package com.purplerupter.bacchanalianmobs.lords.ability.utils;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;

public class AbilityExecutionUtils {

    public static boolean mobSeeTheirTarget(final EntityLiving entity) {
        if (entity == null || !entity.isEntityAlive()) {
            return false;
        }
        return hasTarget(entity) && entity.canEntityBeSeen(entity.getAttackTarget());
    }

    public static boolean hasTarget(final EntityLiving entity) {
        if (entity == null || !entity.isEntityAlive()) {
            return false;
        }

        return entity.getAttackTarget() != null && entity.getAttackTarget() instanceof EntityPlayer;
    }

    public static boolean hasTheSameTarget(EntityLiving entity, EntityPlayer target) {
        if ((entity.getAttackTarget() == null) || !(entity.getAttackTarget() instanceof EntityPlayer)) {
            return false;
        }

        return target.getName().equals(
                ((EntityPlayer) entity.getAttackTarget()).getName()
        );
    }
}