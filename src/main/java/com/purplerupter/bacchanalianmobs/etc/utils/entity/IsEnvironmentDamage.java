package com.purplerupter.bacchanalianmobs.etc.utils.entity;

import net.minecraft.util.DamageSource;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

public class IsEnvironmentDamage {
    public static boolean isEnvironmentDamage(LivingHurtEvent hurtEvent) {
        if (hurtEvent.getSource().getTrueSource() != null) {
            return false;
        }

        if (hurtEvent.getSource() == DamageSource.IN_FIRE || hurtEvent.getSource() == DamageSource.ON_FIRE
                || hurtEvent.getSource() == DamageSource.LAVA || hurtEvent.getSource() == DamageSource.HOT_FLOOR
                || hurtEvent.getSource() == DamageSource.CACTUS || hurtEvent.getSource() == DamageSource.DROWN
                || hurtEvent.getSource() == DamageSource.IN_WALL) {
            return true;
        }

        return false;
    }
}
