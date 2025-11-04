package com.purplerupter.bacchanalianmobs.lords.ability;

import com.purplerupter.bacchanalianmobs.lords.ability.main.AbilityBase;
import com.purplerupter.bacchanalianmobs.sight.XRayEntityAI;
import com.purplerupter.bacchanalianmobs.sight.main.SightTasksPriority;
import net.minecraft.entity.EntityLiving;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

public class AbilityOmniscience extends AbilityBase {

    public XRayEntityAI omniscienceAI;

    public AbilityOmniscience() {
        super(AbilityOmniscience.class);
    }

    @Override
    public boolean applyAbility(EntityLiving mob, String targetPlayer) {
        if (!super.applyAbility(mob, targetPlayer)) {
            return false;
        }

        this.omniscienceAI = new XRayEntityAI(this.entity, this.entity.world, this.targetPlayer);
//        this.entity.tasks.addTask(1, this.omniscienceAI); // TODO 'tasks' или 'targetTasks'?
        this.entity.targetTasks.addTask(SightTasksPriority.XRAY_CACHED_PRIORITY_FOR_ABILITY_OMNISCIENCE, this.omniscienceAI);

        return true;
    }

    public void onUpdate() {

    }

    @Override
    public void onAttackVictim(LivingAttackEvent event) {

    }

    @Override
    public void onAttackAttacker(LivingAttackEvent event) {

    }

    @Override
    public void onHurtVictim(LivingHurtEvent event) {

    }

    @Override
    public void onHurtAttacker(LivingHurtEvent event) {

    }

    @Override
    public void onDeath(LivingDeathEvent event) {

    }

    @Override
    public void onProjectileHit(LivingHurtEvent event) {

    }
}
