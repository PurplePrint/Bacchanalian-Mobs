package com.purplerupter.bacchanalianmobs.aaalib.provider.entity;

import com.purplerupter.bacchanalianmobs.aaalib.blockpos.AsyncBlockPosPool;
import com.purplerupter.bacchanalianmobs.aaalib.cache.data.entity.CachedEntityData;
import com.purplerupter.bacchanalianmobs.aaalib.debug.Crash;
import com.purplerupter.bacchanalianmobs.aaalib.provider.world.WorldDataProvider;
import com.purplerupter.bacchanalianmobs.etc.utils.srp.GetEvolutionPhase;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Function;

@TargetEntityClass(Entity.class)
public interface EntityDataProvider {

    static EntityDataProvider getProvider(final Entity entity) {
        if (entity == null) {
            throw new NullPointerException(Entity.class.getSimpleName() + " object is null");
        }

//        final Class<? extends Entity> targetClass = getEntityClassFromAnnotation_STATIC();
        final Class<? extends Entity> targetClass = Entity.class; // Хардкод, но иного выхода я не вижу (вижу, но это слишком геморрой)
//        if (!entity.getClass().isAssignableFrom(targetClass)) {
        if (!targetClass.isAssignableFrom(entity.getClass())) {
            throw new ClassCastException("Entity class: " + entity.getClass().getSimpleName()
                    + " is not assignable from the target class for this DataProvider: " + targetClass);
        }

        return (EntityDataProvider) entity;
    }

    static EntityDataProvider getProvider(final CachedEntityData entity) {
        if (entity == null) {
            throw new NullPointerException(CachedEntityData.class.getSimpleName() + " object is null");
        }

        final Class<? extends Entity> targetClass = Entity.class;
//        if (!entity.getClass().isAssignableFrom(targetClass)) {
        if (!targetClass.isAssignableFrom(entity.getEntityClass())) {
            throw new ClassCastException(CachedEntityData.class.getSimpleName() + " class: " + entity.getClass().getSimpleName()
                    + " is not assignable from the target class for this DataProvider: " + targetClass);
        }

        return (EntityDataProvider) entity;
    }

    default Class<? extends Entity> getEntityClassFromAnnotation() {
        /*
        Да, хардкод. Но иного выхода я не вижу. Вижу только - создать Entity объект в static, но это костыль и явный перебор
        (т.к. Entity - не просто объект, а часть игры, требует доступа к World)
         */
        return Entity.class;
    }


    default boolean isEntitySuitable(final Entity entity) {
        return isEntitySuitable(entity, this);
    }

    static boolean isEntitySuitable(final Entity entity, final EntityDataProvider provider) {
        final TargetEntityClass annotation = provider.getClass().getAnnotation(TargetEntityClass.class);
        if (annotation == null) {
            throw new RuntimeException("Annotation " + TargetEntityClass.class.getSimpleName() + " is null for this " + EntityDataProvider.class.getSimpleName() + ": " + provider.toString());
        }
        if (annotation == null) {
            Crash.crashGame();
        }
        final Class<? extends Entity> requiredClass = annotation.value();
        return isEntitySuitable(entity, requiredClass);
    }

    static boolean isEntitySuitable(final Entity entity, final Class<? extends Entity> requiredClass) {
        return requiredClass.isAssignableFrom(entity.getClass());
    }


    boolean isCache();


    String getCustomName();

    String getRegistryName();

    Class<? extends Entity> getEntityClass();
//    Class<? extends EntityLivingBase> getEntityClass();

    int getEntityID();

    UUID getUUID();

//    long getTBUK(); // TODO Time-Based Unique Key

//    int getPUK(); // TODO Persistent Unique Key

    NBTTagCompound getEntityData_Actual();

    <T> T readFromEntityNBT(final Function<NBTTagCompound, T> function);

    void writeEntityNBT(final Consumer<NBTTagCompound> consumer);

    void updateEntityData(final NBTTagCompound newEntityData);

    World getWorld_Actual();

    WorldDataProvider getWorldDataProvider();

    int getDimensionID();

    double getPosXExact();

    double getPosYExact();

    double getPosZExact();

    boolean positionChanged(final @Nonnull Entity originalEntity);

    default int getPosX() {
        return (int) this.getPosXExact();
    }

    default int getPosY() {
        return (int) this.getPosYExact();
    }

    default int getPosZ() {
        return (int) this.getPosZExact();
    }

    default Vec3d getEntityPosition() {
        return new Vec3d(this.getPosXExact(), this.getPosYExact(), this.getPosZExact());
    }

    default int getChunkCoordX() {
        return getPosX() >> 4;
    }

    default int getChunkCoordZ() {
        return getPosZ() >> 4;
    }

    /**
     * getEntityBoundingBox()
     */
    AxisAlignedBB getHitBox();

    float getHeight();

    float getWidth();

    float getEyeHeight_Actual();

    float getStepHeight();

    int getMaxFallHeight();

    @Nullable
//    CachedEntityBaseData[] getParts();
//    EntityDataProvider[] getParts();
    CachedEntityData[] getParts_Actual();

    boolean isOutsideBorder_Actual();

    default byte getEvolutionPhase() {
//        if (BacchanalianMobs.srParasitesIntegration) {
//            return GetEvolutionPhase.getCurrentPhase(this.getWorld_Actual());
//
//        } else {
////            return Constants.SRP_LOWEST_EVOLUTION_PHASE;
//            return Compat.fallbackSrpEvoPhase();
//        }
        return GetEvolutionPhase.getCurrentPhase(this.getWorld_Actual());
    }

    default String getBiomeName() {
        final AsyncBlockPosPool.AnotherPooledMutableBlockPos mutableBlockPos = AsyncBlockPosPool.retain(this);
        final Biome biome = this.getWorld_Actual().getBiome(mutableBlockPos);
        AsyncBlockPosPool.release(mutableBlockPos);

        return biome.getRegistryName().toString();
    }

    long getTBUK();

    boolean isInWater();

    boolean onGround();
}