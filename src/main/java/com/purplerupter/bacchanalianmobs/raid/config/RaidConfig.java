package com.purplerupter.bacchanalianmobs.raid.config;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.purplerupter.bacchanalianmobs.aaalib.config.ConfigConstants;
import com.purplerupter.bacchanalianmobs.aaalib.debug.Crash;
import com.purplerupter.bacchanalianmobs.aaalib.provider.entity.EntityPlayerDataProvider;
import com.purplerupter.bacchanalianmobs.aaalib.systems.multipliers.Multipliers;
import com.purplerupter.bacchanalianmobs.aaalib.systems.sequences.SequencesHandler;
import com.purplerupter.bacchanalianmobs.aaalib.util.math.IntFromFloatPlusOne;
import com.purplerupter.bacchanalianmobs.raid.config.object.RaidMobSpawn;
import com.purplerupter.bacchanalianmobs.raid.config.object.RaidProfile;
import com.purplerupter.bacchanalianmobs.raid.config.object.modifiers.*;
import com.purplerupter.bacchanalianmobs.raid.config.object.modifiers.utils.ModifierBase;
import com.purplerupter.bacchanalianmobs.raid.config.object.modifiers.utils.OverrideMode;
import com.purplerupter.bacchanalianmobs.raid.config.utils.EnumSpawnType;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

import java.util.*;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;
import static com.purplerupter.bacchanalianmobs.aaalib.config.util.GetProcessedValue.getProcessedInt;

public class RaidConfig {
    public static RaidConfigHandler raidConfigHandler;
    public RaidConfig(RaidConfigHandler c) {
        raidConfigHandler = c;
    }
    public static RaidProfile getRaidProfileForPlayer(final EntityPlayer player, final World world, final int raidNumber) {
        // Выбрать случайный профиль из доступных. Для экономии ресурсов - собрать список из названий и получить сам профиль позже
//        List<String> matchedProfileNames = raidConfigHandler.getMatchedProfiles(player, world, raidNumber);
        List<String> matchedProfileNames = raidConfigHandler.getMatchedProfiles(player, raidNumber);

        if (matchedProfileNames == null || matchedProfileNames.isEmpty()) {
            System.out.println("Count of matched profiles is 0 or 'matchedProfileNames' object is null. Unable to get raid profile for player " + player.getName() + ".");
            return null;
        }

        String nameOfSelected;
        int randomIndex = world.rand.nextInt(matchedProfileNames.size());
        if (debug) { System.out.println("Random index is: " + randomIndex
                + " // total count of all matching profiles: " + matchedProfileNames.size()); }
        nameOfSelected = matchedProfileNames.get(randomIndex);

        JsonObject profileConfig = raidConfigHandler.getProfileConfigByName(nameOfSelected);
        return getRaidProfileFromConfig(profileConfig, nameOfSelected, player, world);
    }

    public static RaidProfile getRaidProfileByName(String profileName, EntityPlayer player, World world) {
        JsonObject profileConfig = raidConfigHandler.getProfileConfigByName(profileName);
        return getRaidProfileFromConfig(profileConfig, profileName, player, world);
    }

