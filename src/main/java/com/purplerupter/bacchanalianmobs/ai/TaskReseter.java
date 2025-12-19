package com.purplerupter.bacchanalianmobs.ai;

import com.purplerupter.bacchanalianmobs.Compat;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.ai.EntityAIAttackMelee;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAITasks;

import java.util.Set;

public class TaskReseter extends EntityAIBase {
    private final EntityLiving entity;
    private Class<? extends EntityAIBase>[] tasksToReset = null;
    private boolean resetAttackTask = false;
    private boolean resetNavigator = false;

    private static final String attackMeleeKeyword = "AttackMelee";
    /*
    Нелогичное название, но именно EntityAIRush реализует атаку в ближнем бою для существ из мода AbstractRPG
     */
    private static final String attackMeleeKeyword_AbstractRPG = "EntityAIRush";

    public TaskReseter(EntityLiving entity) {
        this.entity = entity;
    }

    private boolean condition() {
        return tasksToReset == null;
    }

    @Override
    public boolean shouldExecute() {
        return condition();
    }

    @Override
    public boolean shouldContinueExecuting() {
        return condition();
    }

    @Override
    public void resetTask() {
        resetRequiredTasks();
    }

    private void resetRequiredTasks() {
        if (this.tasksToReset == null)
            return;

        if (!resetRequiredTasks(this.entity.tasks.taskEntries, this.resetAttackTask, this.resetNavigator)) {
            resetRequiredTasks(this.entity.targetTasks.taskEntries, false, false);
        }
    }

    private boolean resetRequiredTasks(Set<EntityAITasks.EntityAITaskEntry> entries, boolean resetAttackTask, boolean resetNavigator) {
        for (EntityAITasks.EntityAITaskEntry entry : entries) {
            if (isRequiredClass(entry.action.getClass())) {
                entry.action.resetTask();
//                return true;

            } else if (resetAttackTask) {
                Class clazz = entry.action.getClass();

                if (EntityAIAttackMelee.class.isAssignableFrom(clazz)) {
                    entry.action.resetTask();
                } else if (clazz.getSimpleName().contains(attackMeleeKeyword)) {
                    entry.action.resetTask();

                } else if (clazz.getName().contains(Compat.abstractRPG_ClassPathKeyword) && clazz.getSimpleName().contains(attackMeleeKeyword_AbstractRPG)) {
                    entry.action.resetTask();
                }
            }
        }

        if (resetNavigator) {
            this.entity.getNavigator().clearPath();
        }

//        return false;
        return allTasksProcessed();
    }

    private boolean isRequiredClass(Class<?> clazz) {
        int index = 0;
        for (Class<? extends EntityAIBase> taskToReset : this.tasksToReset) {
            if (taskToReset == null) {
                index++;
                continue;
            }
//            if (taskToReset == clazz) {
            if (taskToReset.isAssignableFrom(clazz)) {
                this.tasksToReset[index] = null;
                return true;
            }
            index++;
        }

        return false;
    }

    private boolean allTasksProcessed() {
        for (Class<? extends EntityAIBase> task : this.tasksToReset) {
            if (task == null) {
                continue;
            } else {
                return false;
            }
        }

        this.tasksToReset = null;
        this.resetAttackTask = false;
        this.resetNavigator = false;
        return true;
    }


    public static void resetThisTasks(Class<? extends EntityAIBase> task, EntityLiving entity) {
        Class<? extends EntityAIBase>[] array = new Class[]{task};
        resetThisTasks(entity, array);
    }

    public static void resetThisTasks(EntityLiving entity, Class<? extends EntityAIBase>[] tasks) {
        resetThisTasks(entity, tasks, false, false);
    }

    public static void resetThisTasks(EntityLiving entity, Class<? extends EntityAIBase>[] tasks, boolean resetAttackTask, boolean resetNavigator) {
        for (EntityAITasks.EntityAITaskEntry entry : entity.tasks.taskEntries) {
            if (entry.action instanceof TaskReseter) {
                ((TaskReseter) entry.action).resetThisTasks_Local(tasks, resetAttackTask, resetNavigator);
                return;
            }
        }
    }

    public void resetThisTasks_Local(Class<? extends EntityAIBase>[] tasks, boolean resetAttackTask, boolean resetNavigator) {
        this.tasksToReset = tasks;
        this.resetAttackTask = resetAttackTask;
        this.resetNavigator = resetNavigator;
    }
}