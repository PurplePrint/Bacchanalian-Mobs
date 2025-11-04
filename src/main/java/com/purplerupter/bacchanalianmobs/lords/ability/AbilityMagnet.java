package com.purplerupter.bacchanalianmobs.lords.ability;

import com.purplerupter.bacchanalianmobs.lords.ability.main.AbilityBase;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EntityDamageSource;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

import javax.vecmath.Vector3d;

import static com.purplerupter.bacchanalianmobs.lords.ability.main.data.AbilityDynamicData.getAbilityMode;
import static com.purplerupter.bacchanalianmobs.lords.ability.main.data.AbilityDynamicData.saveAbilityMode;
import static com.purplerupter.bacchanalianmobs.lords.ability.utils.AbilityExecutionUtils.mobSeeTheirTarget;

public class AbilityMagnet extends AbilityBase {

    public float magnetNormalStrength;
    public float magnetEnhancedStrength;
//    public final int normalTicksAmount;
//    public final int enhancedTicksAmount;
//    public final int cooldownTicksAmount;
//    public final float enhancedTicksMultiplier;

    public Vec3d movementVector = null;
    public BlockPos oldPlayerPos = null;

//    private int timerMagnetNormal = 0;
//    private int timerMagnetEnhanced = 0;
//    private int timerMagnetCooldown = 0;
    private int timerMagnet = 0;
    private byte timerMagnetPhase = 0;

    public AbilityMagnet() {
        super(AbilityMagnet.class);
    }

    public boolean applyAbility(EntityLiving mob, String targetPlayer) {
        if (!super.applyAbility(mob, targetPlayer)) {
            return false;
        }

        this.magnetNormalStrength = this.abilityConfig.get("Normal strength").getAsFloat();
        this.magnetEnhancedStrength = this.abilityConfig.get("Enhanced strength").getAsFloat();
//        this.normalTicksAmount = this.abilityConfig.get("Normal ticks").getAsInt();
//        this.enhancedTicksAmount = this.abilityConfig.get("Enhanced ticks").getAsInt();
//        this.cooldownTicksAmount = this.abilityConfig.get("Cooldown ticks").getAsInt();
//        this.enhancedTicksMultiplier = this.abilityConfig.get("Enhanced ticks multiplier").getAsFloat();

        return true;
    }

    public void onUpdate() {

        if (this.entity == null) {
            return;
        }

        if (mobSeeTheirTarget(this.entity)) {

            byte magnetMode = getAbilityMode(this.entity, this.abilityName);

            if (entity.ticksExisted % 40 == 0) {
                float chance;
                if (magnetMode == 1) { // значение "1" = нормальный режим
                    chance = 0.25F;
                } else if (magnetMode == 2) { // значение "2" = усиленный режим
                    chance = 0.75F;
                } else { // значение "0" = простой
                    chance = 0.5F;
                }

                if (entity.getRNG().nextFloat() < chance) {
                    magnetMode = nextMagnetMode(magnetMode);
                    saveAbilityMode(this.entity, this.abilityName, magnetMode);
                }
            }

            if (magnetMode != 0) {
                float x = (float) this.entity.posX;
                float y = (float) this.entity.posY;
                float z = (float) this.entity.posZ;
                float strength = this.magnetNormalStrength;
                if (magnetMode == 2) {
                    strength = this.magnetEnhancedStrength;
                }
                Vector3d vec = new Vector3d(x, y, z);
                vec.sub(new Vector3d(
                        this.entity.getAttackTarget().posX,
                        this.entity.getAttackTarget().posY,
                        this.entity.getAttackTarget().posZ
                ));
                vec.normalize();
                vec.scale(strength);
                this.entity.getAttackTarget().motionX += vec.x;
                this.entity.getAttackTarget().motionY += vec.y;
                this.entity.getAttackTarget().motionZ += vec.z;

                if (this.entity.getAttackTarget() instanceof EntityPlayer) {
                    ((EntityPlayer) this.entity.getAttackTarget()).velocityChanged = true;
                }
            }

        }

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

    public void onAttack(EntityPlayer attacker, EntityDamageSource source) {

    }

    private static byte nextMagnetMode(byte mode) {
        if (mode < 2) {
            mode++;
        } else {
            mode = 0;
        }
        return mode;
    }

}
