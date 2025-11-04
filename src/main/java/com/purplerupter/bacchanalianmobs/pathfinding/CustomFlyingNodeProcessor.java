package com.purplerupter.bacchanalianmobs.pathfinding;

import com.purplerupter.bacchanalianmobs.aaalib.blockpos.AsyncBlockPosPool;
import net.minecraft.entity.EntityLiving;
import net.minecraft.pathfinding.FlyingNodeProcessor;
import net.minecraft.pathfinding.PathNodeType;
import net.minecraft.pathfinding.PathPoint;
import net.minecraft.world.IBlockAccess;

import javax.annotation.Nullable;

public class CustomFlyingNodeProcessor extends FlyingNodeProcessor {
    @Override
    public int findPathOptions(PathPoint[] pathOptions, PathPoint currentPoint, PathPoint targetPoint, float maxDistance)
    {
        int i = 0;
        PathPoint pathpoint = this.openPoint(
                currentPoint.x,
//                currentPoint.y,
                currentPoint.y + flyAboveFloor(currentPoint.x, currentPoint.y, currentPoint.z + 1),
                currentPoint.z + 1
        );
        PathPoint pathpoint1 = this.openPoint(
                currentPoint.x - 1,
//                currentPoint.y,
                currentPoint.y + flyAboveFloor(currentPoint.x - 1, currentPoint.y, currentPoint.z),
                currentPoint.z
        );
        PathPoint pathpoint2 = this.openPoint(
                currentPoint.x + 1,
//                currentPoint.y,
                currentPoint.y + flyAboveFloor(currentPoint.x + 1, currentPoint.y, currentPoint.z),
                currentPoint.z
        );
        PathPoint pathpoint3 = this.openPoint(
                currentPoint.x,
//                currentPoint.y,
                currentPoint.y + flyAboveFloor(currentPoint.x, currentPoint.y, currentPoint.z - 1),
                currentPoint.z - 1
        );
        PathPoint pointUp = this.openPoint(currentPoint.x, currentPoint.y + 1, currentPoint.z);
        PathPoint pointDown = this.openPoint(currentPoint.x, currentPoint.y - 1, currentPoint.z);

        if (pathpoint != null && !pathpoint.visited && pathpoint.distanceTo(targetPoint) < maxDistance)
        {
            pathOptions[i++] = pathpoint;
        }

        if (pathpoint1 != null && !pathpoint1.visited && pathpoint1.distanceTo(targetPoint) < maxDistance)
        {
            pathOptions[i++] = pathpoint1;
        }

        if (pathpoint2 != null && !pathpoint2.visited && pathpoint2.distanceTo(targetPoint) < maxDistance)
        {
            pathOptions[i++] = pathpoint2;
        }

        if (pathpoint3 != null && !pathpoint3.visited && pathpoint3.distanceTo(targetPoint) < maxDistance)
        {
            pathOptions[i++] = pathpoint3;
        }

        if (pointUp != null && !pointUp.visited && pointUp.distanceTo(targetPoint) < maxDistance)
        {
            pathOptions[i++] = pointUp;
        }

        if (pointDown != null && !pointDown.visited && pointDown.distanceTo(targetPoint) < maxDistance)
        {
            pathOptions[i++] = pointDown;
        }

        boolean flag = pathpoint3 == null || pathpoint3.costMalus != 0.0F;
        boolean flag1 = pathpoint == null || pathpoint.costMalus != 0.0F;
        boolean flag2 = pathpoint2 == null || pathpoint2.costMalus != 0.0F;
        boolean flag3 = pathpoint1 == null || pathpoint1.costMalus != 0.0F;
        boolean flagUp = pointUp == null || pointUp.costMalus != 0.0F;
        boolean flagDown = pointDown == null || pointDown.costMalus != 0.0F;

        if (flag && flag3)
        {
            PathPoint pathpoint6 = this.openPoint(
                    currentPoint.x - 1,
//                    currentPoint.y,
                    currentPoint.y + flyAboveFloor(currentPoint.x - 1, currentPoint.y, currentPoint.z - 1),
                    currentPoint.z - 1
            );

            if (pathpoint6 != null && !pathpoint6.visited && pathpoint6.distanceTo(targetPoint) < maxDistance)
            {
                pathOptions[i++] = pathpoint6;
            }
        }

        if (flag && flag2)
        {
            PathPoint pathpoint7 = this.openPoint(
                    currentPoint.x + 1,
//                    currentPoint.y,
                    currentPoint.y + flyAboveFloor(currentPoint.x + 1, currentPoint.y, +currentPoint.z - 1),
                    currentPoint.z - 1
            );

            if (pathpoint7 != null && !pathpoint7.visited && pathpoint7.distanceTo(targetPoint) < maxDistance)
            {
                pathOptions[i++] = pathpoint7;
            }
        }

        if (flag1 && flag3)
        {
            PathPoint pathpoint8 = this.openPoint(
                    currentPoint.x - 1,
                    currentPoint.y + flyAboveFloor(currentPoint.x - 1, currentPoint.y, currentPoint.z + 1),
                    currentPoint.z + 1
            );

            if (pathpoint8 != null && !pathpoint8.visited && pathpoint8.distanceTo(targetPoint) < maxDistance)
            {
                pathOptions[i++] = pathpoint8;
            }
        }

        if (flag1 && flag2)
        {
            PathPoint pathpoint9 = this.openPoint(
                    currentPoint.x + 1,
                    currentPoint.y + flyAboveFloor(currentPoint.x + 1, currentPoint.y, currentPoint.z + 1),
                    currentPoint.z + 1
            );

            if (pathpoint9 != null && !pathpoint9.visited && pathpoint9.distanceTo(targetPoint) < maxDistance)
            {
                pathOptions[i++] = pathpoint9;
            }
        }

        if (flag && flagUp)
        {
            PathPoint pathpoint10 = this.openPoint(currentPoint.x, currentPoint.y + 1, currentPoint.z - 1);

            if (pathpoint10 != null && !pathpoint10.visited && pathpoint10.distanceTo(targetPoint) < maxDistance)
            {
                pathOptions[i++] = pathpoint10;
            }
        }

        if (flag1 && flagUp)
        {
            PathPoint pathpoint11 = this.openPoint(currentPoint.x, currentPoint.y + 1, currentPoint.z + 1);

            if (pathpoint11 != null && !pathpoint11.visited && pathpoint11.distanceTo(targetPoint) < maxDistance)
            {
                pathOptions[i++] = pathpoint11;
            }
        }

        if (flag2 && flagUp)
        {
            PathPoint pathpoint12 = this.openPoint(currentPoint.x + 1, currentPoint.y + 1, currentPoint.z);

            if (pathpoint12 != null && !pathpoint12.visited && pathpoint12.distanceTo(targetPoint) < maxDistance)
            {
                pathOptions[i++] = pathpoint12;
            }
        }

        if (flag3 && flagUp)
        {
            PathPoint pathpoint13 = this.openPoint(currentPoint.x - 1, currentPoint.y + 1, currentPoint.z);

            if (pathpoint13 != null && !pathpoint13.visited && pathpoint13.distanceTo(targetPoint) < maxDistance)
            {
                pathOptions[i++] = pathpoint13;
            }
        }

        if (flag && flagDown)
        {
            PathPoint pathpoint14 = this.openPoint(currentPoint.x, currentPoint.y - 1, currentPoint.z - 1);

            if (pathpoint14 != null && !pathpoint14.visited && pathpoint14.distanceTo(targetPoint) < maxDistance)
            {
                pathOptions[i++] = pathpoint14;
            }
        }

        if (flag1 && flagDown)
        {
            PathPoint pathpoint15 = this.openPoint(currentPoint.x, currentPoint.y - 1, currentPoint.z + 1);

            if (pathpoint15 != null && !pathpoint15.visited && pathpoint15.distanceTo(targetPoint) < maxDistance)
            {
                pathOptions[i++] = pathpoint15;
            }
        }

        if (flag2 && flagDown)
        {
            PathPoint pathpoint16 = this.openPoint(currentPoint.x + 1, currentPoint.y - 1, currentPoint.z);

            if (pathpoint16 != null && !pathpoint16.visited && pathpoint16.distanceTo(targetPoint) < maxDistance)
            {
                pathOptions[i++] = pathpoint16;
            }
        }

        if (flag3 && flagDown)
        {
            PathPoint pathpoint17 = this.openPoint(currentPoint.x - 1, currentPoint.y - 1, currentPoint.z);

            if (pathpoint17 != null && !pathpoint17.visited && pathpoint17.distanceTo(targetPoint) < maxDistance)
            {
                pathOptions[i++] = pathpoint17;
            }
        }

        return i;
    }

