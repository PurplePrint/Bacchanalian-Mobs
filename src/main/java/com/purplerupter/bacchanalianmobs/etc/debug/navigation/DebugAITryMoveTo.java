package com.purplerupter.bacchanalianmobs.etc.debug.navigation;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAITasks;
import net.minecraft.pathfinding.PathNavigateGround;

public class DebugAITryMoveTo extends EntityAIBase {

    private final EntityLiving entityLiving;

    private static final int goalX = 10;
    private static final int goalZ = 10;
    private static final double speed = 1;

    public DebugAITryMoveTo(EntityLiving entityLiving) {
        this.entityLiving = entityLiving;
    }

    @Override
    public boolean shouldExecute() {
        return true;
    }

    @Override
    public void startExecuting() {
        tryMoveTo();
    }

    @Override
    public void updateTask() {
        if (entityLiving.ticksExisted % 10 == 0) {
            tryMoveTo();
        }
    }

    private void tryMoveTo() {
        entityLiving.getNavigator().tryMoveToXYZ(goalX, entityLiving.world.getHeight(goalX, goalZ), goalZ, speed);
    }

    @Override
    public boolean shouldContinueExecuting() {
        return !entityLiving.getNavigator().noPath();
    }


    public static void applyDebugNavigationAI(EntityLiving mob) {
        if (mob.getNavigator() instanceof PathNavigateGround) {
            for (EntityAITasks.EntityAITaskEntry taskEntry : mob.tasks.taskEntries) {
                if (taskEntry.action instanceof DebugAITryMoveTo) {
                    return;
                }
            }

            mob.tasks.addTask(0, new DebugAITryMoveTo(mob));
        }
    }
}