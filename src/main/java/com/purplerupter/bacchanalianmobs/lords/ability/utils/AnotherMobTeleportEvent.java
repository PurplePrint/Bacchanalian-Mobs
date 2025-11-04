package com.purplerupter.bacchanalianmobs.lords.ability.utils;

import net.minecraft.entity.EntityLivingBase;
import net.minecraftforge.event.entity.living.EnderTeleportEvent;

public class AnotherMobTeleportEvent extends EnderTeleportEvent {

    public AnotherMobTeleportEvent(EntityLivingBase entity, double targetX, double targetY, double targetZ, float attackDamage) {
        super(entity, targetX, targetY, targetZ, attackDamage);
    }

}
