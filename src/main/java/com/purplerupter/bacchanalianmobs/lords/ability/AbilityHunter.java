package com.purplerupter.bacchanalianmobs.lords.ability;

import com.purplerupter.bacchanalianmobs.lords.ability.main.AbilityBase;
import com.purplerupter.bacchanalianmobs.sight.XRayExactEntityAI;
import com.purplerupter.bacchanalianmobs.sight.main.SightTasksPriority;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

public class AbilityHunter extends AbilityBase {

    public short range;
    public XRayExactEntityAI hunterAI;

    public AbilityHunter() {
        super(AbilityHunter.class);
    }

    @Override
    public boolean applyAbility(EntityLiving mob, String targetPlayer) {
        if (!super.applyAbility(mob, targetPlayer)) {
            return false;
        }

        this.range = this.abilityConfig.get("Range").getAsShort();
        this.hunterAI = new XRayExactEntityAI(this.entity, this.entity.world, this.range, this.targetPlayer);
        this.entity.getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(this.range);
//        this.entity.tasks.addTask(0, this.hunterAI); // TODO 'tasks' или 'targetTasks'?
        this.entity.targetTasks.addTask(SightTasksPriority.XRAY_EXACT_PRIORITY_FOR_ABILITY_HUNTER, this.hunterAI);

        return true;
    }

    public void onUpdate() {

    }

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

    public void onDeath(LivingDeathEvent event) {

    }

    @Override
    public void onProjectileHit(LivingHurtEvent event) {

    }
}
