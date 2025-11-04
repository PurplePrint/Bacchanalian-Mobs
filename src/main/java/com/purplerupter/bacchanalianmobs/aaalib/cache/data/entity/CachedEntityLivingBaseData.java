package com.purplerupter.bacchanalianmobs.aaalib.cache.data.entity;

import com.purplerupter.bacchanalianmobs.aaalib.provider.entity.EntityLivingBaseDataProvider;
import com.purplerupter.bacchanalianmobs.aaalib.provider.entity.TargetEntityClass;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.UUID;

@TargetEntityClass(EntityLivingBase.class)
public class CachedEntityLivingBaseData extends CachedEntityData implements EntityLivingBaseDataProvider {

    float health;
    private final Object healthMonitor = new Object();
    @Override
    public float getHealth_Actual() {
        synchronized (this.healthMonitor) {
            return this.health;
        }
    }

    @Override
    public boolean healthChanged(final @Nonnull EntityLivingBase originalEntity) {
        return this.getHealth_Actual() != originalEntity.getHealth();
    }

    @Override
    public void updateHealth(final float newAmount) {
        synchronized (this.healthMonitor) {
            this.health = newAmount;
        }
    }

    @Nullable
    ItemStack mainHandStack;
    private final Object mainHandStackMonitor = new Object();
    @Override
    @Nullable
    public ItemStack getMainHandStack() {
        synchronized (this.mainHandStackMonitor) {
            return this.mainHandStack;
        }
    }

    @Nullable
    ItemStack offHandStack;
    private final Object offHandStackMonitor = new Object();
    @Override
    @Nullable
    public ItemStack getOffHandStack() {
        synchronized (this.offHandStackMonitor) {
            return this.offHandStack;
        }
    }

    public CachedEntityLivingBaseData(final EntityLivingBase entitySource) {
        super(entitySource);
    }

    // Restored from NBT
    // Only used for players
    public CachedEntityLivingBaseData(
            final String registryName, final String name, final UUID uuid,
            final double x, final double y, final double z,
            final int dimension, final String biomeName,
            final float health,
//            final boolean isPlayer,
            final Class<? extends Entity> entityClass,
            final @Nullable double[] aabbArray,
            final float eyeHeight
    ) {
        super(registryName, name, uuid, x, y, z, dimension, biomeName, entityClass, aabbArray, eyeHeight);

        this.health = health;

////        this.collisionBox = null;
//        this.collisionBox = this.getCollisionBoxFromSource(aabbArray);
//        this.parts = null;
    }
}