    public static RaidProfile getRaidProfileFromConfig(JsonObject profileConfig, String profileName, EntityPlayer player, World world) {
        final EntityPlayerDataProvider playerData = EntityPlayerDataProvider.getProvider(player);
        RaidProfile profile = null;

        try {
            String messageTranslationKey = profileConfig.get("Message translation key").getAsString();
//            int duration = profileConfig.get("Duration").getAsInt();
            int duration = getProcessedInt(profileConfig, "Duration", playerData);

            // Определить спавны мобов
            List<RaidMobSpawn> mobSpawns = new ArrayList<>();
            for (final Map.Entry<String, JsonElement> entry : profileConfig.get("Mob spawn").getAsJsonObject().entrySet()) {

                JsonObject config = entry.getValue().getAsJsonObject();
                String name = entry.getKey();
                JsonObject conditions = config.get("Conditions").getAsJsonObject();
                String mobList = config.get("Mob list").getAsString();
                EnumSpawnType spawnType = EnumSpawnType.getFromString(config.get("Spawn type").getAsString());
                boolean passibleBlocksAreBanned = config.get("Passable blocks are banned").getAsBoolean();
                boolean strictSpaceCheck = config.get("Strict space check").getAsBoolean();
                byte extraSpace = config.get("Extra Space").getAsByte();
//                short minimumDistance = config.get("Minimum distance").getAsShort();
                short minimumDistance = (short) getProcessedInt(config, "Minimum distance", playerData);
//                short maximumDistance = config.get("Maximum distance").getAsShort();
                short maximumDistance = (short) getProcessedInt(config, "Maximum distance", playerData);

//                int spawnInterval = config.get("Spawn Interval").getAsInt();
                int spawnInterval = getProcessedInt(config, "Spawn Interval", playerData);

//                JsonObject configSpawn = config.get("Spawn").getAsJsonObject();
//                int spawnCountRaw = configSpawn.get("Count default").getAsInt();
//                float mult = 1F;
//                if (configSpawn.has("Scale by Difficulty")) {
//                    mult = scaleMobsCount(mult, ScaleMobsCount.EnumScaleMode.DIFFICULTY,
//                            configSpawn.get("Scale by Difficulty").getAsJsonObject(), player, world
//                    );
//                }
//                if (configSpawn.has("Scale by Time")) {
//                    mult = scaleMobsCount(mult, ScaleMobsCount.EnumScaleMode.TIME,
//                            configSpawn.get("Scale by Time").getAsJsonObject(), player, world
//                    );
//                }
//                if (configSpawn.has("Scale by Raid Number")) {
//                    mult = scaleMobsCount(mult, ScaleMobsCount.EnumScaleMode.RAID_NUMBER,
//                            configSpawn.get("Scale by Raid Number").getAsJsonObject(), player, world
//                    );
//                }
//                int spawnCountMultiplied = (int) (spawnCountRaw * mult);

                JsonObject configSpawn = config.get("Spawn").getAsJsonObject();
//                int spawnCountRaw = configSpawn.get("Count default").getAsInt();
                int spawnCount = getProcessedInt(configSpawn, "Count", playerData);

                boolean infinite = configSpawn.get("Infinite").getAsBoolean();
                String areaSizeRaw = configSpawn.get("Area size").getAsString();
//                int cachedSpawns = configSpawn.get("Cached spawns").getAsInt(); // Бесполезный параметр
                boolean nonRaidMobsCountToo = configSpawn.get("Non-raid mobs Count Too").getAsBoolean();
                int slowdownSpawnLimit = 0;
                int stopSpawnLimit = 0;
                int speedupSpawnLimit = 0;
                if (infinite) {
//                    slowdownSpawnLimit = configSpawn.get("Slowdown spawn Limit percent").getAsInt();
//                    stopSpawnLimit = configSpawn.get("Stop spawn Limit percent").getAsInt();
//                    speedupSpawnLimit = configSpawn.get("Speedup spawn Limit percent").getAsInt();
                    slowdownSpawnLimit = getProcessedInt(configSpawn, "Slowdown spawn Limit percent", playerData);
                    stopSpawnLimit = getProcessedInt(configSpawn, "Stop spawn Limit percent", playerData);
                    speedupSpawnLimit = getProcessedInt(configSpawn, "Speedup spawn Limit percent", playerData);
                }

                // Modifiers
                JsonObject allModifiers = entry.getValue().getAsJsonObject().get("Modifiers").getAsJsonObject();
//                List<ModifierBase> modifiers = new ArrayList<>();
                Set<ModifierBase> modifiers = new HashSet<>();

                SpawnModHealthBoost healthBoost = null;
                SpawnModEffects effects = null;
                SpawnModEquipment equipment = null;
                SpawnModLords lords = null;
                SpawnModTransport transport = null;
                SpawnModBreakBlocks breakBlocks = null;
                SpawnModPillaring pillaring = null;
                SpawnModPillarBreaking pillarBreaking = null;
                SpawnModFeatures features = null;

                JsonArray mobOffenseRules = null;
                JsonArray mobDefenseRules = null;
                JsonArray damageSourceMultRules = null;
                JsonArray entityDamageMultRules = null;
                OverrideMode overrideMobOffense = OverrideMode.defaultValue();
                OverrideMode overrideMobDefense = OverrideMode.defaultValue();
                OverrideMode overrideDamageSourceMult = OverrideMode.defaultValue();
                OverrideMode overrideEntityDamageMult = OverrideMode.defaultValue();

                for (Map.Entry<String, JsonElement> modifierEntry : allModifiers.entrySet()) {

                    final JsonObject modifier = modifierEntry.getValue().getAsJsonObject();

                    // Модификатор здоровья
                    if (modifierEntry.getKey().equals("Health boost")) {

                        if (!modifier.has(ConfigConstants.RaidProfile.HEALTH_MULTIPLIER)) {
                            if (debug) { System.out.println("The Health boost modifier is invalid: there is no "
                                    + ConfigConstants.RaidProfile.HEALTH_MULTIPLIER + ". Skip it."); }
                            continue;
                        }

//                        float defaultAmount = processAmountByPhaseSRP(modifierEntry.getValue().getAsJsonObject().get("TargetMultiplier"), world);
//                        float modifiedHealthMult;
//                        modifiedHealthMult = scaleValue(
//                                modifierEntry.getValue().getAsJsonObject(),
//                                player, world
//                        );
//                        if (debug) { System.out.println("Default amount of health: " + defaultAmount + " // modified health multiplier: " + modifiedHealthMult); }

                        double healthMult;
                        if (SequencesHandler.isSequence(modifier, ConfigConstants.RaidProfile.HEALTH_MULTIPLIER)) {
                            healthMult = SequencesHandler.getSequenceElement(
                                    modifier, ConfigConstants.RaidProfile.HEALTH_MULTIPLIER, EntityPlayerDataProvider.getProvider(player)
                            ).getAsDouble();
                        } else {
                            healthMult = modifier.get(ConfigConstants.RaidProfile.HEALTH_MULTIPLIER).getAsDouble();
                        }
                        healthMult *= Multipliers.getMultiplierFromJsonRule(
                                modifier, ConfigConstants.RaidProfile.HEALTH_MULTIPLIER, player
                        );

                        healthBoost = new SpawnModHealthBoost(
                                modifier.get("Override mode").getAsString(),
                                healthMult
                        );
                        continue;
                    }

                    // Модификатор эффектов
                    // TODO Обработать сценарий с дублирующимися эффектами в списке
                    if (modifierEntry.getKey().equals("Effects")) {
                        effects = new SpawnModEffects(
                                modifier, world
                        );
                        continue;
                    }

                    // Модификатор снаряжения
                    if (modifierEntry.getKey().equals("Equipment")) {
                        equipment = new SpawnModEquipment(modifier);
                        continue;
                    }

                    // TODO модификатор лорда
                    if (modifierEntry.getKey().equals("Lord")) {
                        lords = new SpawnModLords(modifier);
                        continue;
                    }

                    // Модификатор транспорта
                    if (modifierEntry.getKey().equals("Transport")) {
                        transport = new SpawnModTransport(modifier);
                        continue;
                    }

                    if (modifierEntry.getKey().equals("Break blocks")) {
                        breakBlocks = new SpawnModBreakBlocks(modifier);
                        continue;
                    }

                    if (modifierEntry.getKey().equals("Pillaring")) {
                        pillaring = new SpawnModPillaring(modifier);
                        continue;
                    }

                    if (modifierEntry.getKey().equals("Pillar breaking")) {
                        pillarBreaking = new SpawnModPillarBreaking(modifier);
                        continue;
                    }

                    // Модификатор фич
                    if (modifierEntry.getKey().equals("Features")) {
                        features = new SpawnModFeatures(modifier);
                        continue;
                    }

                    // Правила защиты, нападения, урона от источников и урона от сущностей
                    if (modifierEntry.getKey().equals("MobOffense rules")) {
                        if (allModifiers.has("MobOffense Override mode")) {
                            overrideMobOffense = OverrideMode.valueOf(allModifiers.get("MobOffense Override mode").getAsString());
                        }
                        mobOffenseRules = modifierEntry.getValue().getAsJsonArray();
                        continue;
                    }

                    if (modifierEntry.getKey().equals("MobDefense rules")) {
                        if (allModifiers.has("MobDefense Override mode")) {
                            overrideMobDefense = OverrideMode.valueOf(allModifiers.get("MobDefense Override mode").getAsString());
                        }
                        mobDefenseRules = modifierEntry.getValue().getAsJsonArray();
                        continue;
                    }

                    if (modifierEntry.getKey().equals("DamageSourceMult rules")) {
                        if (allModifiers.has("DamageSourceMult Override mode")) {
                            overrideDamageSourceMult = OverrideMode.valueOf(allModifiers.get("DamageSourceMult Override mode").getAsString());
                        }
                        damageSourceMultRules = modifierEntry.getValue().getAsJsonArray();
                        continue;
                    }

                    if (modifierEntry.getKey().equals("EntityDamageMult rules")) {
                        if (allModifiers.has("EntityDamageMult Override mode")) {
                            overrideEntityDamageMult = OverrideMode.valueOf(allModifiers.get("EntityDamageMult Override mode").getAsString());
                        }
                        entityDamageMultRules = modifierEntry.getValue().getAsJsonArray();
                        continue;
                    }

                }

                modifiers.add(healthBoost);
                modifiers.add(effects);
                modifiers.add(equipment);
                modifiers.add(lords);
                modifiers.add(transport);
                modifiers.add(breakBlocks);
                modifiers.add(pillaring);
                modifiers.add(pillarBreaking); //
                modifiers.add(features);

                RaidMobSpawn mobSpawn = new RaidMobSpawn(name, conditions, mobList, spawnType,
                        passibleBlocksAreBanned, strictSpaceCheck, extraSpace, minimumDistance, maximumDistance,
                        spawnInterval, spawnCount,
                        infinite, areaSizeRaw, nonRaidMobsCountToo,
                        slowdownSpawnLimit, stopSpawnLimit, speedupSpawnLimit,
                        modifiers,
                        mobOffenseRules, mobDefenseRules, damageSourceMultRules, entityDamageMultRules,
                        overrideMobOffense, overrideMobDefense, overrideDamageSourceMult, overrideEntityDamageMult
                );
                mobSpawns.add(mobSpawn);
            }

            profile = new RaidProfile(profileName, messageTranslationKey, duration, mobSpawns);
            if (debug) { System.out.println(profile.toString()); }

        } catch (Exception e) {
            System.err.println("Unable to parse raid profile (see stack trace below)");
            e.printStackTrace();
            Crash.crashGameIfAllowed();
        }

        return profile;
    }

//    private static int getProcessedValue(final JsonObject rule, final String parameterName, final EntityPlayerDataProvider provider) {
//        int value;
//        if (SequencesHandler.isSequence(rule, parameterName)) {
//            value = SequencesHandler.getSequenceElement(
//                    rule, parameterName, provider
//            ).getAsInt();
//        } else {
//            value = rule.get(parameterName).getAsInt();
//        }
//        value = IntFromFloatPlusOne.getIntFromDouble(
//                value * Multipliers.getMultiplierFromJsonRule(
//                        rule, parameterName, provider
//                )
//        );
//        return value;
//    }

    public static NBTTagCompound getTagFromRaidProfile(RaidProfile raidProfile) {
        NBTTagCompound profileTag = new NBTTagCompound();

        profileTag.setString("ProfileName", raidProfile.profileName);
        profileTag.setString("MessageTranslationKey", raidProfile.messageTranslationKey);

        NBTTagCompound mobSpawnListTag = new NBTTagCompound();
        String defaultMobSpawnName = "MobSpawn_n";
        int index = 0;
        for (RaidMobSpawn mobSpawn : raidProfile.mobSpawns) {
            index++;
            mobSpawnListTag.setTag(defaultMobSpawnName + index, mobSpawn.toNBT());
        }
        profileTag.setTag("MobSpawns", mobSpawnListTag);

        return profileTag;
    }
}
