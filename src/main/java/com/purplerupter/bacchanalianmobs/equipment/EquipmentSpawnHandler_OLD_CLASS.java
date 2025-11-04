package com.purplerupter.bacchanalianmobs.equipment;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.purplerupter.bacchanalianmobs.aaalib.cache.data.entity.CachedPlayerData;
import com.purplerupter.bacchanalianmobs.etc.datastorage.CustomMobEquipment;
import com.purplerupter.bacchanalianmobs.aaalib.config.util.EnumConfigType;
import com.purplerupter.bacchanalianmobs.aaalib.config.util.FakeConfigObjects;
import net.minecraft.entity.EntityLiving;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import org.apache.commons.lang3.tuple.Pair;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;
import static com.purplerupter.bacchanalianmobs.equipment.EquipmentConfigHandler_OLD_CLASS.*;
import static com.purplerupter.bacchanalianmobs.equipment.EquipmentConfigHandler_OLD_CLASS.getItemStackFromItemGroup;
import static com.purplerupter.bacchanalianmobs.aaalib.config.util.EmptyConfigChecker.isEmptyConfig;

public class EquipmentSpawnHandler_OLD_CLASS {

    private static final String EQUIPMENT_SET_TAG = "EquipmentSet";

    private static final String MAIN_HAND = "MAIN_HAND";
    private static final String OFF_HAND = "OFF_HAND";
    private static final String HEAD = "HEAD";
    private static final String CHEST = "CHEST";
    private static final String LEGS = "LEGS";
    private static final String FEET = "FEET";

    private static boolean emptySlots = true;
    private static boolean mainHandProcessed = false;
    private static boolean offHandProcessed = false;
    private static boolean headProcessed = false;
    private static boolean chestProcessed = false;
    private static boolean legsProcessed = false;
    private static boolean feetProcessed = false;
    private static ArrayList<String> processedRulesEquip = new ArrayList<>();

    private static boolean configIsEmpty = false;
    private static boolean configChecked = false;