    private int flyAboveFloor(final int x, final int y, final int z) {
        final IBlockAccess iBlockAccess = this.blockaccess;

        final AsyncBlockPosPool.AnotherPooledMutableBlockPos blockpos = AsyncBlockPosPool.retain();

        blockpos.setPos(x, y - 1, z);
        if (iBlockAccess.isAirBlock(blockpos)) {
            AsyncBlockPosPool.release(blockpos);
            return 0;
        }

        final double height;
        if (!this.entity.getPassengers().isEmpty() && this.entity.getPassengers().get(0) instanceof EntityLiving) {
            height = this.entity.height + this.entity.getPassengers().get(0).height;
        } else {
            height = this.entity.height;
        }

        final int heightShiftForSafetyCheck = Math.max((int) Math.floor(height), 1);
//        final AsyncBlockPosPool.AnotherPooledMutableBlockPos posAbove = AsyncBlockPosPool.retain(
//                x,
//                y + heightShiftForSafetyCheck,
//                z
//        );
        blockpos.setPos(x, y + heightShiftForSafetyCheck, z);

        if (iBlockAccess.isAirBlock(blockpos)) {
            AsyncBlockPosPool.release(blockpos);
            return Math.max((int) Math.floor(this.entity.height), 1);
        }

        AsyncBlockPosPool.release(blockpos);
        return 0;
    }

