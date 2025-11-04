package com.purplerupter.bacchanalianmobs.pathfinding.old.ladder;

import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.pathfinding.Path;
import net.minecraft.pathfinding.PathPoint;

public class EntityAIClimbLadder extends EntityAIBase {

    public static final int TASK_PRIORITY = 4;

    private final EntityLiving mob;
    private Path path;

    public EntityAIClimbLadder(EntityLiving mob) {
        this.mob = mob;
        this.setMutexBits(TASK_PRIORITY);
    }

    @Override
    public boolean shouldExecute() {
        if (!this.mob.getNavigator().noPath()) {
            this.path = this.mob.getNavigator().getPath();
            return this.path != null && this.mob.isOnLadder();
        }

        return false;
    }

    @Override
    public void updateTask() {
        int i = this.path.getCurrentPathIndex();
        if (i + 1 < this.path.getCurrentPathLength()) {

            int y = this.path.getPathPointFromIndex(i).y;
            PathPoint current = this.path.getPathPointFromIndex(i);
            PathPoint pointNext = this.path.getPathPointFromIndex(i + 1);
            IBlockState down = this.mob.world.getBlockState(this.mob.getPosition().down());

//            if ( pointNext.y < y ||
            if ( pointNext.y < current.y ||
                    (pointNext.y == y && !down.getBlock().isLadder(down, this.mob.world, this.mob.getPosition().down(), this.mob)) ) {
                this.mob.motionY = -0.15;
            } else {
                this.mob.motionY = 0.15;
            }

        }
    }
}
