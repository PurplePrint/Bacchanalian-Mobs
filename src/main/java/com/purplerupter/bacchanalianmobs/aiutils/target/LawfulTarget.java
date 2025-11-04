package com.purplerupter.bacchanalianmobs.aiutils.target;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;

public class LawfulTarget {
    public static boolean lawfulTarget(EntityPlayer player, short dimension) {
        if (!lawfulTarget(player)) {
            return false;
        }

        if (player.dimension != dimension) {
            return false;
        }

        return true;
    }

    public static boolean lawfulTarget(EntityLivingBase unknownTarget) {
        return lawfulTarget(unknownTarget, false);
    }

    public static boolean lawfulTarget(EntityLivingBase unknownTarget, boolean playersOnly) {
        if (unknownTarget == null) {
            return false;
        }

        if (playersOnly) {
            if (unknownTarget instanceof EntityPlayer) {
                return lawfulTarget((EntityPlayer) unknownTarget);
            } else {
                return false;
            }
        }

        if (unknownTarget instanceof EntityPlayer) {
            return lawfulTarget((EntityPlayer) unknownTarget); // TODO двойная проверка != null
        }

        if (!unknownTarget.isEntityAlive()) {
            return false;
        }

        return true;
    }

    public static boolean lawfulTarget(EntityPlayer player) {
        if (player == null) {
            return false;
        }

        if (!player.isEntityAlive()) {
            return false;
        }
        if (player.isCreative() || player.isSpectator()) {
            return false;
        }

        return true;
    }
}
