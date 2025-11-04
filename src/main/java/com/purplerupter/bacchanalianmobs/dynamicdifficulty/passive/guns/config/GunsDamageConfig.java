package com.purplerupter.bacchanalianmobs.dynamicdifficulty.passive.guns.config;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.util.*;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;
import static com.purplerupter.bacchanalianmobs.dynamicdifficulty.passive.guns.config.defaultconfig.DefaultGunsConfig.createDefaultGunsConfig;

public class GunsDamageConfig {
    public static final String GUNS_DAMAGE_CONFIG_FILE_NAME = "guns_damage.cfg";
    private static File gunsDamageConfigPath;

//    private static JsonObject configData = new JsonObject();

    public static final Map<String, Float> customDamageMultipliersForGuns = new HashMap<>();
    public static final float DEFAULT_DAMAGE_MULTIPLIER = 1.0F;
    public static final List<String[]> gunsConfig = new ArrayList<>();

    public static final Map<String, List<String>> magazineIDsForGuns = new HashMap<>(); // Магазины (значение), которые принимает эта пушка (ключ)
    public static final Map<String, List<String>> bulletIDsForGun = new HashMap<>(); // Пули
    public static final Map<String, Short> roundsAmountForGun = new HashMap<>();

    public GunsDamageConfig(File configDir) {
        gunsDamageConfigPath = new File(configDir, GUNS_DAMAGE_CONFIG_FILE_NAME);
        loadConfig();
    }

    private void loadConfig() {
        if (!gunsDamageConfigPath.exists()) {
//            createDefaultConfig(GUNS_DAMAGE_CONFIG_FILE_NAME, gunsDamageConfigPath);
            createDefaultGunsConfig(gunsDamageConfigPath);
        }
        initCustomMultipliers();
        parseGunsConfig();
    }

    private void initCustomMultipliers() {
        // TODO индивидуальные множители для некоторых пушек, там где это нужно
//        customDamageMultipliersForGuns.put("ak47", 3.0F);
    }

    public static float getAverageDamage(String gun, float range) {
        for (String[] gunString : gunsConfig) {
            if (debug) { System.out.println("Damage values from config for the gun " + gun + " is: " + Arrays.toString(gunString)); }
            if (gunString[0].equals(gun)) {

                float maxDamage = Float.parseFloat(gunString[1]);
                float minDamage = Float.parseFloat(gunString[2]);
                float minDistance = Float.parseFloat(gunString[3]);
                float maxDistance = Float.parseFloat(gunString[4]);

                float customMultiplier = Float.parseFloat(gunString[5]);

                if (customMultiplier !=0 ){
                    maxDamage *= customMultiplier;
                    minDamage *= customMultiplier;
                }

                if (range <= (minDistance * 1.1F)) {
                    return maxDamage;
                }
                if (range >= (maxDistance * 0.95F)) {
                    return minDamage;
                }

                return (maxDamage + minDamage) / 2F;
            }
        }

        return 0F;
    }

//    public static List<String[]> parseGunsConfig() {
    public static void parseGunsConfig() {
        try (BufferedReader reader = new BufferedReader(new FileReader(gunsDamageConfigPath))) {
            String line;
            while ((line = reader.readLine()) != null) {

                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }

                String[] parts = line.split(";");
                if (parts.length == 9) {

                    String[] output = new String[7];
                    for (byte i = 0; i < 7; i++) {
                        output[i] = parts[i];
                    }
                    gunsConfig.add(output);

//                    if (!magazineIDsForGun.containsKey(parts[0])) {
                    magazineIDsForGuns.put( parts[0], Arrays.asList(parts[6].split(",")) );

                    String bullets = parts[7];
                    if (bullets != null && !bullets.isEmpty()) {
                        bulletIDsForGun.put( parts[0], Arrays.asList(bullets.split(",")) );
                    }

                    if (debug) {
                        for (String s : magazineIDsForGuns.keySet()) {
                            System.out.println("Gun ID is: " + s + " and magazines IDs is: ");
                            for (String mag : magazineIDsForGuns.get(s)) {
                                System.out.println(mag);
                            }
                        }
                    }
//                    }

                    if (!roundsAmountForGun.containsKey(parts[0])) {
                        roundsAmountForGun.put(parts[0], Short.parseShort(parts[8]));
                        if (debug) { System.out.println("Gun ID is: " + parts[0] + " and its rounds amount is: " + parts[8]); }
                    }

                } else {
                    if (debug) { System.out.println("Error! Length of line " + line + " is: " + line.length() + ", but it must be 9!"); }
                }

            }
            if (debug) { gunsConfig.forEach(config -> System.out.println("Configuration entry: " + Arrays.toString(config))); }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
