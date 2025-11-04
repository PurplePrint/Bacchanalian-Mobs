package com.purplerupter.bacchanalianmobs.lords.ability;

import com.purplerupter.bacchanalianmobs.aaalib.util.enumutils.SerializableEnum;
import com.purplerupter.bacchanalianmobs.lords.ability.main.AbilityBase;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

public class AbilityVampire extends AbilityBase {

    public float amountToRestore;
    public VampireHealthRestoreMode healthRestoreMode;

    public AbilityVampire() {
        super(AbilityVampire.class);
    }

    @Override
    public boolean applyAbility(EntityLiving mob, String targetPlayer) {
        if (!super.applyAbility(mob, targetPlayer)) {
            return false;
        }

        this.amountToRestore = this.abilityConfig.get("Health restore amount").getAsFloat();
        this.healthRestoreMode = VampireHealthRestoreMode.getFromString(
                this.abilityConfig.get("Health restore mode").getAsString()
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
        if (event.getEntity() instanceof EntityPlayer) {

            float restoreAmount;
            boolean relative = this.healthRestoreMode.isRelative();
            boolean percent = this.healthRestoreMode.isPercent();

            if (relative) {

                if (percent) {
                    restoreAmount = this.amountToRestore / 100F * event.getAmount();
                } else {
                    restoreAmount = this.amountToRestore * (event.getAmount() / this.amountToRestore);
                }

            } else {

                if (percent) {
                    restoreAmount = this.entity.getMaxHealth() / 100F * this.amountToRestore;
                } else {
                    restoreAmount = this.amountToRestore;
                }

            }

            if (this.entity.getHealth() < this.entity.getMaxHealth()) {
                this.entity.heal( Math.min(
                        restoreAmount,
                        this.entity.getMaxHealth() - this.entity.getHealth()
                ) );
            }

        }
    }

    @Override
    public void onDeath(LivingDeathEvent event) {

    }

    @Override
    public void onProjectileHit(LivingHurtEvent event) {

    }

    public enum VampireHealthRestoreMode implements SerializableEnum {
        STATIC_PERCENT,
        STATIC_AMOUNT,
        RELATIVE_PERCENT,
        RELATIVE_AMOUNT
        ;

        public static VampireHealthRestoreMode getFromString(String input) {
            for (VampireHealthRestoreMode mode : VampireHealthRestoreMode.values()) {
                if (mode.name().equals(input)) {
                    return mode;
                }
            }
            throw new IllegalArgumentException("Unexpected value: " + input);
        }

        public boolean isRelative() {
            return (this == RELATIVE_AMOUNT || this == RELATIVE_PERCENT);
        }

        public boolean isPercent() {
            return (this == RELATIVE_PERCENT || this == STATIC_PERCENT);
        }
    }
}
