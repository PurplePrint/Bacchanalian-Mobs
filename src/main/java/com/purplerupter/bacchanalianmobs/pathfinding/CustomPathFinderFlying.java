package com.purplerupter.bacchanalianmobs.pathfinding;

import com.purplerupter.bacchanalianmobs.aaalib.blockpos.AsyncBlockPosPool;
import net.minecraft.entity.EntityLiving;
import net.minecraft.pathfinding.Path;
import net.minecraft.pathfinding.PathFinder;
import net.minecraft.pathfinding.PathPoint;

import javax.annotation.Nullable;

public class CustomPathFinderFlying extends PathFinder {

    protected final CustomFlyingNodeProcessor actualNodeProcessor;
    protected final EntityLiving entity;

    public CustomPathFinderFlying(final CustomFlyingNodeProcessor processor, final EntityLiving entity) {
        super(processor);
        this.actualNodeProcessor = processor;
        this.entity = entity;
    }

    protected final CustomFlyingNodeProcessor getActualNodeProcessor() {
        return this.actualNodeProcessor;
    }

    @Override
    @Nullable
    public Path findPath(PathPoint pathFrom, PathPoint pathTo, float maxDistance)
    {
        pathFrom.totalPathDistance = 0.0F;
        pathFrom.distanceToNext = pathFrom.distanceManhattan(pathTo);
        pathFrom.distanceToTarget = pathFrom.distanceToNext;
        this.path.clearPath();
        this.closedSet.clear();
        this.path.addPoint(pathFrom);
        PathPoint pathpoint = pathFrom;
        int i = 0;

        while (!this.path.isPathEmpty())
        {
            ++i;

            if (i >= 200)
            {
                break;
            }

            PathPoint pathpoint1 = this.path.dequeue();

            if (pathpoint1.equals(pathTo))
            {
                pathpoint = pathTo;
                break;
            }

            if (pathpoint1.distanceManhattan(pathTo) < pathpoint.distanceManhattan(pathTo))
            {
                pathpoint = pathpoint1;
            }

            pathpoint1.visited = true;
//            int j = this.nodeProcessor.findPathOptions(this.pathOptions, pathpoint1, pathTo, maxDistance);
            int j = this.getActualNodeProcessor().findPathOptions(this.pathOptions, pathpoint1, pathTo, maxDistance);

            for (int k = 0; k < j; ++k)
            {
                PathPoint pathpoint2 = this.pathOptions[k];
                float f = pathpoint1.distanceManhattan(pathpoint2);
                pathpoint2.distanceFromOrigin = pathpoint1.distanceFromOrigin + f;
                pathpoint2.cost = f + pathpoint2.costMalus;
                AsyncBlockPosPool.AnotherPooledMutableBlockPos blockpos = AsyncBlockPosPool.retain();
                blockpos.setPos(pathpoint2.x, pathpoint2.y - 1, pathpoint2.z);
                if (this.entity.world.getBlockState(blockpos).getMaterial().blocksMovement()) {
                    pathpoint2.cost += 5;
                }
                float f1 = pathpoint1.totalPathDistance + pathpoint2.cost;

                AsyncBlockPosPool.release(blockpos);

                if (pathpoint2.distanceFromOrigin < maxDistance && (!pathpoint2.isAssigned() || f1 < pathpoint2.totalPathDistance))
                {
                    pathpoint2.previous = pathpoint1;
                    pathpoint2.totalPathDistance = f1;
                    pathpoint2.distanceToNext = pathpoint2.distanceManhattan(pathTo) + pathpoint2.costMalus;

                    if (pathpoint2.isAssigned())
                    {
                        this.path.changeDistance(pathpoint2, pathpoint2.totalPathDistance + pathpoint2.distanceToNext);
                    }
                    else
                    {
                        pathpoint2.distanceToTarget = pathpoint2.totalPathDistance + pathpoint2.distanceToNext;
                        this.path.addPoint(pathpoint2);
                    }
                }
            }
        }

        if (pathpoint == pathFrom)
        {
            return null;
        }
        else
        {
            Path path = this.createPath(pathFrom, pathpoint);
            return path;
        }
    }
}