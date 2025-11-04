//package com.purplerupter.bacchanalianmobs.lords.ability.ai;
//
//import net.minecraft.entity.EntityLiving;
//import net.minecraft.entity.ai.EntityAIBase;
//import net.minecraft.entity.player.EntityPlayer;
//import net.minecraft.util.math.BlockPos;
//import net.minecraft.util.math.Vec3d;
//import net.minecraft.world.World;
//
//import static com.purplerupter.bacchanalianmobs.lords.ability.utils.AbilityExecutionUtils.hasTarget;
//
//public class AIJumper extends EntityAIBase {
//
//    private final EntityLiving mob;
//    private short jumpHeight;
//    private final short maxFarDistance;
//    private final byte damageRadius;
//    private final short minimumInterval;
//    private final short maximumInterval;
//    private final byte chance;
//
//    private boolean allowExecutingCached = false;
//    private short timer = 0;
//    private boolean performJumping = false;
//
//    private boolean validPerformingCached = false;
//    private short validPerformingTimer = 0;
//
//    private BlockPos targetPos = null;
//    private Vec3d movementToTarget = null;
//    private short yLevelCurrent = Short.MIN_VALUE;
//    private short yLevelTarget = Short.MIN_VALUE;
//
//    private boolean isReachedByY = false;
//    private boolean isReachedByX = false;
//    private boolean isReachedByZ = false;
//
//    public AIJumper(EntityLiving mob, short jumpHeight, short maxFarDistance, byte damageRadius,
//                    short minimumInterval, short maximumInterval, byte chance) {
//
//        this.mob = mob;
//
//        this.jumpHeight = jumpHeight;
//        this.maxFarDistance = maxFarDistance;
//        this.damageRadius = damageRadius;
//
//        this.minimumInterval = minimumInterval;
//        this.maximumInterval = maximumInterval;
//        this.chance = chance;
//    }
//
//    @Override
//    public boolean shouldExecute() {
//        return true;
//    }
//
//    @Override
//    public boolean shouldContinueExecuting() {
//        if (this.mob.ticksExisted % 20 == 0) {
//            this.allowExecutingCached = hasTarget(this.mob);
//            return this.allowExecutingCached;
//        }
//        return this.allowExecutingCached;
//    }
//
//    @Override
//    public void startExecuting() {
//        for (short i = 0; i < this.jumpHeight; i++) {
//            BlockPos blockAbove = this.mob.getPosition().up(i);
//            if (!this.mob.world.getBlockState(blockAbove).getBlock().isPassable(
//                    this.mob.world,
//                    blockAbove
//            )) {
//                this.jumpHeight = i;
//                break;
//            }
//        }
//    }
//
//    @Override
//    public void updateTask() {
//
//        if (this.performJumping) {
//
//            if (!this.validPerformingCached) {
//                if (!hasTarget(this.mob)) return;
//                if (this.mob.getDistanceSq(this.mob.getAttackTarget()) >= this.maxFarDistance * this.maxFarDistance) return;
//                this.validPerformingCached = true; // Вряд ли моб потеряет цель для атаки, или цель отойдёт слишком далеко, в процессе прыжка, который весьма недолгий
//            }
//
//            // Vertical movement
//            if (this.yLevelTarget == Short.MIN_VALUE || this.yLevelCurrent == Short.MIN_VALUE) {
//                this.yLevelCurrent = (short) this.mob.posY;
//                this.yLevelTarget = (short) (this.yLevelCurrent + this.jumpHeight);
//            }
//
//            if (this.mob.posY < this.yLevelTarget && !this.isReachedByY) {
////                this.mob.motionY = 0.7F;
//                this.mob.addVelocity((byte) 0, 0.3F, (byte) 0);
//                this.mob.isAirBorne = true;
//                this.mob.velocityChanged = true;
//            } else {
////                this.mob.motionY = 0F;
//                this.mob.isAirBorne = false;
//                this.mob.velocityChanged = false;
//                this.isReachedByY = true;
//            }
//
//            // Horizontal movement
//            if (this.targetPos == null) {
//                this.targetPos = new BlockPos(this.mob.getAttackTarget());
//            }
//            if (this.movementToTarget == null) {
//                this.movementToTarget = new Vec3d(
//                        this.mob.getAttackTarget().posX - this.mob.posX,
//                        (byte) 0,
//                        this.mob.getAttackTarget().posZ - this.mob.posZ
//                );
//            }
//
//            if (Math.abs(this.targetPos.getX() - this.mob.posX) > 1) {
//                this.mob.motionX = this.movementToTarget.x / 20 / 3; // TODO подобрать актуальный множитель, а не наугад
//            } else {
//                this.isReachedByX = true;
//                this.mob.motionX = 0;
//            }
//            if (Math.abs(this.targetPos.getZ() - this.mob.posZ) > 1) {
//                this.mob.motionZ = this.movementToTarget.z / 20 / 3; // TODO подобрать актуальный множитель, а не наугад
//            } else {
//                this.isReachedByZ = true;
//                this.mob.motionZ = 0;
//            }
//
//            // Finish
//            if (this.isReachedByY && this.isReachedByX && this.isReachedByZ) {
//                this.validPerformingCached = false;
//                this.performJumping = false;
//                this.timer = 0;
//                this.targetPos = null;
//                this.movementToTarget = null;
//                this.yLevelTarget = Short.MIN_VALUE;
//                this.yLevelCurrent = Short.MIN_VALUE;
//                this.isReachedByY = false;
//                this.isReachedByX = false;
//                this.isReachedByZ = false;
//            }
//
////            if (this.mob.getDistanceSq(this.mob.getAttackTarget()) <= this.damageRadius ) {
////                this.performJumping = false;
////            }
//
//            return;
//        }
//
//        if (!this.mob.isAirBorne) {
//            this.timer++;
//        }
//
//        if (this.timer >= this.maximumInterval) {
//            this.timer = 0;
//            this.performJumping = true;
//            return;
//        }
//
//        if (this.timer <= this.minimumInterval) {
//            return;
//        }
//
//        if (this.timer % 20 == 0) {
//            if (this.mob.getRNG().nextInt(100) < this.chance) {
//                this.timer = 0;
//                this.performJumping = true;
//                return;
//            }
//        }
//
//    }
//
//}
