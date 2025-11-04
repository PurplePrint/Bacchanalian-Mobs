package com.purplerupter.bacchanalianmobs.lords.ability;

import com.purplerupter.bacchanalianmobs.lords.ability.ai.BlazeShootAI;
import com.purplerupter.bacchanalianmobs.lords.ability.main.AbilityBase;
import net.minecraft.entity.EntityLiving;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

public class AbilityBlazeShoot extends AbilityBase {

    public short interval;
    public float damageAmount;

    public BlazeShootAI blazeShootAI;

    public AbilityBlazeShoot() {
        super(AbilityBlazeShoot.class);
    }

    public boolean applyAbility(EntityLiving mob, String targetPlayer) {
        if (!super.applyAbility(mob, targetPlayer)) {
            return false;
        }

        this.interval = this.abilityConfig.get("Interval between shoots").getAsShort();
        this.damageAmount = this.abilityConfig.get("Damage per hit").getAsFloat();

        this.blazeShootAI = new BlazeShootAI(this.entity, this.interval, this.damageAmount);
        this.entity.tasks.addTask(0, this.blazeShootAI);

        return true;
    }

    @Override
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
