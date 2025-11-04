package com.purplerupter.bacchanalianmobs.targetselection;

import com.purplerupter.bacchanalianmobs.reaching.ai.AdvancedReachingAI;
import net.minecraft.entity.EntityLiving;

public class InitTargetSelectionTask {
    public static void initTargetSelectionTask(final EntityLiving entity, final AdvancedReachingAI reachingLauncher) {
        final AdvancedTargetSelectionAI targetManager = new AdvancedTargetSelectionAI(entity, reachingLauncher);
        entity.targetTasks.addTask(targetManager.getTaskPriority(), targetManager);
        ((ITargetAndReaching) entity).setTargetManager(targetManager);
    }
}