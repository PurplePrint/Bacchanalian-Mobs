package com.purplerupter.bacchanalianmobs.aiutils;

import net.minecraft.entity.EntityLiving;

public class MobState {
    public static boolean isValidState(final EntityLiving mob) {
        if (mob == null) {
            return false;
        }
        if (!mob.isEntityAlive()) {
            return false;
        }

        if (mob.isInWater() || mob.isInLava()) {
            return false;
        }

        if (!mob.onGround) {
            return false;
        }

        if (mob.isRiding()) {
            return false;
        }
        if (mob.isOnLadder()) {
            return false;
        }

        return true;
    }
}