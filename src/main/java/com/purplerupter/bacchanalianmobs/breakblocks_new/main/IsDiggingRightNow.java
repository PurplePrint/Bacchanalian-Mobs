package com.purplerupter.bacchanalianmobs.breakblocks_new.main;

import com.purplerupter.bacchanalianmobs.breakblocks.ai.EntityAIBlockBreaking;
import com.purplerupter.bacchanalianmobs.breakblocks_new.new2.SequencedDiggingAI;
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
            if (entry.action instanceof EntityAIBlockBreaking) {
                final EntityAIBlockBreaking diggingAI = (EntityAIBlockBreaking) entry.action;
                if (diggingAI.isDiggingRightNow()) {
                    return true;
                }
            }
        }

        return false;
    }
}