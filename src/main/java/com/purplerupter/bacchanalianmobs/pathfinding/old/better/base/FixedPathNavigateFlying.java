package com.purplerupter.bacchanalianmobs.pathfinding.old.better.base;

import com.purplerupter.bacchanalianmobs.aiutils.target.LawfulTarget;
import com.purplerupter.bacchanalianmobs.pathfinding.CustomFlyingNodeProcessor;
import com.purplerupter.bacchanalianmobs.pathfinding.CustomPathFinderFlying;
import com.purplerupter.bacchanalianmobs.transport.parrot.EntityTransportParrot;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.pathfinding.PathFinder;
import net.minecraft.pathfinding.PathNavigateFlying;
import net.minecraft.pathfinding.PathPoint;
import net.minecraft.world.World;

public class FixedPathNavigateFlying extends PathNavigateFlying {

    public static final int updateInterval = EntityTransportParrot.intervalToMove;
    public static final double MAX_DISTANCE_TO_TARGET = EntityTransportParrot.DISTANCE_TO_TARGET_TOLERANCE_SQ;

    private EntityLivingBase target;

    public FixedPathNavigateFlying(EntityLiving entityIn, World worldIn) {
        super(entityIn, worldIn);
    }

    @Override
    protected PathFinder getPathFinder()
    {
        final CustomFlyingNodeProcessor processor = new CustomFlyingNodeProcessor();
        processor.setCanEnterDoors(true);
        this.nodeProcessor = processor;
        return new CustomPathFinderFlying(processor, this.entity);
    }

    public void updateAttackTarget(final EntityLivingBase target) {
        if (this.target == null) {
            this.target = target;
            return;
        }
        if (!LawfulTarget.lawfulTarget(this.target, true)) {
            this.target = target;
            return;
        }
    }

    @Override
    protected boolean canNavigate() {
        return !this.isInLiquid() || (this.isInLiquid() && this.canFloat());
    }

    // Костыль. По какой-то причине, моб двигается, только если вызывать этот метод каждый тик. Но я не хочу чтобы путь так часто перестраивался.
    @Override
    public boolean tryMoveToXYZ(double x, double y, double z, double speedIn) {
        if (this.needToUpdatePath()) {
            return this.setPath(this.getPathToXYZ(x, y, z), speedIn);

        } else {
            return this.setPath(this.currentPath, speedIn);
        }
    }

    private boolean needToUpdatePath() {
        if (this.noPath()) {
            return true;
        }

        if (this.entity.ticksExisted % updateInterval == 0) {
            if (this.target != null && this.target.isEntityAlive()) {
                if (this.currentPath != null) {
                    if (this.currentPath.getFinalPathPoint() != null) {

                        final PathPoint finishPoint = this.currentPath.getFinalPathPoint();
                        if (this.target.getDistanceSq(finishPoint.x, finishPoint.y, finishPoint.z) > MAX_DISTANCE_TO_TARGET) {
                            return true;
                        }

                    } else { return true; }
                } else { return true; }
            }
        }

        return false;
    }

}