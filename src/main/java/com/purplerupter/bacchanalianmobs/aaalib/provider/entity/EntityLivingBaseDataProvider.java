package com.purplerupter.bacchanalianmobs.aaalib.provider.entity;

import com.google.common.collect.Lists;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Enchantments;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.List;

@TargetEntityClass(EntityLivingBase.class)
public interface EntityLivingBaseDataProvider extends EntityDataProvider {

    static EntityLivingBaseDataProvider getProvider(final EntityLivingBase entity) {
//        if (entity == null) {
//            throw new NullPointerException(Entity.class.getSimpleName() + " object is null");
//        }
//
//        final Class<? extends Entity> targetClass = EntityLivingBase.class;
////        if (!entity.getClass().isAssignableFrom(targetClass)) {
//        if (!targetClass.isAssignableFrom(entity.getClass())) {
//            throw new ClassCastException("Entity class: " + entity.getClass().getSimpleName()
//                    + " is not assignable from the target class for this DataProvider: " + targetClass);
//        }

        return (EntityLivingBaseDataProvider) entity;
    }

    @Override
    default Class<? extends Entity> getEntityClassFromAnnotation() {
        // Fuck OOP in Java
        return EntityLivingBase.class;
    }


    float getHealth_Actual();

    @Nullable
    ItemStack getMainHandStack();

    @Nullable
    ItemStack getOffHandStack();

    boolean healthChanged(final @Nonnull EntityLivingBase originalEntity);

    void updateHealth(final float newAmount);

//    default int raidNumberForTargetPlayer() {
//        return 0;
//    }

    @Deprecated
    default EntityPlayerDataProvider getTargetPlayer() {
        if (EntityPlayerDataProvider.class.isAssignableFrom(this.getClass())) {
            return null;
        } else {
            // TODO
            return null;
        }
    }


    default ItemStack getItemStackFromSlot(EntityEquipmentSlot slotIn) {
        return null;
    }


    default int getEfficiencyModifier() {
        return getMaxEnchantmentLevel(Enchantments.EFFICIENCY);
    }

    default int getMaxEnchantmentLevel(Enchantment enchantment) {
//        Iterable<ItemStack> iterable = enchantment.getEntityEquipment(p_185284_1_);
        Iterable<ItemStack> iterable = this.getEntityEquipment(enchantment);

        if (iterable == null) {
            return 0;

        } else {
            int i = 0;

            for (ItemStack itemstack : iterable) {
                int j = getEnchantmentLevel(enchantment, itemstack);

                if (j > i) {
                    i = j;
                }
            }

            return i;
        }
    }

    default List<ItemStack> getEntityEquipment(Enchantment enchantment) {
        List<ItemStack> list = Lists.<ItemStack>newArrayList();

        for (EntityEquipmentSlot entityequipmentslot : enchantment.applicableEquipmentTypes)
        {
            ItemStack itemstack = this.getItemStackFromSlot(entityequipmentslot);

            if (!itemstack.isEmpty())
            {
                list.add(itemstack);
            }
        }

        return list;
    }

    default int getEnchantmentLevel(Enchantment enchID, ItemStack stack)
    {
        if (stack.isEmpty()) {
            return 0;

        } else {
            NBTTagList nbttaglist = stack.getEnchantmentTagList();

            for (int i = 0; i < nbttaglist.tagCount(); ++i) {
                NBTTagCompound nbttagcompound = nbttaglist.getCompoundTagAt(i);
                Enchantment enchantment = Enchantment.getEnchantmentByID(nbttagcompound.getShort("id"));
                int lvl = nbttagcompound.getShort("lvl");

                if (enchantment == enchID) {
                    return lvl;
                }
            }

            return 0;
        }
    }
}