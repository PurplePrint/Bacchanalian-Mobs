package com.purplerupter.bacchanalianmobs.aaa;

import com.purplerupter.bacchanalianmobs.reaching.ai.AdvancedReachingAI;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAITasks;
import net.minecraft.entity.ai.EntityAIZombieAttack;

public class TestAI extends EntityAIBase {

    public boolean enabled = true;
    private final EntityLiving entity;

    public TestAI(EntityLiving entity) {
        this.entity = entity;
    }

    @Override
    public boolean shouldExecute() {
        return enabled;
    }

    @Override
    public boolean shouldContinueExecuting() {
        return enabled;
    }

    @Override
    public void resetTask() {
        // TODO test
        entity.getNavigator().clearPath();
        for (EntityAITasks.EntityAITaskEntry entry : entity.tasks.taskEntries) {
            if (entry.action instanceof TestAI) {
                continue;
            }
//            if (entry.using) {
//            if (true) {
            if (entry.action instanceof AdvancedReachingAI) {
                System.out.println(entry.action.getClass().getSimpleName());
                entry.action.resetTask();
            }
        }
//        for (EntityAITasks.EntityAITaskEntry entry : entity.targetTasks.taskEntries) {
//            if (entry.action instanceof TestAI) {
//                continue;
//            }
//            if (entry.using) {
////            if (true) {
//                System.out.println(entry.action.getClass().getSimpleName());
//                entry.action.resetTask();
//            }
//        }
    }

    public static void disable(EntityLiving entity) {
        // TODO test
        if (true) {
            return;
        }

        for (EntityAITasks.EntityAITaskEntry entry : entity.tasks.taskEntries) {
            if (entry.action instanceof TestAI) {
                ((TestAI) entry.action).disableLocal();
                return;
            }
        }
    }

    public void disableLocal() {
        this.enabled = false;
    }
}