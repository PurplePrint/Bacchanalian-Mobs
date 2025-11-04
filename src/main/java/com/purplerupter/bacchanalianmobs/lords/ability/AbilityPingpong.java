package com.purplerupter.bacchanalianmobs.lords.ability;

import com.purplerupter.bacchanalianmobs.etc.init.InitSounds;
import com.purplerupter.bacchanalianmobs.lords.ability.main.AbilityBase;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundCategory;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;
import static com.purplerupter.bacchanalianmobs.lords.LordsMain.LORD_NBT_PREFIX;

public class AbilityPingpong extends AbilityBase {

    private static final String CURRENT_NUMBER_NBT_TAG = LORD_NBT_PREFIX + "AbilityRetaliate_NumberInSequence";

    private byte currentNumber = 0;
    private byte sequenceLength;

    private static final byte SEQUENCE_MIN = 2;
    private static final byte SEQUENCE_MAX = 10;

    public AbilityPingpong() {
        super(AbilityPingpong.class);
    }

    @Override
    public boolean applyAbility(EntityLiving mob, String targetPlayer) {
        if (!super.applyAbility(mob, targetPlayer)) {
            return false;
        }

        this.sequenceLength = this.abilityConfig.get("Attack sequence length").getAsByte();
        if (this.sequenceLength > SEQUENCE_MAX || this.sequenceLength < SEQUENCE_MIN) {
            if (debug) { System.out.println("The attack sequence length is: " + this.sequenceLength +
                        " and it is out of range! (min: " + SEQUENCE_MIN + ", max: " + SEQUENCE_MAX + ")");}
            return false;
        }

        if (this.entity.getEntityData().hasKey(CURRENT_NUMBER_NBT_TAG)) {
            this.currentNumber = this.entity.getEntityData().getByte(CURRENT_NUMBER_NBT_TAG);
            if (this.currentNumber >= this.sequenceLength) {
                this.currentNumber = 1;
            }
        }

        return true;
    }

    @Override
    public void onHurtVictim(LivingHurtEvent event) {
        // Techguns bruh
//        if (event.getAmount() <= 0.2F)
        if (event.getAmount() <= 0.05F)
            return;

        Entity source = event.getSource().getTrueSource();
        if (!(source instanceof EntityLivingBase))
            return;
        if (source.getEntityId() == this.entity.getEntityId())
            return;

        // Наращиваем счётчик
        this.currentNumber++;
//        this.entity.getEntityData().setByte(CURRENT_NUMBER_NBT_TAG, this.currentNumber);

        if (debug) { System.out.println("Retaliate: Current hit in sequence: " + this.currentNumber + "/" + this.sequenceLength); } // TODO debug spam or not?

        // Если достигли конца последовательности - отразить урон
        if (this.currentNumber == this.sequenceLength) {
            this.currentNumber = 0;
//            this.entity.getEntityData().setByte(CURRENT_NUMBER_NBT_TAG, this.currentNumber);

            retaliate((EntityLivingBase) event.getSource().getTrueSource(), event.getSource(), event.getAmount());
            event.setCanceled(true);
        }

        this.entity.getEntityData().setByte(CURRENT_NUMBER_NBT_TAG, this.currentNumber);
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
    public void onHurtAttacker(LivingHurtEvent event) {

    }

    @Override
    public void onDeath(LivingDeathEvent event) {

    }

    @Override
    public void onProjectileHit(LivingHurtEvent event) {

    }

    private void retaliate(EntityLivingBase attacker, DamageSource originalSource, float amount) {
        if (attacker instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) attacker;
            if (player.isCreative() || player.isSpectator()) {
                return;
            }
        }

        if (debug) { System.out.println("Retaliate: Reflecting damage " + amount + "with source " + " back to " + attacker.getName()); } // TODO debug spam or not?

        attacker.world.playSound(
                null,
                attacker.posX, attacker.posY, attacker.posZ,
                InitSounds.SOUND_PINGPONG,
                SoundCategory.HOSTILE,
                1.0F, 1.0F
        );

        attacker.attackEntityFrom(originalSource, amount);
    }
}

