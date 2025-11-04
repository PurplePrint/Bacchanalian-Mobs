package com.purplerupter.bacchanalianmobs.lords.ability.ai;

import com.purplerupter.bacchanalianmobs.aiutils.passability.RoofChecker;
import com.purplerupter.bacchanalianmobs.aiutils.motion.CalculateMotion;
import com.purplerupter.bacchanalianmobs.aiutils.target.LawfulTarget;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;

import java.util.Random;

public class AIJumperNew extends EntityAIBase {
    private final EntityLiving mob;

    private boolean shouldContinueCached = false;
    private boolean firstShouldContinue = true;

    private int timer = 0;

    private static final double speed = 0.4D; // скорость движения по XZ в полёте

    private final short jumpHeight;
    private final short maxFarDistance;
    private final short minimumInterval;
    private final short maximumInterval;
    private final byte chance;

    private boolean isJumping = false;
    private static final double gravityBoost = 0.15D; // дополнительная "гравитация"
    private static final double steeringStrength = 0.4D; // насколько сильно корректировать XZ к цели

    private final float minimumRoofHeight;
    private final float collisionOffset;
    private final short collisionRadius;

    private EntityLivingBase victim = null;
//    private BlockPos victimPosOnStart = null;

    public AIJumperNew(
            final EntityLiving mob,
            final short jumpHeight, final short maxFarDistance,
            final short minimumInterval, final short maximumInterval, final byte chance
    ) {
        this.mob = mob;

        this.jumpHeight = jumpHeight;
        this.maxFarDistance = maxFarDistance;
        this.minimumInterval = minimumInterval;
        this.maximumInterval = maximumInterval;
        this.chance = chance;

        this.minimumRoofHeight = this.jumpHeight + mob.height + 1F;
        this.collisionOffset = 1F;

        this.collisionRadius = (short) Math.ceil( ((this.mob.width / 2F) + this.collisionOffset) );
    }

    @Override
    public boolean shouldExecute() {
        if (!LawfulTarget.lawfulTarget(this.mob.getAttackTarget())) {
            return false;
        }

        if (RoofChecker.isRoofTooClose(this.mob, (int) Math.ceil(this.minimumRoofHeight), this.collisionRadius)) {
//            System.out.println("hhhhhhhhhhhhhhhhh 222"); // TODO remove
            return false;
        }

        return true;
    }

    @Override
    public boolean shouldContinueExecuting() {
        if (this.mob.ticksExisted % 10 == 0 || this.firstShouldContinue) {
            this.shouldContinueCached = LawfulTarget.lawfulTarget(this.mob.getAttackTarget());

            if (this.firstShouldContinue) {
                this.firstShouldContinue = false;
            }
        }

        return this.shouldContinueCached;
    }

    @Override
    public void startExecuting() {
        this.victim = this.mob.getAttackTarget();

//        if (this.victimPosOnStart == null) {
//            this.victimPosOnStart = new BlockPos(this.victim);
//        }
    }

    @Override
    public void updateTask() {
        if (this.isJumping) {
            updateJumpingMotion();
        }

        this.timer++;

        if (this.timer >= this.maximumInterval) {
            resetTimer();
            jumpUp();
            return;
        }

        if (this.timer <= this.minimumInterval) {
            return;
        }

        if (this.timer % 20 == 0) {
            Random random = this.mob.getRNG();
            if (random.nextInt(100) <= this.chance) {
                resetTimer();
                jumpUp();
                return;
            }
        }
    }

    private void jumpUp() {
        if (this.victim == null) {
            return;
        }

        double dx = this.victim.posX - this.mob.posX;
        double dz = this.victim.posZ - this.mob.posZ;

        double predictX = this.victim.motionX * 10;
        double predictZ = this.victim.motionZ * 10;

        double targetX = dx + predictX;
        double targetZ = dz + predictZ;

        double distanceXZ = Math.sqrt(targetX * targetX + targetZ * targetZ);
        if (distanceXZ == 0) {
            distanceXZ = 1.0;
        }

        double motionX = (targetX / distanceXZ) * speed;
        double motionZ = (targetZ / distanceXZ) * speed;

        this.mob.motionY = CalculateMotion.calculateMotionYForHeight(this.jumpHeight);
        this.mob.motionX = motionX;
        this.mob.motionZ = motionZ;

        this.isJumping = true; // Устанавливаем флаг прыжка
    }

    private void updateJumpingMotion() {
        if (this.mob.onGround) {
            this.isJumping = false; // Прыжок закончен
            return;
        }

        if (this.mob.motionY >= 0) {
            return;
        }

        // Усиление падения
        this.mob.motionY -= gravityBoost;

        if (this.victim == null) {
            return;
        }

        // Коррекция в воздухе: тянемся к цели
        double dx = this.victim.posX - this.mob.posX;
        double dz = this.victim.posZ - this.mob.posZ;

        double distanceXZ = Math.sqrt(dx * dx + dz * dz);
        if (distanceXZ == 0) {
            distanceXZ = 1.0;
        }

        double steerX = (dx / distanceXZ) * steeringStrength;
        double steerZ = (dz / distanceXZ) * steeringStrength;

        this.mob.motionX += steerX;
        this.mob.motionZ += steerZ;

        // Поворот лицом к цели
        float targetYaw = (float)(Math.atan2(dz, dx) * (180D / Math.PI)) - 90F;
        this.mob.rotationYaw = updateYawSmoothly(this.mob.rotationYaw, targetYaw, 20F);
    }

    private float updateYawSmoothly(float currentYaw, float targetYaw, float maxTurn) {
        float delta = wrapDegrees(targetYaw - currentYaw);

        if (delta > maxTurn) delta = maxTurn;
        if (delta < -maxTurn) delta = -maxTurn;

        return currentYaw + delta;
    }

    private float wrapDegrees(float degrees) {
        degrees = degrees % 360F;
        if (degrees >= 180F) degrees -= 360F;
        if (degrees < -180F) degrees += 360F;
        return degrees;
    }


    private void resetTimer() {
        this.timer = 0;
    }

    @Override
    public void resetTask() {
        resetTimer();

        this.shouldContinueCached = false;
        this.firstShouldContinue = true;

        this.victim = null;
//        this.victimPosOnStart = null;
    }
}