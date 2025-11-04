package com.purplerupter.bacchanalianmobs.breakblocks_new;

import com.purplerupter.bacchanalianmobs.BacchanalianMobs;
import com.purplerupter.bacchanalianmobs.breakblocks.ai.EntityAIBlockBreaking;
import com.purplerupter.bacchanalianmobs.breakblocks_new.new2.SequencedDiggingAI;
import com.purplerupter.bacchanalianmobs.etc.datastorage.CustomMobBreaking;
import com.purplerupter.bacchanalianmobs.reaching.ai.AdvancedReachingAI;
import net.minecraft.entity.EntityLiving;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;

public class InitBreakBlocks {
    public static void initBreakBlocks(final EntityLiving mob, final CustomMobBreaking breaking, final AdvancedReachingAI launcher) {
//        // TODO remove debug
//        if (true) {
//            return;
//        }

        // TODO remove debug
        if (true) {
            final EntityAIBlockBreaking forgelinAI = new EntityAIBlockBreaking(mob, launcher, breaking);
//            mob.tasks.addTask(1, forgelinAI);
            mob.tasks.addTask(0, forgelinAI); // TODO приоритет '1' не работает вместе с ИИ задачами Reaching
            return;
        }

        if (launcher != null) {
//            final NewDiggingAI diggingAI = new NewDiggingAI(mob, breaking, true, launcher); // TODO async mode check
            final SequencedDiggingAI diggingAI = new SequencedDiggingAI(
                    mob,
                    BacchanalianMobs.getExecutor(), true, // TODO async mode as config option
                    launcher, breaking
            );
            mob.tasks.addTask(diggingAI.getTaskPriority(), diggingAI);

        } else {
            if (debug) { System.out.println(AdvancedReachingAI.class.getSimpleName() + " is null, " +
                    "the major features of the 'Break Blocks' will not be available. " +
                    "Entity: " + mob); }
        }
    }
}