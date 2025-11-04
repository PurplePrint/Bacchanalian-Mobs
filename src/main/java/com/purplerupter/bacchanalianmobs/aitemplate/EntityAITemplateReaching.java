package com.purplerupter.bacchanalianmobs.aitemplate;

import com.purplerupter.bacchanalianmobs.reaching.ai.AdvancedReachingAI;
import net.minecraft.entity.EntityLiving;

public abstract class EntityAITemplateReaching extends EntityAITemplate {

    protected final AdvancedReachingAI reachingLauncher;

    public final AdvancedReachingAI getReachingLauncher() {
        return this.reachingLauncher;
    }

    public EntityAITemplateReaching(final EntityLiving entity, final AdvancedReachingAI reachingLauncher) {
        super(entity);
        this.reachingLauncher = reachingLauncher;
    }

}