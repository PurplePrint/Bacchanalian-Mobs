package com.purplerupter.bacchanalianmobs.targetselection;

import com.purplerupter.bacchanalianmobs.reaching.ai.AdvancedReachingAI;
import com.purplerupter.bacchanalianmobs.reaching.main.IReachingMethod;
import net.minecraft.entity.EntityLivingBase;

import javax.annotation.Nullable;

public interface ITargetAndReaching {
    void setTargetManager(final AdvancedTargetSelectionAI targetManager);
    AdvancedTargetSelectionAI getTargetManager();


    @Nullable
    EntityLivingBase getAttackTarget_Shadow();

    void setShadowTarget(final EntityLivingBase target);


    void setReachingLauncher(final AdvancedReachingAI reachingLauncher);
    AdvancedReachingAI getReachingLauncher();

    default void linkReachingMethodToLauncher(final IReachingMethod method) {
        this.getReachingLauncher().addReachingMethod(method);
    }
}