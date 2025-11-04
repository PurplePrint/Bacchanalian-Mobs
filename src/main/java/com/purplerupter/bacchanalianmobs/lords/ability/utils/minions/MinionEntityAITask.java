package com.purplerupter.bacchanalianmobs.lords.ability.utils.minions;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.util.DamageSource;

public class MinionEntityAITask extends EntityAIBase {

    public static final int PRIORITY = 1;

    private static final short DEFAULT_MAXIMUM_DITANCE = 90;
    private static final float DAMAGE_AMOUNT = 6.0F;

    private boolean hurt;

    private final EntityLiving minion;
    private final EntityLiving owner;
    private final short maxDistance;

    public MinionEntityAITask(EntityLiving minion, EntityLiving owner, short maxDistance) {
        if (maxDistance == Short.MIN_VALUE) {
            maxDistance = DEFAULT_MAXIMUM_DITANCE;
        }

//        System.out.println("Minion: " + minion + " || Owner: " + owner + " || Max distance: " + maxDistance);

        this.minion = minion;
        this.owner = owner;
        this.maxDistance = maxDistance;
    }

    @Override
    public boolean shouldExecute() {
        return true;
    }

    @Override
    public void updateTask() {

        // fallback if the owner is null ('something went wrong' case)
        if (this.owner == null) {
            if (this.minion.ticksExisted % 20 == 0) {
                this.minion.attackEntityFrom(DamageSource.OUT_OF_WORLD, DAMAGE_AMOUNT);
            }
        }

        if (this.hurt) {
            if (this.minion.ticksExisted % 20 == 0) {
                this.minion.attackEntityFrom(DamageSource.OUT_OF_WORLD, DAMAGE_AMOUNT);
            }
        }

        if (this.minion.ticksExisted % 40 == 0) {
            if (this.minion.getDistanceSq(this.owner) > this.maxDistance * this.maxDistance) {
                this.hurt = true;
            } else {
                this.hurt = false;
            }
        }
    }
}
