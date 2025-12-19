package com.purplerupter.bacchanalianmobs.breakblocks_new.main;

import com.purplerupter.bacchanalianmobs.breakblocks.ai.EntityAIDigging;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.ai.EntityAITasks;

public class IsDiggingRightNow {
    public static boolean isDiggingRightNow(final EntityLiving mob) {
//        for (final EntityAITasks.EntityAITaskEntry entry : mob.tasks.taskEntries) {
//            if (entry.action instanceof SequencedDiggingAI) {
//                final SequencedDiggingAI diggingAI = (SequencedDiggingAI) entry.action;
//                if (diggingAI.isDiggingRightNow()) {
//                    return true;
//                }
//            }
//        }

        for (final EntityAITasks.EntityAITaskEntry entry : mob.tasks.taskEntries) {
            if (entry.action instanceof EntityAIDigging) {
                final EntityAIDigging diggingAI = (EntityAIDigging) entry.action;
                if (diggingAI.isDiggingRightNow()) {
                    return true;
                }
            }
        }

        return false;
    }
}