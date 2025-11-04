package com.purplerupter.bacchanalianmobs.dynamicdifficulty.passive;

import com.google.common.collect.Multimap;
import com.purplerupter.bacchanalianmobs.BacchanalianMobs;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;
import techguns.capabilities.TGExtendedPlayer;
import techguns.items.GenericItemShared;
import techguns.items.guns.GenericGun;

import java.util.*;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;
import static com.purplerupter.bacchanalianmobs.dynamicdifficulty.passive.guns.ProcessTechgunsDPS.getTechgunsDPS;
import static com.purplerupter.bacchanalianmobs.dynamicdifficulty.passive.guns.config.GunsDamageConfig.*;
import static com.purplerupter.bacchanalianmobs.aaalib.util.item.IsItemGun.isItemGun;
import static com.purplerupter.bacchanalianmobs.aaalib.util.item.IsWeaponOrTool.weaponOrTool;

public class MaximumDPS {

//    private static final ArrayList<Double> dpsListOfAllItems = new ArrayList<>();
    private static final Map< String, ArrayList<Double> > dpsListOfAllItems = new HashMap<>();

//    private static List<String> allMagazines = new ArrayList<>();
//    private static final Map<String, Integer> roundsInInventory = new HashMap<>();
    private static final Map< String, Map<String, Integer> > roundsInInventories = new HashMap<>();

    public static double getMaximumDPSValue(EntityPlayer player) {
        if (BacchanalianMobs.techgunsIntegration) {
            // Сначала патроны - необходимы для дополнительных множителей
            getAmmoCount(player);
        }

        String playerName = player.getName();

        getItemWithMaximumDPS(player);

        ArrayList<Double> individualDPS = dpsListOfAllItems.computeIfAbsent(playerName, k -> new ArrayList<>());
        if (individualDPS.isEmpty()) {
            return 0.0D;
        }

        double maximumDPS = Collections.max(individualDPS);
        clearStoragesForPlayer(playerName);
        return maximumDPS;
    }

    private static void getItemWithMaximumDPS(EntityPlayer player) {
        String playerName = player.getName();
        ArrayList<Double> individualDPS = dpsListOfAllItems.computeIfAbsent(playerName, k -> new ArrayList<>());

        // TODO другие инвентари из модов
        getItemWithMaximumDPS(player, individualDPS, player.inventory.mainInventory);
        getItemWithMaximumDPS(player, individualDPS, player.inventory.offHandInventory);
    }

    private static void getItemWithMaximumDPS(EntityPlayer player, ArrayList<Double> individualDPS, NonNullList<ItemStack> inventory) {
        for (ItemStack itemStack : inventory) {
//            if (!itemStack.isEmpty() && itemStack.getItem() instanceof Item) {
            if (!itemStack.isEmpty()) {

                double amount = getDPS(itemStack, player);
                individualDPS.add(amount);
            }
        }
    }

    private static void getAmmoCount(EntityPlayer player) {
        getAmmoCount(player.getName(), player.inventory.mainInventory);
        getAmmoCount(player.getName(), TGExtendedPlayer.get(player).tg_inventory.inventory);
        // TODO Дополнительно - инвентари из других модов (если понадобится)
    }

    private static void getAmmoCount(String playerName, NonNullList<ItemStack> inventory) {
        for (ItemStack itemStack : inventory) {
            if (!itemStack.isEmpty()) {

                if (itemStack.getItem() instanceof GenericItemShared) {
//                    parseGunsConfig(); // init the magazineIDsForGun // больше не нужно - вызывается при запуске игры
                    GenericItemShared tgItem = (GenericItemShared) itemStack.getItem();
                    String slot = tgItem.getSlot(itemStack).toString();
//                    if (debug) { System.out.println("The slot is: " + slot); } // TODO remove
                    if (slot.equals("Ammo")) {
//                        if (debug) { System.out.println("This is ammo slot"); } // TODO remove

                        String itemID = itemStack.getItem().getRegistryName().toString() + ":" + itemStack.getMetadata();
                        if (debug) { System.out.println("('Ammo' slot) Item ID with meta: " + itemID); }

                        Map<String, Integer> individualMap = roundsInInventories.computeIfAbsent(playerName, k -> new HashMap<>());

                        for (String key : magazineIDsForGuns.keySet()) { // Магазины для каждой пушки
                            int magsCount = 0;
                            for (String mag : magazineIDsForGuns.get(key)) { // Каждый вид магазина для этой пушки
//                                    if (debug) { System.out.println(mag); }
                                if (mag.equals(itemID)) {
                                    if (debug) { System.out.println(mag + " - match! This item is a magazine for this gun."); }
                                    magsCount = itemStack.getCount();
                                    break; // один предмет 'for (ItemStack itemStack : inventory) {' может быть только одним магазином
                                }
                            }

                            int rounds = (magsCount * roundsAmountForGun.get(key));
                            if (debug) { System.out.println("Rounds count: " + rounds); }
                            individualMap.put(
                                    key,
                                    individualMap.getOrDefault(key, 0) + rounds
                            );
                        }

                        for (String key : bulletIDsForGun.keySet()) {
                            int bulletsCount = 0;
                            for (String bullet : bulletIDsForGun.get(key)) {
                                if (bullet.equals(itemID)) {
                                    if (debug) { System.out.println(bullet + " - match! This item is a bullet for this gun."); }
                                    bulletsCount = itemStack.getCount();
                                    break; // один предмет 'for (ItemStack itemStack : inventory) {' может быть только одним магазином
                                }
                            }

                            individualMap.put(
                                    key,
                                    individualMap.getOrDefault(key, 0) + bulletsCount
                            );
                        }

                    }
                }

            }
        }
    }

