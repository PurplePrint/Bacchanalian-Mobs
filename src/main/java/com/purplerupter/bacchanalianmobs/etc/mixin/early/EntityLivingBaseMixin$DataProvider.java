package com.purplerupter.bacchanalianmobs.etc.mixin.early;

import com.purplerupter.bacchanalianmobs.aaalib.provider.entity.EntityLivingBaseDataProvider;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

@Mixin(value = EntityLivingBase.class, priority = 2000)
public abstract class EntityLivingBaseMixin$DataProvider extends EntityMixin$DataProvider implements EntityLivingBaseDataProvider {

    private EntityLivingBase getEntityObj() {
        if (this == null) {
            throw new NullPointerException(EntityLivingBaseMixin$DataProvider.class.getSimpleName() + " is null!");
        }
        if (!( getObj() instanceof EntityLivingBase )) {
            throw new ClassCastException(getObj().getClass().getSimpleName() + " is not instance of " + EntityLivingBase.class.getSimpleName() + "!");
        }
        return ((EntityLivingBase) getObj());
    }

    private Object getObj() {
        return ((Object) this);
    }


    @Override
    public float getHealth_Actual() {
        return getEntityObj().getHealth();
    }

    @Nullable
    @Override
    public ItemStack getMainHandStack() {
        return getEntityObj().getHeldItemMainhand();
    }

    @Nullable
    @Override
    public ItemStack getOffHandStack() {
        return getEntityObj().getHeldItemOffhand();
    }

    @Override
    public boolean healthChanged(final @Nonnull EntityLivingBase originalEntity) {
        return false;
    }

    @Override
    public void updateHealth(final float newAmount) {
        return;
    }
}