package com.purplerupter.bacchanalianmobs.ai;

import com.purplerupter.bacchanalianmobs.aiutils.target.LawfulTarget;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAITasks;
import net.minecraft.util.math.MathHelper;

import javax.annotation.Nullable;

public class RotateBodyAndHeadAI extends EntityAIBase {

    public static final int TASK_PRIORITY = 0;

    private final EntityLiving mob;
    @Nullable
    private EntityLivingBase target;

    private boolean rotationEnabled;

    public RotateBodyAndHeadAI(EntityLiving mob) {
        this.mob = mob;
        this.rotationEnabled = false;
    }

    @Override
    public boolean shouldExecute() {
        if (!this.rotationEnabled) {
            return false;
        }
        this.target = this.mob.getAttackTarget();
        return isLawfulTarget();
    }

    @Override
    public boolean shouldContinueExecuting() {
        boolean lawfulTarget = isLawfulTarget();
        if (!lawfulTarget) {
            if (this.target != this.mob.getAttackTarget()) {
                this.target = this.mob.getAttackTarget();
                return isLawfulTarget();
            }
        }
        return lawfulTarget;
    }
    private boolean isLawfulTarget() {
        return LawfulTarget.lawfulTarget(this.target);
    }

    @Override
    public void updateTask() {
        rotate(this.mob, this.target);
    }

    public void enableRotation() {
        this.rotationEnabled = true;
    }
    public void disableRotation() {
        this.rotationEnabled = false;
    }

    public static void enableRotationForMob(EntityLiving mob) {
        changeRotationState(mob, true);
    }

    public static void disableRotationForMob(EntityLiving mob) {
        changeRotationState(mob, false);
    }

    private static void changeRotationState(EntityLiving mob, boolean state) {
        for (EntityAITasks.EntityAITaskEntry entry : mob.tasks.taskEntries) {
            if (entry.action instanceof RotateBodyAndHeadAI) {
                if (state) {
                    ((RotateBodyAndHeadAI) entry.action).enableRotation();
                } else {
                    ((RotateBodyAndHeadAI) entry.action).disableRotation();
                }
                break;
            }
        }
    }


    private static void rotate(EntityLiving entity, EntityLivingBase target) {
        entity.getLookHelper().setLookPositionWithEntity(target, entity.rotationYaw, entity.cameraPitch);
        faceTowardsLookDirection(entity, entity.rotationYaw);
    }

    private static void faceTowardsLookDirection(EntityLiving entity, float maxYawSpeed) {
        float targetYaw = entity.rotationYawHead;
        float currentYaw = entity.renderYawOffset;

        float delta = MathHelper.wrapDegrees(targetYaw - currentYaw);
        float turn = MathHelper.clamp(delta, -maxYawSpeed, maxYawSpeed);

        entity.rotationYaw += turn;
    }
}