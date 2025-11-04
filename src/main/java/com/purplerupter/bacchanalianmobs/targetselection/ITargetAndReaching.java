package com.purplerupter.bacchanalianmobs.targetselection;

import com.purplerupter.bacchanalianmobs.reaching.ai.AdvancedReachingAI;
import net.minecraft.entity.EntityLivingBase;

import javax.annotation.Nullable;

public interface ITargetAndReaching {
    void setTargetManager(final AdvancedTargetSelectionAI targetManager);

    void setReachingLauncher(final AdvancedReachingAI reachingLauncher);

    @Nullable
    EntityLivingBase getAttackTarget_Shadow();

    void setShadowTarget(final EntityLivingBase target);

    AdvancedReachingAI getReachingLauncher();

    AdvancedTargetSelectionAI getTargetManager();
}