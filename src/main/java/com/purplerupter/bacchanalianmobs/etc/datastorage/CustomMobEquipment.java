package com.purplerupter.bacchanalianmobs.etc.datastorage;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import org.apache.commons.lang3.tuple.Pair;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class CustomMobEquipment {
    public ItemStack helmet;
    public ItemStack chestplate;
    public ItemStack leggings;
    public ItemStack feet;
    public ItemStack mainHand;
    public ItemStack offHand;

    public CustomMobEquipment(ItemStack helmet, ItemStack chestplate, ItemStack leggings, ItemStack feet,
                              ItemStack mainHand, ItemStack offHand
    ) {
        this.helmet = helmet;
        this.chestplate = chestplate;
        this.leggings = leggings;
        this.feet = feet;
        this.mainHand = mainHand;
        this.offHand = offHand;
    }

//    public static CustomMobEquipment readFromNBT(NBTTagCompound tag) {
    public static List< Pair<String, String> > readFromNBT(NBTTagCompound tag) {
        if (!tag.hasKey("Appointments")) {
            return null;
        }

        List< Pair<String, String> > appointments = new ArrayList<>();
        for (String appointmentName : tag.getCompoundTag("Appointments").getKeySet()) {
            Pair<String, String> element = Pair.of(
                    appointmentName,
                    tag.getCompoundTag("Appointments").getString(appointmentName)
            );
            appointments.add(element);
        }
        return appointments;
    }

    public static CustomMobEquipment processPrefer(CustomMobEquipment raidConfig, CustomMobEquipment naturalConfig, boolean preferRaid) {
        CustomMobEquipment alpha;
        CustomMobEquipment beta;
        if (preferRaid) {
            alpha = raidConfig;
            beta = naturalConfig;
        } else {
            alpha = naturalConfig;
            beta = raidConfig;
        }

        alpha.helmet = processSlot(alpha.helmet, beta.helmet);
        alpha.chestplate = processSlot(alpha.chestplate, beta.chestplate);
        alpha.leggings = processSlot(alpha.leggings, beta.leggings);
        alpha.feet = processSlot(alpha.feet, beta.feet);
        alpha.mainHand = processSlot(alpha.mainHand, beta.mainHand);
        alpha.offHand = processSlot(alpha.offHand, beta.offHand);

        return alpha;
    }

    private static ItemStack processSlot(ItemStack alpha, ItemStack beta) {
        if (alpha == null && beta != null) {
            return beta;
        }

        return alpha;
    }

    @Override
    public String toString() {
        String result = "";
        for (final ItemStack stack : Arrays.asList(mainHand, offHand, helmet, chestplate, leggings, feet)) {
            result = result + stringOrNull(stack) + "; ";
        }
        return result;
    }

    private static String stringOrNull(final ItemStack stack) {
        if (stack == null) {
            return "NULL";
        } else {
            return stack.toString();
        }
    }

}