    @Nullable
    protected PathPoint openPoint(int x, int y, int z)
    {
        PathPoint pathpoint = null;
        PathNodeType pathnodetype = this.getPathNodeType(this.entity, x, y, z);
        float f = this.entity.getPathPriority(pathnodetype);

        if (f >= 0.0F)
        {
            pathpoint = super.openPoint(x, y, z);
            pathpoint.nodeType = pathnodetype;
            pathpoint.costMalus = Math.max(pathpoint.costMalus, f);

            if (pathnodetype == PathNodeType.WALKABLE)
            {
//                ++pathpoint.costMalus;
                pathpoint.costMalus += 1_000_000F;
            }
        }

        return pathnodetype != PathNodeType.OPEN && pathnodetype != PathNodeType.WALKABLE ? pathpoint : pathpoint;
    }

    private PathNodeType getPathNodeType(EntityLiving p_192558_1_, int p_192558_2_, int p_192558_3_, int p_192558_4_)
    {
//        return this.getPathNodeType(this.blockaccess, p_192558_2_, p_192558_3_, p_192558_4_, p_192558_1_, this.entitySizeX, this.entitySizeY, this.entitySizeZ, this.getCanOpenDoors(), this.getCanEnterDoors());
        final PathNodeType source = this.getPathNodeType(this.blockaccess, p_192558_2_, p_192558_3_, p_192558_4_, p_192558_1_, this.entitySizeX, this.entitySizeY, this.entitySizeZ, this.getCanOpenDoors(), this.getCanEnterDoors());
        if (source == PathNodeType.WALKABLE) {
            return PathNodeType.LAVA;
        }
        return source;
    }
}