package com.purplerupter.bacchanalianmobs.lords.ability.main;

import net.minecraft.entity.EntityLiving;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

public interface IAbility {

    boolean applyAbility(EntityLiving mob, String targetPlayer);

    void onUpdate();

    void onAttackVictim(LivingAttackEvent event);

    void onAttackAttacker(LivingAttackEvent event);

    void onHurtVictim(LivingHurtEvent event);

    void onHurtAttacker(LivingHurtEvent event);

    void onDeath(LivingDeathEvent event);

    void onProjectileHit(LivingHurtEvent event);
}
