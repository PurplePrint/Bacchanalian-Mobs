package com.purplerupter.bacchanalianmobs.dynamicdifficulty.passive.guns.config.defaultconfig;

import com.purplerupter.bacchanalianmobs.dynamicdifficulty.passive.guns.config.GunsDamageConfig;
import com.purplerupter.bacchanalianmobs.aaalib.util.item.IsItemGun;
import net.minecraft.item.ItemStack;
import techguns.TGItems;
import techguns.TGuns;
import techguns.items.GenericItemShared;
import techguns.items.guns.GenericGun;
import techguns.items.guns.ammo.AmmoType;
import techguns.items.guns.ammo.AmmoVariant;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;

public class DefaultGunsConfig {
    public static void createDefaultGunsConfig(File configPath) {
        final List<String> lines = new ArrayList<>();

        lines.add("# Default config for Techguns' guns");

        for (GenericGun gun : getAllGenericGuns()) {
            String gunName = gun.getRegistryName().toString();
            if (debug) { System.out.println("Create default config for gun " + gunName + "..."); }

            float damageNormal = getFloatField(gun, "damage");
            float damageMin = getFloatField(gun, "damageMin");
//            int distanceMin = getIntField(gun, "damageDropStart");
//            int distanceMax = getIntField(gun, "damageDropEnd");
            float distanceMin = getFloatField(gun, "damageDropStart");
            float distanceMax = getFloatField(gun, "damageDropEnd");

            float customMult = GunsDamageConfig.customDamageMultipliersForGuns.getOrDefault(
                    gun.getRegistryName().toString(),
                    GunsDamageConfig.DEFAULT_DAMAGE_MULTIPLIER
            );

            int ammoCount = gun.getClipsize();

            String magazines = getMagazinesForGun(gun);
            if (magazines == null) {
                // TODO debug
                System.out.println("ACHTUNG!!!");
                continue;
            }

            String configForThisGun = gunName
                    + ";" + damageNormal + ";" + damageMin + ";" + distanceMin + ";" + distanceMax
                    + ";" + customMult + ";" + magazines + ";" + ammoCount;
            lines.add(configForThisGun);
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(configPath))) {
            for (String line : lines) {
                writer.write(line);
                writer.newLine();
            }
            if (debug) { System.out.println("Config file " + configPath.toPath().toString() + " was created"); }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static String getMagazinesForGun(GenericGun gun) {
        String magazinesString = "";
        final List<String> magazines = new ArrayList<>();
        String bulletString = "";
        final List<String> bullets = new ArrayList<>();

        final AmmoType ammoType = getAmmoTypeField(gun);
        if (ammoType == null) {
            if (debug) { System.out.println("null n01"); }
            return null;
        }

        final ArrayList<AmmoVariant> variants = getAmmoVariantsField(ammoType);
        if (variants == null || variants.isEmpty()) {
            if (debug) { System.out.println("null n02"); }
            return null;
        }

        // Не все пушки имеют разные варианты боеприпасов.
        // Это: зажигательные боеприпасы для пистолетов, автоматов, дробовиков, снайперок, взрывные боеприпасы для AS50, скоростной и ядерный варианты ракет
        for (AmmoVariant variant : variants) {

            // магазины
            final ItemStack[] ammo = getAmmoItemStacksField(variant);
            if (ammo == null || ammo.length <= 0) {
                if (debug) { System.out.println("null n03"); }
                return null;
            }

            // В исходном коде Techguns этот массив всегда состоит только из одного элемента
            for (ItemStack ammoStack : ammo) {
                if (ammoStack == null || ammoStack.isEmpty()) {
                    if (debug) { System.out.println("null n04"); }
                    return null;
                }

                magazines.add(addItemMeta(ammoStack));
            }

            // патроны
            final ItemStack[] bulletStacks = getBulletItemStacksField(variant);
            if (bulletStacks == null || bulletStacks.length <= 0) {
                if (debug) { System.out.println("null n05"); }
                return null;
            }

            for (ItemStack bulletStack : bulletStacks) {
                if (bulletStack == null || bulletStack.isEmpty()) {
                    if (debug) { System.out.println("No bullets outside of magazine for this gun"); }
                    continue;
                }

                bullets.add(addItemMeta(bulletStack));
            }
        }

        boolean first = true;
        for (String magazine : magazines) {
            if (!first) {
                magazinesString = magazinesString + ",";
            }
            magazinesString = magazinesString + magazine;
            if (first) {
                first = false;
            }
        }

        first = true;
        for (String bullet : bullets) {
            if (!first) {
                bulletString = bulletString + ",";
            }
            bulletString = bulletString + bullet;
            if (first) {
                first = false;
            }
        }

        magazinesString = magazinesString + ";" + bulletString;

        return magazinesString;
    }

    public static List<GenericGun> getAllGenericGuns() {
        final List<GenericGun> guns = new ArrayList<>();
        final List<String> gunNames = new ArrayList<>();

        for (Field field : TGuns.class.getFields()) { // только public поля
            if (GenericGun.class.isAssignableFrom(field.getType())) {
                try {
                    Object value = field.get(null); // static поле, поэтому null
                    if (value instanceof GenericGun) {
                        GenericGun gunItem = (GenericGun) value;

                        if (IsItemGun.isItemBlackList(gunItem)) {
                            continue;
                        }

                        guns.add(gunItem);
                        gunNames.add(gunItem.getRegistryName().toString());
                    }

                } catch (IllegalAccessException e) {
                    e.printStackTrace();
                }
            }
        }

        if (debug) { System.out.println("Total count of Techguns guns: " + guns.size()); }
        if (debug) { System.out.println("The list is: " + gunNames); }

        return guns;
    }

    public static int getIntField(GenericGun gun, String fieldName) {
        Object value = getFieldByName(gun, fieldName);
        return isNumber(value)
                ? (Integer) value
                : 0;
    }

    public static float getFloatField(GenericGun gun, String fieldName) {
        Object value = getFieldByName(gun, fieldName);
        return isNumber(value)
                ? (Float) value
                : 0F;
    }

    private static boolean isNumber(Object value) {
        return value instanceof Integer
                || value instanceof Short || value instanceof Byte
                || value instanceof Float || value instanceof Double;
    }

    public static AmmoType getAmmoTypeField(GenericGun gun) {
        Object value = getFieldByName(gun, "ammoType");
        return value instanceof AmmoType ? (AmmoType) value : null;
    }

    @SuppressWarnings("unchecked")
    public static ArrayList<AmmoVariant> getAmmoVariantsField(AmmoType ammoType) {
        Object value = getFieldByName(ammoType, "variants");
        if (value instanceof ArrayList<?>) {
            return (ArrayList<AmmoVariant>) value;
        }
//        return new ArrayList<>();
        return null;
    }

    public static ItemStack[] getAmmoItemStacksField(AmmoVariant variant) {
        Object value = getFieldByName(variant, "ammo");
        if (value instanceof ItemStack[]) {
            return (ItemStack[]) value;
        }
        return null;
    }

    public static ItemStack[] getBulletItemStacksField(AmmoVariant variant) {
        Object value = getFieldByName(variant, "bullet");
        if (value instanceof ItemStack[]) {
            return (ItemStack[]) value;
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    public static ArrayList<GenericItemShared.SharedItemEntry> getSharedItemEntriesField() {
        Object value = getFieldByName(TGItems.SHARED_ITEM, "sharedItems");
        ArrayList<GenericItemShared.SharedItemEntry> list = new ArrayList<>();
        if (value instanceof ArrayList<?>) {
//            return (ArrayList<GenericItemShared.SharedItemEntry>) value;
            list = (ArrayList<GenericItemShared.SharedItemEntry>) value;

            for (GenericItemShared.SharedItemEntry entry : list) {
                if (entry == null) {
                    if (debug) { System.out.println("Null!"); }
                }
            }

            return list;
        }
        return null;
    }

//    public static Object getFieldByName(Object obj, String fieldName) {
//        try {
//            Field field = obj.getClass().getDeclaredField(fieldName);
//            field.setAccessible(true); // позволяет доступ к protected, private и package-private
//            return field.get(obj);
//
//        } catch (Exception e) {
//            e.printStackTrace();
//            return null;
//        }
//    }

    public static Object getFieldByName(Object obj, String fieldName) {
        Class<?> clazz = obj.getClass();

        while (clazz != null) {
            try {
                Field field = clazz.getDeclaredField(fieldName);
                field.setAccessible(true);
                return field.get(obj);

            } catch (NoSuchFieldException e) {
                // поле не найдено — поднимаемся выше
                clazz = clazz.getSuperclass();

            } catch (Exception e) {
                e.printStackTrace();
                return null;
            }
        }

        if (debug) { System.err.println("Field \"" + fieldName + "\" not found in " + obj.getClass().getName()); }
        return null;
    }

    private static String addItemMeta(ItemStack ammo) {
        return ":" + ammo.getMetadata();
    }
}