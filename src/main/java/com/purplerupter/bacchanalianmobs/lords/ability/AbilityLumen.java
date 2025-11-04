package com.purplerupter.bacchanalianmobs.lords.ability;

import com.purplerupter.bacchanalianmobs.lords.ability.main.AbilityBase;
import com.purplerupter.bacchanalianmobs.lords.ability.utils.EnumLightState;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

public class AbilityLumen extends AbilityBase {

    /**
     * 1 = light
     * 2 = normal
     * 3 = dark
     */
    private EnumLightState lightState = EnumLightState.DEFAULT;
    private EnumLightState previousLightState = EnumLightState.DEFAULT;

    private byte thresholdBright;
    private byte thresholdDark;

    private float damageTakenMultBright;
    private float damageTakenMultDark;
    private float speedMultBright;
    private float speedMultDark;
    private float damageDealMultBright;
    private float damageDealMultDark;

    private float baseSpeed = Float.MIN_VALUE;
    private float baseFlightSpeed = Float.MIN_VALUE;

    public AbilityLumen() {
        super(AbilityLumen.class);
    }

    public boolean applyAbility(EntityLiving mob, String targetPlayer) {
        if (!super.applyAbility(mob, targetPlayer)) {
            return false;
        }

        this.thresholdBright = this.abilityConfig.get("Brightness threshold").getAsByte();
        this.thresholdDark = this.abilityConfig.get("Darkness threshold").getAsByte();

        this.damageTakenMultBright = this.abilityConfig.get("Damage taken multiplier (bright)").getAsFloat();
        this.damageTakenMultDark = this.abilityConfig.get("Damage taken multiplier (dark)").getAsFloat();
        this.speedMultBright = this.abilityConfig.get("Speed multiplier (bright)").getAsFloat();
        this.speedMultDark = this.abilityConfig.get("Speed multiplier (dark)").getAsFloat();
        this.damageDealMultBright = this.abilityConfig.get("Damage deal multiplier (bright)").getAsFloat();
        this.damageDealMultDark = this.abilityConfig.get("Damage deal multiplier (dark)").getAsFloat();

        return true;
    }

    @Override
    public void onUpdate() {
        if (entity == null || entity.isDead) return;
        if (entity.ticksExisted % 20 != 0) return;

        // Получаем уровень освещённости по блоку
        BlockPos pos = new BlockPos(entity.posX, entity.posY, entity.posZ);
        byte lightLevel = (byte) entity.world.getLightFromNeighbors(pos);

        // Определяем текущее состояние освещения
        this.lightState = EnumLightState.getStateFromLightLevel(lightLevel, thresholdBright, thresholdDark);

        // Если состояние изменилось - пересчитываем статы
        if (lightState != previousLightState) {
            applyModifiers();
            previousLightState = lightState;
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
        if (lightState == EnumLightState.BRIGHT) {
            event.setAmount(event.getAmount() * damageTakenMultBright);
        } else if (lightState == EnumLightState.DARK) {
            event.setAmount(event.getAmount() * damageTakenMultDark);
        }
    }

    @Override
    public void onHurtAttacker(LivingHurtEvent event) {
        if (lightState == EnumLightState.BRIGHT) {
            event.setAmount(event.getAmount() * damageDealMultBright);
        } else if (lightState == EnumLightState.DARK) {
            event.setAmount(event.getAmount() * damageDealMultDark);
        }
    }


    @Override
    public void onDeath(LivingDeathEvent event) {
        if (event.getEntity() == entity) {
            removeModifiers();
        }
    }

    @Override
    public void onProjectileHit(LivingHurtEvent event) {

    }

    private void removeModifiers() {
        if (baseSpeed != Float.MIN_VALUE) {
            entity.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(baseSpeed);
        }
        if (baseFlightSpeed != Float.MIN_VALUE && entity instanceof IAttributeInstance) {
            IAttributeInstance flight = entity.getEntityAttribute(SharedMonsterAttributes.FLYING_SPEED);
            if (flight != null) {
                flight.setBaseValue(baseFlightSpeed);
            }
        }
    }


    private void applyModifiers() {
        // Снимаем старые модификаторы
        removeModifiers();

        // Определяем множители в зависимости от состояния
        float speedMult = 1.0f;
        float damageTakenMult = 1.0f;
        float damageDealMult = 1.0f;

        switch (lightState) {
            case BRIGHT:
                speedMult = speedMultBright;
                damageTakenMult = damageTakenMultBright;
                damageDealMult = damageDealMultBright;
                break;
            case DARK:
                speedMult = speedMultDark;
                damageTakenMult = damageTakenMultDark;
                damageDealMult = damageDealMultDark;
                break;
            case NORMAL:
            default:
                break;
        }

        // Применяем множители скорости
        if (baseSpeed == Float.MIN_VALUE) {
            baseSpeed = (float) entity.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).getBaseValue();
        }
        entity.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED)
                .setBaseValue(baseSpeed * speedMult);

        // Применим flightSpeed если доступен
        if (entity instanceof IAttributeInstance) {
            IAttributeInstance flight = entity.getEntityAttribute(SharedMonsterAttributes.FLYING_SPEED);
            if (flight != null) {
                if (baseFlightSpeed == Float.MIN_VALUE) {
                    baseFlightSpeed = (float) flight.getBaseValue();
                }
                flight.setBaseValue(baseFlightSpeed * speedMult);
            }
        }

        // Урон можно применять в событиях onHurt и onAttack
    }

}
