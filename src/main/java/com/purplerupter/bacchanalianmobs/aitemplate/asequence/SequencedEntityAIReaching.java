package com.purplerupter.bacchanalianmobs.aitemplate.asequence;

import com.purplerupter.bacchanalianmobs.aaalib.exec.IAsyncExecutor;
import com.purplerupter.bacchanalianmobs.reaching.ai.AdvancedReachingAI;
import net.minecraft.entity.EntityLiving;

public abstract class SequencedEntityAIReaching extends SequencedEntityAI {

    protected final AdvancedReachingAI reachingLauncher;

    public SequencedEntityAIReaching(
            final EntityLiving entity, final IAsyncExecutor executor, final boolean asyncMode,
            final AdvancedReachingAI reachingLauncher
    ) {
        super(entity, executor, asyncMode);
        this.reachingLauncher = reachingLauncher;
    }
}