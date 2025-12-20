package com.purplerupter.bacchanalianmobs.innovationai.pathfinding.util;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.common.util.INBTSerializable;

/**
 * Внешний объект, используемый для сериализации Продвинутого Навигатора.
 * Необходимая мера, поскольку архитектура ванильного Minecraft разделяет
 * создание навигатора и сериализацию entity в разные методы, и нужно хранить данные между ними.
 */
public interface INavigatorSerializer extends INBTSerializable<NBTTagCompound> {
    /**
     * Новый метод, потому что использование уже существующего 'INBTSerializable#serializeNBT()' будет сбивать с толку.
     * Этот класс работает немного по-другому, более сложному, принципу.
     */
    NBTTagCompound getSavedNBT();

    /**
     * Сохранить ссылку на объект навигатора, чтобы, в методе 'Entity#readEntityFromNBT()',
     * когда будет вызван 'deserializeNBT()' для этого объекта,
     * обратиться к навигатору и передать NBT для заполнения.
     */

    void setNavigator(IAdvancedNavigator navigator);

    IAdvancedNavigator getNavigator();

    @Override
    default void deserializeNBT(NBTTagCompound nbt) {
        this.getNavigator().deserializeNBT(nbt);
    }
}