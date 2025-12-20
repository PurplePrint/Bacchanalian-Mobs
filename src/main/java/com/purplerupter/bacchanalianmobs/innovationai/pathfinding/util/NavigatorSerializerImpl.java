package com.purplerupter.bacchanalianmobs.innovationai.pathfinding.util;

import net.minecraft.nbt.NBTTagCompound;

public class NavigatorSerializerImpl implements INavigatorSerializer {

    private NBTTagCompound nbt;
    private IAdvancedNavigator navigator;

    /**
     * Используется другой метод (потому что принцип работы слегка отличается от обычного INBTSerializable)
     */
    @Override
    @Deprecated
    public NBTTagCompound serializeNBT() {
        return null;
    }

    @Override
    public NBTTagCompound getSavedNBT() {
        return this.nbt;
    }

    @Override
    public void setNavigator(IAdvancedNavigator navigator) {
        this.navigator = navigator;
    }

    @Override
    public IAdvancedNavigator getNavigator() {
        return this.navigator;
    }
}