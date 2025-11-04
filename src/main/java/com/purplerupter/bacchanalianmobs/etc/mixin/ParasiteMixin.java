package com.purplerupter.bacchanalianmobs.etc.mixin;

import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.purplerupter.bacchanalianmobs.etc.CommonConfig;
import net.minecraft.entity.EntityLivingBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({ EntityParasiteBase.class })
public abstract class ParasiteMixin
{
    @Unique
    private static final ThreadLocal<Float> ORIGINAL_MINI_DAMAGE;
    @Shadow(remap = false)
    protected float MiniDamage;

    @Inject(at = { @At("HEAD") }, method = { "attackEntityAsMobMinimum" }, cancellable = true, remap = false)
    public void bacchanalianmobs$HEAD_Inject$attackEntityAsMobMinimum(final EntityLivingBase target, final CallbackInfoReturnable<Boolean> ci) {
        final boolean iFramesPresent = target.hurtResistantTime > 0 && target.hurtResistantTime != target.maxHurtResistantTime;
        if (iFramesPresent) {
            if (CommonConfig.parasitesInvincibilityFrames == 2) {
                ParasiteMixin.ORIGINAL_MINI_DAMAGE.set(this.MiniDamage);
                this.MiniDamage *= 0.25f;
            }
            else if (CommonConfig.parasitesInvincibilityFrames == 1) {
                ci.setReturnValue(false);
            }
        }
    }

    @Inject(at = { @At("RETURN") }, method = { "attackEntityAsMobMinimum" }, cancellable = true, remap = false)
    public void bacchanalianmobs$RETURN_Inject$attackEntityAsMobMinimum(final EntityLivingBase target, final CallbackInfoReturnable<Boolean> ci) {
        if (ParasiteMixin.ORIGINAL_MINI_DAMAGE.get() >= 0.0f) {
            this.MiniDamage = ParasiteMixin.ORIGINAL_MINI_DAMAGE.get();
            ParasiteMixin.ORIGINAL_MINI_DAMAGE.set(-1.0f);
        }
    }

    static {
        ORIGINAL_MINI_DAMAGE = ThreadLocal.withInitial(() -> -1.0f);
    }
}