    private static double getDPS(ItemStack itemStack, EntityPlayer player) {

        // Techguns
        if (BacchanalianMobs.techgunsIntegration) {
            if (isItemGun(itemStack)) {
                return getGunDPS(itemStack, player);
            }
        }

        return getMeleeDPS(itemStack, player);
    }

    private static double getGunDPS(ItemStack itemStack, EntityPlayer player) {
        String playerName = player.getName();

//                if (debug) { System.out.println("Gun item detected: " + itemStack + " // " + itemStack.getItem()); } // TODO remove
        String gunID = itemStack.getItem().getRegistryName().toString();

        // DPS multiplier by ammo count
        Map<String, Integer> individualMap = roundsInInventories.computeIfAbsent(playerName, k -> new HashMap<>());
        GenericGun gun = (GenericGun) itemStack.getItem();
        short ammoLeft = (short) gun.getAmmoLeft(itemStack);
        if (debug) { System.out.println("Player: " + playerName + ". Ammo left in this gun: " + ammoLeft
                + ", rounds in inventory for each gun: " + individualMap); }

//                int totalAmmo = roundsInInventory.get(gunID) + ammoLeft;
        int totalAmmo = individualMap.getOrDefault(gunID, 0) + ammoLeft;
        if (debug) { System.out.println("Rounds total count for this gun: " + totalAmmo); }

//                return getTechgunsDPS(itemStack, (EntityPlayerMP) player);
        double DPS = getTechgunsDPS(itemStack, (EntityPlayerMP) player);

        /**
         * Decrease DPS if inventory ammo is too low
         */
        // TODO множитель урона за тип боеприпасов идёт поверх множителя за количество боеприпасов в инвентаре, но запасы в инвентаре могут иметь другой вариант
        short roundsInMag = roundsAmountForGun.get(gunID);
        if (debug) { System.out.println("This gun can have maximum " + roundsInMag + " in its magazine"); }

        float difference = (float) totalAmmo / (float) roundsInMag;
        if (difference < 3) {
            boolean passed = false;
            if (difference <= 0.09) {
                DPS *= 0.1;
                passed = true;
            }
            if (difference <= 0.5 && !passed) {
                DPS *= 0.2;
                passed = true;
            }
            if (difference <= 2 && !passed) {
                DPS *= 0.5;
                passed = true;
            }
        }

        if (debug) { System.out.println("The DPS for gun " + gun + " is: " + DPS); }
        return DPS;
    }

    private static double getMeleeDPS(ItemStack itemStack, EntityPlayer player) {
        Multimap<String, AttributeModifier> map = itemStack.getAttributeModifiers(EntityEquipmentSlot.MAINHAND);

        double attackSpeed = 4.0;
        double damage = 1.0;
        if (map.containsKey("generic.attackSpeed")) {
            attackSpeed += sumAllAndReturn(map.get("generic.attackSpeed"));
        }
        if (map.containsKey("generic.attackDamage")) {
            damage += sumAllAndReturn(map.get("generic.attackDamage"));
        }
        double actualSpeedInSeconds = Math.ceil((20 / attackSpeed)) / 20.0;

        if (weaponOrTool(itemStack.getItem())) {
            return damage / actualSpeedInSeconds;
        } else {
            return 1.0 / actualSpeedInSeconds;
        }
    }

    private static double sumAllAndReturn(Collection<AttributeModifier> col) {
        return col.stream().map(AttributeModifier::getAmount).reduce(0.0D, Double::sum);
    }

    private static void clearStoragesForPlayer(String playerName) {
        Map<String, Integer> individualMap = roundsInInventories.get(playerName);
        if (individualMap != null && !individualMap.isEmpty()) {
            individualMap.clear();
        }

        ArrayList<Double> individualDPSList = dpsListOfAllItems.get(playerName);
        if (individualDPSList != null && !individualDPSList.isEmpty()) {
            individualDPSList.clear();
        }
    }
}
