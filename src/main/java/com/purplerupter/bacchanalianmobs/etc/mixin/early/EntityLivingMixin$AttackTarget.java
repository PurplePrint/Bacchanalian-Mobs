package com.purplerupter.bacchanalianmobs.etc.mixin.early;

import com.purplerupter.bacchanalianmobs.reaching.ai.AdvancedReachingAI;
import com.purplerupter.bacchanalianmobs.targetselection.AdvancedTargetSelectionAI;
import com.purplerupter.bacchanalianmobs.targetselection.ITargetAndReaching;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import javax.annotation.Nullable;

@Mixin(EntityLiving.class)
public class EntityLivingMixin$AttackTarget implements ITargetAndReaching {

    @Unique
    private AdvancedTargetSelectionAI targetManager;

    public AdvancedTargetSelectionAI getTargetManager() {
        return this.targetManager;
    }

    @Unique
    public void setTargetManager(final AdvancedTargetSelectionAI targetManager) {
        this.targetManager = targetManager;

//        if (this.targetManager != null) {
//            this.reachingLauncher = this.targetManager.getReachingLauncher();
//        } else {
//            this.reachingLauncher = null;
//        }
    }

    @Unique
    private AdvancedReachingAI reachingLauncher;

    public AdvancedReachingAI getReachingLauncher() {
        return this.reachingLauncher;
    }

    @Override
    public void setReachingLauncher(final AdvancedReachingAI reachingLauncher) {
        this.reachingLauncher = reachingLauncher;
    }

    @Unique
    @Nullable
    public EntityLivingBase getAttackTarget_Shadow() {
        if (this.targetManager == null) {
            return null;
        }

        return this.targetManager.getShadowTarget();
    }

    @Override
    public void setShadowTarget(final EntityLivingBase target) {
        if (this.targetManager == null) {
            return;
        }

        this.targetManager.setShadowTarget(target);
    }

}