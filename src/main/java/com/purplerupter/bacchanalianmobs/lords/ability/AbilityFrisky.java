package com.purplerupter.bacchanalianmobs.lords.ability;

import com.google.gson.JsonObject;
import com.purplerupter.bacchanalianmobs.features.general.longleap.LongLeapAI;
import com.purplerupter.bacchanalianmobs.lords.ability.main.AbilityBase;
import net.minecraft.entity.EntityLiving;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

public class AbilityFrisky extends AbilityBase {

//    private LongLeapAI longLeapAI;
    private JsonObject leapConfig;

    public AbilityFrisky() {
        super(AbilityFrisky.class);
    }

    @Override
    public boolean applyAbility(EntityLiving mob, String targetPlayer) {
        if (!super.applyAbility(mob, targetPlayer)) {
            return false;
        }

        this.leapConfig = this.abilityConfig.get("LongLeap").getAsJsonObject();

//        this.longLeapAI = new LongLeapAI(
//                this.entity,
//                this.leapConfig.get("MinDistanceToLeap").getAsShort(),
//                this.leapConfig.get("FlightTime").getAsDouble(),
//                this.leapConfig.get("FocusTimer").getAsShort(),
//                this.leapConfig.get("SightAngleToFocus").getAsShort(),
//                this.leapConfig.get("TorsoAngleToFocus").getAsShort()
//        );
//
//        boolean applyLeap = true;
//        for (EntityAITasks.EntityAITaskEntry entry : mob.tasks.taskEntries) {
//            if (entry.action instanceof LongLeapAI) {
//                applyLeap = false;
//                break;
//            }
//        }
//        if (applyLeap) {
//            this.entity.tasks.addTask(
//                    LongLeapAI.TASK_PRIORITY,
//                    this.longLeapAI
//            );
//        }

        LongLeapAI.setLongLeapAIToMob_FRISKY(this.entity, LongLeapAI.EnumLongLeapMode.ABILITY_FRISKY,
                this.leapConfig.get("MinDistanceToLeap").getAsShort(),
                this.leapConfig.get("FlightTime").getAsDouble(),
                this.leapConfig.get("FocusTimer").getAsShort(),
                this.leapConfig.get("SightAngleToFocus").getAsShort(),
                this.leapConfig.get("TorsoAngleToFocus").getAsShort()
        );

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
