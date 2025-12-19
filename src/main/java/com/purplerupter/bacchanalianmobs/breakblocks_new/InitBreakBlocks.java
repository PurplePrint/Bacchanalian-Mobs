package com.purplerupter.bacchanalianmobs.breakblocks_new;

import com.purplerupter.bacchanalianmobs.breakblocks.ai.EntityAIDigging;
import com.purplerupter.bacchanalianmobs.etc.datastorage.CustomMobBreaking;
import com.purplerupter.bacchanalianmobs.reaching.ai.AdvancedReachingAI;
import net.minecraft.entity.EntityLiving;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;

public class InitBreakBlocks {
    public static void initBreakBlocks(final EntityLiving mob, final CustomMobBreaking breaking, final AdvancedReachingAI launcher) {
        if (launcher != null) {
////            final NewDiggingAI diggingAI = new NewDiggingAI(mob, breaking, true, launcher); // TODO async mode check
//            final SequencedDiggingAI diggingAI = new SequencedDiggingAI(
//                    mob,
//                    BacchanalianMobs.getExecutor(), true, // TODO async mode as config option
//                    launcher, breaking
//            );
//            mob.tasks.addTask(diggingAI.getTaskPriority(), diggingAI);

            final EntityAIDigging diggingAI = new EntityAIDigging(mob, launcher, breaking);
            mob.tasks.addTask(diggingAI.getTaskPriority(), diggingAI);

        } else {
            if (debug) { System.out.println(AdvancedReachingAI.class.getSimpleName() + " is null, " +
                    "the major features of the 'Break Blocks' will not be available. " +
                    "Entity: " + mob); }
        }
    }
}