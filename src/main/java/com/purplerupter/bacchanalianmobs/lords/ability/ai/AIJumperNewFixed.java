package com.purplerupter.bacchanalianmobs.lords.ability.ai;

import com.purplerupter.bacchanalianmobs.MutexConstants;
import com.purplerupter.bacchanalianmobs.aitemplate.EntityAITemplate;
import com.purplerupter.bacchanalianmobs.aiutils.motion.CalculateMotion;
import com.purplerupter.bacchanalianmobs.aiutils.passability.RoofChecker;
import net.minecraft.entity.EntityLiving;

public class AIJumperNewFixed extends EntityAITemplate {

//    private static final double speed = 0.4D; // скорость движения по XZ в полёте
//    private static final double speed = 2.0D; // Дальность полёта, на самом деле, а не скорость
    private static final double speed = 1.0D;

    private final short jumpHeight;
    private final short maxFarDistance;
    private final short minimumInterval;
    private final short maximumInterval;
    private final byte chance;

//    private boolean isJumping = false;
    private static final double gravityBoost = 0.15D; // дополнительная "гравитация"
    private static final double steeringStrength = 0.4D; // насколько сильно корректировать XZ к цели

    private final float minimumRoofHeight;
    private final float collisionOffset;
    private final short collisionRadius;

    public AIJumperNewFixed(
            final EntityLiving mob,
            final short jumpHeight, final short maxFarDistance,
            final short minimumInterval, final short maximumInterval, final byte chance
    ) {
        super(mob);

        this.jumpHeight = jumpHeight;
        this.maxFarDistance = maxFarDistance;
        this.minimumInterval = minimumInterval;
        this.maximumInterval = maximumInterval;
        this.chance = chance;

        this.minimumRoofHeight = this.jumpHeight + mob.height + 1F;
        this.collisionOffset = 1F;

        this.collisionRadius = (short) Math.ceil( ((this.entity.width / 2F) + this.collisionOffset) );
    }

    @Override
    public int getTaskPriority() {
        return 0;
    }

    @Override
    public int getMutexBit() {
        return MutexConstants.LEAP_ANY_TYPE;
    }

    @Override
    public int shouldContinueUpdateInterval() {
//        return super.getDefaultShouldExecuteInterval();
        return super.getDefaultShouldContinueInterval();
    }

    @Override
    public boolean shouldExecuteCustom() {
        if (!lawfulAttackTarget()) {
            return false;
        }

        if (RoofChecker.isRoofTooClose(this.entity, (int) Math.ceil(this.minimumRoofHeight), this.collisionRadius)) {
            return false;
        }

        return true;
    }

//    @Override
//    public int shouldExecuteUpdateInterval() {
//        return super.getDefaultShouldExecuteInterval();
//    }

    @Override
    public boolean updateShouldContinue() {
        return lawfulAttackTarget();
    }

    @Override
    protected void startExecutingCustom() {

    }

    @Override
    protected void updateTaskCustom() {
//        if (this.isJumping) {
//            updateJumpingMotion();
//        }

        if (this.tickTimerAll >= this.maximumInterval) {
            resetTimerAll();
            jumpUp();
            return;
        }

        if (this.tickTimerAll <= this.minimumInterval) {
            return;
        }

        if (this.tickTimerAll % 20 == 0) {
            if (this.random.nextInt(100) <= this.chance) {
                resetTimerAll();
                jumpUp();
                return;
            }
        }
    }

    @Override
    protected void resetTaskCustom() {

    }


    protected void jumpUp() {
        if (this.attackTarget == null) {
            return;
        }

        // Вектор направления к цели
        final double dx = this.attackTarget.posX - this.entity.posX;
        final double dz = this.attackTarget.posZ - this.entity.posZ;

        final double predictX = this.attackTarget.motionX * 10;
        final double predictZ = this.attackTarget.motionZ * 10;

        final double targetX = dx + predictX;
        final double targetZ = dz + predictZ;

        double horizontalDistance = Math.sqrt(dx * dx + dz * dz);
        if (horizontalDistance == 0) {
            horizontalDistance = 1.0;
        }

        final double motionX = (targetX / horizontalDistance) * getSpeed(horizontalDistance);
        final double motionZ = (targetZ / horizontalDistance) * getSpeed(horizontalDistance);

        this.entity.motionX = motionX;
        this.entity.motionY = CalculateMotion.calculateMotionYForHeight(this.jumpHeight);
        this.entity.motionZ = motionZ;
        this.entity.velocityChanged = true;

//        this.isJumping = true;
    }

    protected double getSpeed(final double horizontalDistance) {
//        return speed * Math.max(1, (horizontalDistance / 8));
        return speed * Math.max(1, (horizontalDistance / 6));
    }
}