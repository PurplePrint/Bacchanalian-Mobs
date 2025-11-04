package com.purplerupter.bacchanalianmobs.features.creeper;

import net.minecraft.block.Block;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.World;

public class Breach extends EntityAIBase {
    private final EntityCreeper creeper;
    private final World world;
    private EntityLivingBase target;
    private int tickCounter;
    private boolean yes = false;
    private boolean explodeConditionCached = false;

    private static final short interval = 10;
    private byte maxDistance;
    private int maxDistanceSq;

    private final float explodeStrength;
    public static final float defaultExplodeStrength = 6.0F;

    public Breach(final EntityLiving entity, final byte maxDistance) {
        this(entity, maxDistance, defaultExplodeStrength);
    }

    public Breach(final EntityLiving entity, final byte maxDistance, final float explodeStrength) {
        this.creeper = (EntityCreeper) entity;
        this.world = entity.getEntityWorld();

        this.explodeStrength = explodeStrength;

        this.maxDistance = maxDistance;
        this.maxDistanceSq = maxDistance * maxDistance;
    }

    @Override
    public boolean shouldExecute() {
//        return true;
        return this.creeper.getAttackTarget() != null;
    }

    @Override
    public void updateTask() {
        this.tickCounter++;

        if (this.tickCounter % 3 == 0) {
            this.explodeConditionCached = explodeCondition();

            // TODO remove debug
//            if (!this.explodeConditionCached) {
//                System.out.println("False!");
//            }
        }

//        if (explodeCondition()) {
        if (this.explodeConditionCached) {
//            System.out.println("Yes..."); // TODO remove debug
            this.creeper.setCreeperState(1);
            return;
        }

        if (this.tickCounter % interval == 0) {

            if (this.target == null || !this.target.isEntityAlive()
                    || (this.creeper.getAttackTarget() != null && this.target.getEntityId() != this.creeper.getAttackTarget().getEntityId())) {
                this.target = this.creeper.getAttackTarget();
            }
            if (validTarget() && validCreeperState()) {

                final double sqDistanceToTarget = this.creeper.getDistanceSq(target);
                if (sqDistanceToTarget <= maxDistanceSq) {

                    final Vec3d startVec = new Vec3d(this.creeper.posX, this.creeper.posY + this.creeper.getEyeHeight(), this.creeper.posZ);
                    final Vec3d endVec = new Vec3d(this.target.posX, this.target.posY + this.target.getEyeHeight(), this.target.posZ);
                    if (checkExplosionResistance(startVec, endVec)) {

                        startBreaching();
                    }
                }

            }
            // TODO remove debug
//            else {
//                System.out.println("Valid target? " + validTarget() + " || Valid creeper? " + validCreeperState());
//            }
        }
    }

    private boolean explodeCondition() {
        return this.yes
                && this.target != null && this.creeper.getAttackTarget() != null
                && this.creeper.getNavigator().noPath()
                && this.target.getEntityId() == this.creeper.getAttackTarget().getEntityId();
    }

    private boolean validTarget() {
        return this.target instanceof EntityPlayer
                && this.target.isEntityAlive()
//                && !this.target.isAirBorne && !this.target.isElytraFlying(); // TODO если игрок в прыжке - он тоже isAirBorne()!
                && !this.target.isElytraFlying();
    }

    private boolean validCreeperState() {
        return this.creeper.getNavigator().noPath()
                // TODO универсальный класс, один на весь мод!
                && !this.creeper.isAirBorne && !this.creeper.isRiding() && !this.creeper.isOnLadder();
    }

    private boolean checkExplosionResistance(Vec3d startVec, Vec3d endVec) {
        BlockPos currentPos = new BlockPos(startVec);

        while (currentPos.distanceSq(endVec.x, endVec.y, endVec.z) > 1) {
            Block block = this.world.getBlockState(currentPos).getBlock();

            float resistance = block.getExplosionResistance(this.world, currentPos, this.creeper, null);
            if (resistance < 6.0F) { // 6.0F - стандартное значение взрывной силы крипера
                return true;
            }

            // Переход к следующему блоку на линии
            RayTraceResult result = this.world.rayTraceBlocks(startVec, endVec, false, true, false);
            if (result == null)
                break;
            currentPos = result.getBlockPos().offset(result.sideHit);
            startVec = new Vec3d(currentPos.getX(), currentPos.getY(), currentPos.getZ());
        }

        return false;
    }

    private void startBreaching() {
        this.creeper.setCreeperState(1);
        this.yes = true;
        this.explodeConditionCached = true;
//        this.target.sendMessage(new TextComponentString("Breach!")); // TODO remove debug
    }
}