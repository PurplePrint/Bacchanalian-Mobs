package com.purplerupter.bacchanalianmobs.lords.ability;

import com.purplerupter.bacchanalianmobs.lords.LordsMain;
import com.purplerupter.bacchanalianmobs.lords.ability.main.AbilityBase;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EntityDamageSource;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

import static com.purplerupter.bacchanalianmobs.etc.utils.entity.IsEntityProjectile.isEntityProjectile;

public class AbilityShield extends AbilityBase {

    private static final String SHIELD_PREFIX = "Shield_";
    public static final String SHIELD_TIME_NBT_TAG = LordsMain.LORD_NBT_PREFIX + SHIELD_PREFIX + "Time";
    public static final String PAUSE_TIME_NBT_TAG = LordsMain.LORD_NBT_PREFIX + SHIELD_PREFIX + "PauseTime";

    private static final int TICK_INTERVAL_TO_SAVE = 10;

//    private boolean pauseZeroAlreadySaved = false;
//    private boolean shieldZeroAlreadySaved = false;

    public boolean shieldActive = false;

    public int timeToShield;
    public int timeToPause;

    private int shieldTimer = 0;
    private int pauseTimer = 0;

    public AbilityShield() {
        super(AbilityShield.class);
    }

    public boolean applyAbility(EntityLiving mob, String targetPlayer) {
        if (!super.applyAbility(mob, targetPlayer)) {
            return false;
        }

        this.timeToShield = this.abilityConfig.get("Shield time").getAsInt() * 20;
        this.timeToPause = this.abilityConfig.get("Pause time").getAsInt() * 20;

        if (this.entity.getEntityData().hasKey(PAUSE_TIME_NBT_TAG)) {
            this.pauseTimer = this.entity.getEntityData().getInteger(PAUSE_TIME_NBT_TAG);
        }
        if (this.entity.getEntityData().hasKey(SHIELD_TIME_NBT_TAG)) {
            this.shieldTimer = this.entity.getEntityData().getInteger(SHIELD_TIME_NBT_TAG);
        }

        this.shieldActive = (this.shieldTimer > 0);

        return true;
    }

    @Override
    public void onUpdate() {
        if (this.shieldActive) {
            this.shieldTimer++;
            if (this.shieldTimer > this.timeToShield) {
                this.shieldActive = false;
                this.shieldTimer = 0;
            }
        } else {
            this.pauseTimer++;
            if (this.pauseTimer > this.timeToPause) {
                this.shieldActive = true;
                this.pauseTimer = 0;
            }
        }

        this.entity.getEntityData().setInteger(PAUSE_TIME_NBT_TAG, this.pauseTimer / TICK_INTERVAL_TO_SAVE);
        this.entity.getEntityData().setInteger(SHIELD_TIME_NBT_TAG, this.shieldTimer / TICK_INTERVAL_TO_SAVE);

    }

    @Override
    public void onAttackVictim(LivingAttackEvent event) {

    }

    @Override
    public void onAttackAttacker(LivingAttackEvent event) {

    }

    @Override
    public void onHurtVictim(LivingHurtEvent event) {
        if (this.shieldActive) {

            if (isValidDamageSource(event)) {

                if (event.getSource().getTrueSource() != null && !(event.getSource().getTrueSource() instanceof EntityPlayer)) {
                    if (event.getSource().getTrueSource().dimension == this.entity.dimension &&
                            event.getSource().getTrueSource().getEntityId() == this.entity.getEntityId()) {
                        // Self damage
                        return;
                    }
                }

                event.setCanceled(true);
            }

        }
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

    private boolean isValidDamageSource(LivingHurtEvent event) {
        if (event.getSource() instanceof EntityDamageSource) {
            return true;
        }

        if (event.getSource().getTrueSource() != null) {
            if (isEntityProjectile(event.getSource().getTrueSource())) {
                return true;
            }
            if (event.getSource().getTrueSource() instanceof EntityLivingBase) {
                return true;
            }
        }
        if (event.getSource().getImmediateSource() != null) {
            if (isEntityProjectile(event.getSource().getImmediateSource())) {
                return true;
            }
            if (event.getSource().getImmediateSource() instanceof EntityLivingBase) {
                return true;
            }
        }

        return false;
    }
}
