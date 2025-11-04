package com.purplerupter.bacchanalianmobs.lords.ability.ai;

import com.purplerupter.bacchanalianmobs.lords.ability.utils.shoot.EntityBlazeSpark;
import com.purplerupter.bacchanalianmobs.lords.ability.utils.shoot.EntityFrozenSpark;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.init.SoundEvents;

import static com.purplerupter.bacchanalianmobs.lords.ability.utils.AbilityExecutionUtils.hasTarget;

public class FrozenShootAI extends EntityAIBase {
    private final EntityLiving mob;
    private int timer;

    private short interval;

    public FrozenShootAI(EntityLiving mob, short interval) {
        this.mob = mob;
        this.interval = interval;
    }

    @Override
    public boolean shouldExecute() {
        return true;
    }

    @Override
    public void updateTask() {
        if (hasTarget(this.mob)) {
            this.timer++;

            this.mob.getLookHelper().setLookPositionWithEntity(this.mob.getAttackTarget(), 180.0F, 180.0F);

            if (this.timer >= this.interval) {
                this.timer = 0;
                EntityFrozenSpark frozenSpark = new EntityFrozenSpark(this.mob.world, this.mob, this.mob.getAttackTarget(),
                        this.mob.getHorizontalFacing().getAxis());
                this.mob.world.spawnEntity(frozenSpark);
                this.mob.playSound(SoundEvents.ENTITY_SHULKER_SHOOT, 2.0F,
                        (this.mob.getRNG().nextFloat() - this.mob.getRNG().nextFloat()) * 0.2F + 1.0F);
            }

        }
    }
}
