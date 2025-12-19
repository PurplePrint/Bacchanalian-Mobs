package com.purplerupter.bacchanalianmobs.aaa;

import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.pathfinding.Path;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class DebugEntityAIAttackMelee extends EntityAIBase {
    World world;
    protected EntityCreature attacker;
    /** An amount of decrementing ticks that allows the entity to attack once the tick reaches 0. */
    protected int attackTick;
    /** The speed with which the mob will approach the target */
    double speedTowardsTarget;
    /** When true, the mob will continue chasing its target, even if it can't find a path to them right now. */
    boolean longMemory;
    /** The PathEntity of our entity. */
    Path path;
    private int delayCounter;
    private double targetX;
    private double targetY;
    private double targetZ;
    protected final int attackInterval = 20;
    private int failedPathFindingPenalty = 0;
    private boolean canPenalize = false;

    public DebugEntityAIAttackMelee(EntityCreature creature, double speedIn, boolean useLongMemory)
    {
        this.attacker = creature;
        this.world = creature.world;
        this.speedTowardsTarget = speedIn;
        this.longMemory = useLongMemory;
        this.setMutexBits(3);
    }

    /**
     * Returns whether the EntityAIBase should begin execution.
     */
    public boolean shouldExecute()
    {
        EntityLivingBase entitylivingbase = this.attacker.getAttackTarget();

        if (entitylivingbase == null)
        {
            System.out.println("should-01-false");
            return false;
        }
        else if (!entitylivingbase.isEntityAlive())
        {
            System.out.println("should-02-false");
            return false;
        }
        else
        {
            if (canPenalize)
            {
                if (--this.delayCounter <= 0)
                {
                    this.path = this.attacker.getNavigator().getPathToEntityLiving(entitylivingbase);
                    this.delayCounter = 4 + this.attacker.getRNG().nextInt(7);
                    return this.path != null;
                }
                else
                {
                    System.out.println("should-03-true");
                    return true;
                }
            }
            this.path = this.attacker.getNavigator().getPathToEntityLiving(entitylivingbase);

            if (this.path != null)
            {
                System.out.println("should-03-true");
                return true;
            }
            else
            {
//                return this.getAttackReachSqr(entitylivingbase) >= this.attacker.getDistanceSq(entitylivingbase.posX, entitylivingbase.getEntityBoundingBox().minY, entitylivingbase.posZ);
                boolean b = this.getAttackReachSqr(entitylivingbase) >= this.attacker.getDistanceSq(entitylivingbase.posX, entitylivingbase.getEntityBoundingBox().minY, entitylivingbase.posZ);
                if (b) {
                    System.out.println("should-04-true");
                    return true;
                } else {
                    System.out.println("should-05-false");
                    return false;
                }
            }
        }
    }

    /**
     * Returns whether an in-progress EntityAIBase should continue executing
     */
    public boolean shouldContinueExecuting()
    {
        EntityLivingBase entitylivingbase = this.attacker.getAttackTarget();

        if (entitylivingbase == null)
        {
            System.out.println("continue-01-false");
            return false;
        }
        else if (!entitylivingbase.isEntityAlive())
        {
            System.out.println("continue-02-false");
            return false;
        }
        else if (!this.longMemory)
        {
//            return !this.attacker.getNavigator().noPath();
            boolean b = !this.attacker.getNavigator().noPath();
            if (b) {
                System.out.println("continue-03-true");
                return true;
            } else {
                System.out.println("continue-04-false");
                return false;
            }
        }
        else if (!this.attacker.isWithinHomeDistanceFromPosition(new BlockPos(entitylivingbase)))
        {
            System.out.println("continue-05-false");
            return false;
        }
        else
        {
//            return !(entitylivingbase instanceof EntityPlayer) || !((EntityPlayer)entitylivingbase).isSpectator() && !((EntityPlayer)entitylivingbase).isCreative();
            boolean b = !(entitylivingbase instanceof EntityPlayer) || !((EntityPlayer)entitylivingbase).isSpectator() && !((EntityPlayer)entitylivingbase).isCreative();
            if (b) {
                System.out.println("continue-06-true");
                return true;
            } else {
                System.out.println("continue-07-false");
                return false;
            }
        }
    }

    /**
     * Execute a one shot task or start executing a continuous task
     */
    public void startExecuting()
    {
        System.out.println("start");
        this.attacker.getNavigator().setPath(this.path, this.speedTowardsTarget);
        this.delayCounter = 0;
    }

    /**
     * Reset the task's internal state. Called when this task is interrupted by another one
     */
    public void resetTask()
    {
        System.out.println("reset");
        EntityLivingBase entitylivingbase = this.attacker.getAttackTarget();

        if (entitylivingbase instanceof EntityPlayer && (((EntityPlayer)entitylivingbase).isSpectator() || ((EntityPlayer)entitylivingbase).isCreative()))
        {
            this.attacker.setAttackTarget((EntityLivingBase)null);
        }

        this.attacker.getNavigator().clearPath();
    }

    /**
     * Keep ticking a continuous task that has already been started
     */
    public void updateTask()
    {
        System.out.println("tick-01");
        EntityLivingBase entitylivingbase = this.attacker.getAttackTarget();
//        System.out.println("Target: "
//                + (entitylivingbase != null
//                ? entitylivingbase.getClass().getSimpleName() + "/" + entitylivingbase.getName()
//                : null)
//        );
        this.attacker.getLookHelper().setLookPositionWithEntity(entitylivingbase, 30.0F, 30.0F);
        double d0 = this.attacker.getDistanceSq(entitylivingbase.posX, entitylivingbase.getEntityBoundingBox().minY, entitylivingbase.posZ);
        --this.delayCounter;

        boolean b1 = (this.longMemory || this.attacker.getEntitySenses().canSee(entitylivingbase));
        boolean b2 = this.delayCounter <= 0;
        boolean b3 = this.targetX == 0.0D && this.targetY == 0.0D && this.targetZ == 0.0D;
        boolean b4 = entitylivingbase.getDistanceSq(this.targetX, this.targetY, this.targetZ) >= 1.0D;
        boolean b5 = this.attacker.getRNG().nextFloat() < 0.05F;

        String debug = "";
        if (!b1)
            debug = debug + " b1 ";
        if (!b2)
            debug = debug + " b2 ";
        if (!b3)
            debug = debug + " b3 ";
        if (!b4)
            debug = debug + " b4 ";
        if (!b5)
            debug = debug + " b5 ";

        if (!debug.isEmpty()) {
            System.out.println("Condition in updateTask(): " + debug);
        }

//        if ((this.longMemory || this.attacker.getEntitySenses().canSee(entitylivingbase))
//                && this.delayCounter <= 0
//                && (this.targetX == 0.0D && this.targetY == 0.0D && this.targetZ == 0.0D
//                    || entitylivingbase.getDistanceSq(this.targetX, this.targetY, this.targetZ) >= 1.0D
//                    || this.attacker.getRNG().nextFloat() < 0.05F
//                )
//        ) {
        if (b1 && b2 && (b3 || b4 || b5)) {
            System.out.println("tick-02");
            this.targetX = entitylivingbase.posX;
            this.targetY = entitylivingbase.getEntityBoundingBox().minY;
            this.targetZ = entitylivingbase.posZ;
            this.delayCounter = 4 + this.attacker.getRNG().nextInt(7);

            if (this.canPenalize)
            {
                this.delayCounter += failedPathFindingPenalty;
                if (this.attacker.getNavigator().getPath() != null)
                {
                    System.out.println("tick-03");
                    net.minecraft.pathfinding.PathPoint finalPathPoint = this.attacker.getNavigator().getPath().getFinalPathPoint();
                    if (finalPathPoint != null && entitylivingbase.getDistanceSq(finalPathPoint.x, finalPathPoint.y, finalPathPoint.z) < 1)
                        failedPathFindingPenalty = 0;
                    else
                        failedPathFindingPenalty += 10;
                }
                else
                {
                    System.out.println("tick-04");
                    failedPathFindingPenalty += 10;
                }
            }

            if (d0 > 1024.0D)
            {
                this.delayCounter += 10;
            }
            else if (d0 > 256.0D)
            {
                this.delayCounter += 5;
            }

            if (!this.attacker.getNavigator().tryMoveToEntityLiving(entitylivingbase, this.speedTowardsTarget))
            {
                this.delayCounter += 15;
            }
        }

        this.attackTick = Math.max(this.attackTick - 1, 0);
        this.checkAndPerformAttack(entitylivingbase, d0);
    }

    protected void checkAndPerformAttack(EntityLivingBase enemy, double distToEnemySqr)
    {
        double d0 = this.getAttackReachSqr(enemy);

        System.out.println("Distance: " + d0 + " || attackTick: " + this.attackTick);

        if (distToEnemySqr <= d0 && this.attackTick <= 0)
        {
            System.out.println("attack");
            this.attackTick = 20;
            this.attacker.swingArm(EnumHand.MAIN_HAND);
            this.attacker.attackEntityAsMob(enemy);
        }
    }

    protected double getAttackReachSqr(EntityLivingBase attackTarget)
    {
        return (double)(this.attacker.width * 2.0F * this.attacker.width * 2.0F + attackTarget.width);
    }
}