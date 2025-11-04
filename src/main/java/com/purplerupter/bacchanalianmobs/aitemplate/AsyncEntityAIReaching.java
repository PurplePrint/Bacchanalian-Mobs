package com.purplerupter.bacchanalianmobs.aitemplate;

import com.purplerupter.bacchanalianmobs.reaching.ai.AdvancedReachingAI;
import net.minecraft.entity.EntityLiving;

public abstract class AsyncEntityAIReaching extends AsyncEntityAI {

    protected final AdvancedReachingAI reachingLauncher;

    public final AdvancedReachingAI getReachingLauncher() {
        return this.reachingLauncher;
    }

    public AsyncEntityAIReaching(final EntityLiving entity, final boolean asyncMode, final AdvancedReachingAI reachingLauncher) {
        super(entity, asyncMode);
        this.reachingLauncher = reachingLauncher;
    }

}