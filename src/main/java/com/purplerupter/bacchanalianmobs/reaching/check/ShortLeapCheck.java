package com.purplerupter.bacchanalianmobs.reaching.check;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;

import javax.annotation.Nullable;

public class ShortLeapCheck {
    public static boolean shortLeapCheck(final EntityLiving mob, final @Nullable EntityLivingBase target) {
        if (mob == null || !mob.isEntityAlive()) {
            return false;
        }
        if (target == null || !target.isEntityAlive()) {
            return false;
        }

//        if (Math.abs(mob.posY) - Math.abs(target.posY)) {
//
//        }

        return mob.getNavigator().noPath() && mob.getDistanceSq(target) <= 7 * 7 && mob.canEntityBeSeen(target);
    }
}