    public static CustomMobEquipment processEquipment(EntityLiving livingEntity, String entityID, @Nullable CachedPlayerData playerData, boolean restoreMode) {

        if (restoreMode) {
            return null;
        }

        if (isRuleEquipmentForMob(entityID)) {

            CustomMobEquipment equipment;
            ItemStack helmet = null;
            ItemStack chestplate = null;
            ItemStack leggings = null;
            ItemStack feet = null;
            ItemStack mainHand = null;
            ItemStack offHand = null;

            NBTTagCompound nbt = livingEntity.getEntityData();

//            boolean finished = false;
            boolean finished;
            if (!configChecked) {
                if (isEmptyConfig(getConfigData(), EnumConfigType.EQUIPMENT)) {
                    configIsEmpty = true;
                    configChecked = true;
                }
//                for (String sectionName : Arrays.asList("Appointments", "Item Groups", "Rules")) {
//                    if (isEmptyConfig(getConfigSection(sectionName), EnumConfigType.EQUIPMENT)) {
//                        configIsEmpty = true;
//                        break;
//                    }
//                }
//                configChecked = true;
            }
            finished = configIsEmpty;
//            while (!nbt.getBoolean(EQUIPMENT_SET_TAG)) {
            while (!finished) {
                boolean endLoop = false;

                JsonObject ruleForMob;
                try {
                    ruleForMob = getEquipmentDataForMob(livingEntity, playerData, processedRulesEquip);
                } catch (Exception e) {
                    if (debug) { System.out.println("Cannot get equipment data for mob: " + livingEntity); }
                    ruleForMob = null;
                    e.printStackTrace();
                }
                if (ruleForMob != null) {

                    if (ruleForMob.has(FakeConfigObjects.LAST_RULE_EMPTY)) {
                        if (debug) { System.out.println("This is the last empty rule"); }
                        break;
                    }

                    if (ruleForMob.has("Last rule")) {
                        if (debug) { System.out.println("This is the last rule"); }
                        endLoop = true;
                    }

                    for (Map.Entry<String, JsonElement> entry : ruleForMob.getAsJsonObject("Appointments").entrySet()) {
                        if ((entry.getKey().equals(MAIN_HAND) || entry.getKey().equals(OFF_HAND))
                                || entry.getKey().equals(HEAD) || entry.getKey().equals(CHEST)
                                || entry.getKey().equals(LEGS) || entry.getKey().equals(FEET)) {

                            String itemGroupName = getItemGroupFromAppointment(entry.getValue().getAsString(), entry.getKey(), livingEntity);
                            if (debug) { System.out.println("Item group name is: " + itemGroupName); }
                            ItemStack itemStack = getItemStackFromItemGroup(itemGroupName, livingEntity);
                            if (debug) { System.out.println("ItemStack is: " + itemStack); }

                            if (itemStack == null) {
                                if (debug) { System.out.println("Error! The ItemStack is null!"); }
                                continue;
                            }

                            if (debug) { System.out.println("The item stack is: " + itemStack); }
                            switch (entry.getKey()) {
                                case "MAIN_HAND":
                                    if (mainHandProcessed)
                                        break;
//                                    livingEntity.setHeldItem(EnumHand.MAIN_HAND, itemStack);
                                    mainHand = itemStack;
                                    mainHandProcessed = true; break;
                                case "OFF_HAND":
                                    if (offHandProcessed)
                                        break;
//                                    livingEntity.setHeldItem(EnumHand.OFF_HAND, itemStack);
                                    offHand = itemStack;
                                    offHandProcessed = true; break;
                                case "HEAD":
                                    if (headProcessed)
                                        break;
//                                    livingEntity.setItemStackToSlot(EntityEquipmentSlot.HEAD, itemStack);
                                    helmet = itemStack;
                                    headProcessed = true; break;
                                case "CHEST":
                                    if (chestProcessed)
                                        break;
//                                    livingEntity.setItemStackToSlot(EntityEquipmentSlot.CHEST, itemStack);
                                    chestplate = itemStack;
                                    chestProcessed = true; break;
                                case "LEGS":
                                    if (legsProcessed)
                                        break;
//                                    livingEntity.setItemStackToSlot(EntityEquipmentSlot.LEGS, itemStack);
                                    leggings = itemStack;
                                    legsProcessed = true; break;
                                case "FEET":
                                    if (feetProcessed)
                                        break;
//                                    livingEntity.setItemStackToSlot(EntityEquipmentSlot.FEET, itemStack);
                                    feet = itemStack;
                                    feetProcessed = true; break;
                                default:
                                    if (debug) { System.out.println("Error! Appoinments in that rule for mob is invalid" +
                                            "because it's not any of entity's equipment slot."); } break;
                            }

                        } else { if (debug) { System.out.println("Error! The name of a slot is " + entry.getKey() + " and it's not of any entity equipment slot!"); } }
                    }

                    processedRulesEquip.add(ruleForMob.get("Rule name").getAsString());

                } else { if (debug) { System.out.println("A config rule for mob " + livingEntity + " is null!"); } }

                if (!(mainHandProcessed && offHandProcessed && headProcessed && chestProcessed && legsProcessed && feetProcessed) && !endLoop) {
                    if (debug) { System.out.println("One of equipment rules was successfully processed. " +
                            "However, one or more equipment slots of this mob still empty. " +
                            "Trying to get a new rule from the config!"); }
                    continue;

                }

                if ((mainHandProcessed && offHandProcessed && headProcessed && chestProcessed && legsProcessed && feetProcessed) || endLoop) {
                    if (debug) { System.out.println("This is the final equipment for the mob"); }
//                    nbt.setBoolean(EQUIPMENT_SET_TAG, true); // TODO перенести в другое место кода
                    finished = true;
                    processedRulesEquip.clear();
                    mainHandProcessed = false; offHandProcessed = false; headProcessed = false; chestProcessed = false; legsProcessed = false; feetProcessed = false;
                }

            }

            equipment = new CustomMobEquipment(helmet, chestplate, leggings, feet, mainHand, offHand);
            processedRulesEquip.clear();
            return equipment;

        } else {
            return null;
        }
    }

    public static CustomMobEquipment getEquipmentFromRaidConfig(EntityLiving livingEntity,
                                                                List<Pair<String, String>> appointments
                                                                ) {

        ItemStack mainHand = null;
        ItemStack offHand = null;
        ItemStack helmet = null;
        ItemStack chestplate = null;
        ItemStack leggings = null;
        ItemStack feet = null;

        for (Pair<String, String> appointment : appointments) {
            String itemGroupName = getItemGroupFromAppointment(appointment.getRight(), appointment.getLeft(), livingEntity);
            if (debug) { System.out.println("Item group name is: " + itemGroupName); }
            ItemStack itemStack = getItemStackFromItemGroup(itemGroupName, livingEntity);
            if (debug) { System.out.println("ItemStack is: " + itemStack); }

            if (itemStack == null) { if (debug) { System.out.println("Error! The ItemStack is null!"); } continue; }

            switch (appointment.getLeft()) {
                case MAIN_HAND:
                    mainHand = itemStack;
                    break;
                case OFF_HAND:
                    offHand = itemStack;
                    break;
                case HEAD:
                    helmet = itemStack;
                    break;
                case CHEST:
                    chestplate = itemStack;
                    break;
                case LEGS:
                    leggings = itemStack;
                    break;
                case FEET:
                    feet = itemStack;
                    break;
                default:
                    break;
            }
        }

        return new CustomMobEquipment(helmet, chestplate, leggings, feet, mainHand, offHand);
    }
}
