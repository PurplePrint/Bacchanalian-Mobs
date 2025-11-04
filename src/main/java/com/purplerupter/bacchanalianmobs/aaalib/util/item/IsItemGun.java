package com.purplerupter.bacchanalianmobs.aaalib.util.item;

import com.purplerupter.bacchanalianmobs.BacchanalianMobs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import techguns.items.guns.*;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;

public class IsItemGun {
    public static boolean isItemGun(ItemStack stack) {
        if (!BacchanalianMobs.techgunsIntegration) {
            // TODO HBM, Flan's, Abstract RPG, Divine RPG и другие моды с пушками
            return false;
        }

        if (stack == null) {
            return false;
        }
        if (stack.isEmpty()) {
            return false;
        }

        Item item = stack.getItem();

        if (isItemBlackList(item)) {
            return false;
        }

        return item instanceof GenericGun
                || item instanceof GenericGunCharge
                || item instanceof GuidedMissileLauncher
                || item instanceof SonicShotgun;
    }

    public static boolean isItemBlackList(Item item) {
        if (item instanceof Shishkebap) {
            // TODO Что это? В Techguns оно нигде не используется.
            logBlackListedItem(item);
            return true;
        }

        if (item instanceof PowerHammer || item instanceof MiningDrill || item instanceof Chainsaw) {
            logBlackListedItem(item);
            return true;
        }

        return false;
    }

    private static void logBlackListedItem(Item item) {
        // TODO spam debug
        if (debug) { System.out.println("Item " + item.getRegistryName().toString() + " is not a gun or black listed"); }
    }
}
