package com.purplerupter.bacchanalianmobs.aaalib.provider.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;

import java.util.Collection;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;

@TargetEntityClass(EntityPlayer.class)
public interface EntityPlayerDataProvider extends EntityLivingBaseDataProvider {

    static EntityPlayerDataProvider getProvider(final EntityPlayer entity) {
        if (entity == null) {
            throw new NullPointerException(Entity.class.getSimpleName() + " object is null");
        }

        final Class<? extends Entity> targetClass = EntityPlayer.class;
//        if (!entity.getClass().isAssignableFrom(targetClass)) {
        if (!targetClass.isAssignableFrom(entity.getClass())) {
            throw new ClassCastException("Entity class: " + entity.getClass().getSimpleName()
                    + " is not assignable from the target class for this DataProvider: " + targetClass);
        }

        return (EntityPlayerDataProvider) entity;
    }


    NBTTagCompound getPersistentNBT();

    <T> T readFromPersistentNBT(final Function<NBTTagCompound, T> function);

//    boolean hasKeyInPersistentNBT(final Consumer<NBTTagCompound> consumer);
    boolean hasKeyInPersistentNBT(final Function<NBTTagCompound, Boolean> function);

    void writePersistentNBT(final Consumer<NBTTagCompound> consumer);

    void updatePersistentData(final NBTTagCompound persistent);

//    @Deprecated
//    @Override
//    NBTTagCompound getEntityData_Actual();
//
//    @Deprecated
//    @Override
//    <T> T readFromEntityNBT(final Function<NBTTagCompound, T> function);

    Collection<String> getGameStages();
}