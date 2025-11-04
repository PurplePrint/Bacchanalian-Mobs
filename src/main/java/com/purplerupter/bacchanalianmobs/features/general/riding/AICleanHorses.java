package com.purplerupter.bacchanalianmobs.features.general.riding;

import com.purplerupter.bacchanalianmobs.BacchanalianMobs;
import com.purplerupter.bacchanalianmobs.aitemplate.EntityAITemplate;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.passive.AbstractHorse;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;

import javax.annotation.Nullable;

public class AICleanHorses extends EntityAITemplate {

    @Nullable
    private EntityLiving rider = null;
    private boolean riderLinked = false;

    private boolean shouldKill = false;
    private boolean riderWasKilled = false;
    private int riderDeathTimeStamp = 0;

    private float hpAmount = 1.0F;
    public static final byte HP_PERCENT_TO_DAMAGE = 10;

    private static final int MAXIMUM_TICKS_WITHOUT_RIDER = 2400;
    private static final int MAXIMUM_TICKS_AFTER_RIDER_DEATH = 200;

    private static final String SHOULD_KILL_NBT_TAG = BacchanalianMobs.NBT_PREFIX + "ShouldKill";
//    private static final String HP_AMOUNT_NBT_TAG = BacchanalianMobs.NBT_PREFIX + "HPAmount";

    public AICleanHorses(final AbstractHorse horse) {
        super(horse);
        restoreData();
    }

    @Override
    public int getTaskPriority() {
        return 0;
    }

    @Override
    public int getMutexBit() {
        return 0;
    }

    public void linkRider(final EntityLiving rider) {
        this.rider = rider;
        this.riderLinked = true;
    }

    private void restoreData() {
        final NBTTagCompound entityData = this.entity.getEntityData();
        if (entityData.hasKey(SHOULD_KILL_NBT_TAG)) {
            this.shouldKill = true;
        }
//        if (entityData.hasKey(HP_AMOUNT_NBT_TAG)) {
//            this.hpAmount = entityData.getFloat(HP_AMOUNT_NBT_TAG);
//        }
    }

    @Override
    public int shouldContinueUpdateInterval() {
        return 40;
    }

    @Override
    public boolean updateShouldContinue() {
        return true;
    }

    @Override
    protected void startExecutingCustom() {
        return;
    }

    @Override
    protected void updateTaskCustom() {
        if (this.shouldKill) {
//            this.entity.attackEntityFrom(DamageSource.IN_FIRE, this.entity.getHealth() / 10F);
            this.entity.attackEntityFrom(DamageSource.IN_FIRE, this.entity.getMaxHealth() / 10F);
            return;
        }

        if (this.riderWasKilled && this.riderDeathTimeStamp > 0) {
            if (this.entity.ticksExisted - this.riderDeathTimeStamp > MAXIMUM_TICKS_AFTER_RIDER_DEATH) {
//                this.shouldKill = true;
                startKilling();
            }
            return;
        }

        if (this.riderWasKilled && this.riderDeathTimeStamp <= 0) {
            this.riderDeathTimeStamp = this.entity.ticksExisted;
            return;
        }

        if (this.riderLinked) {
            if (this.rider == null || !this.rider.isEntityAlive()) {
                this.riderWasKilled = true;
                return;
            }
        }

        if (this.entity.getPassengers().isEmpty()) {
            if (this.entity.ticksExisted > MAXIMUM_TICKS_WITHOUT_RIDER) {
//                this.shouldKill = true;
                startKilling();
                return;
            }
        }
    }

    private void startKilling() {
        this.shouldKill = true;
        this.setShouldKillTag();
        this.initHPAmount();
    }

    private void setShouldKillTag() {
        final NBTTagCompound entityData = this.entity.getEntityData();
        if (!entityData.hasKey(SHOULD_KILL_NBT_TAG)) {
            entityData.setBoolean(SHOULD_KILL_NBT_TAG, true);
        }
    }

    private void initHPAmount() {
//        this.hpAmount = this.entity.getHealth() / (float) HP_PERCENT_TO_DAMAGE;
        this.hpAmount = this.entity.getMaxHealth() / (float) HP_PERCENT_TO_DAMAGE;

//        // TODO remove debug
//        for (EntityPlayer player : this.entity.world.playerEntities) {
//            player.sendMessage(new TextComponentString("HP amount: " + this.hpAmount));
//        }

//        this.setHPAmountTag();
    }

//    private void setHPAmountTag() {
//        final NBTTagCompound entityData = this.entity.getEntityData();
//        if (!entityData.hasKey(HP_AMOUNT_NBT_TAG)) {
//            entityData.setFloat(HP_AMOUNT_NBT_TAG, this.hpAmount);
//        }
//    }

    @Override
    protected void resetTaskCustom() {
        return;
    }

    @Override
    public boolean shouldExecuteCustom() {
        return true;
    }

//    @Override
//    public int shouldExecuteUpdateInterval() {
//        return super.getDefaultShouldExecuteInterval();
//    }
}