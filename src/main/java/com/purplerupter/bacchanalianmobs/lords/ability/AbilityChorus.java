package com.purplerupter.bacchanalianmobs.lords.ability;

import com.purplerupter.bacchanalianmobs.lords.ability.main.AbilityBase;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

import static com.purplerupter.bacchanalianmobs.aiutils.positionfinder.special.ChorusNearby.teleportEntityNearbyAsChorus;

public class AbilityChorus extends AbilityBase {

    public int chance = 0;
    public int maxDistance = 0;
    public boolean playSound = false;

    public AbilityChorus() {
        super(AbilityChorus.class);
    }

    public boolean applyAbility(EntityLiving mob, String targetPlayer) {
        if (!super.applyAbility(mob, targetPlayer)) {
            return false;
        }

        this.chance = this.abilityConfig.get("Chance to teleport").getAsInt();
        this.maxDistance = this.abilityConfig.get("Max teleport distance").getAsInt();
        this.playSound = this.abilityConfig.get("Play chorus sound").getAsBoolean();

        return true;
    }

    public void onUpdate() {

    }

    public void onAttackVictim(LivingAttackEvent event) {
        if ( ((EntityLiving) event.getEntity()).getRNG().nextInt(100) < this.chance ) {
            teleportEntityNearbyAsChorus(
                    ((EntityLivingBase) event.getSource().getTrueSource()),
                    event.getEntity().world, this.maxDistance, this.playSound
            );
        }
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
