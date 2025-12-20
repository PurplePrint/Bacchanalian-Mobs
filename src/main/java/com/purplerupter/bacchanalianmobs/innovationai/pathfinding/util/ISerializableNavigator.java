package com.purplerupter.bacchanalianmobs.innovationai.pathfinding.util;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraftforge.common.util.INBTSerializable;

/**
 * Навигатор PathNavigate, поддерживающий сериализацию в NBT вместе с entity
 */
public interface ISerializableNavigator extends INBTSerializable<NBTTagCompound> {

    void onDimensionChange(World newDimension);
}