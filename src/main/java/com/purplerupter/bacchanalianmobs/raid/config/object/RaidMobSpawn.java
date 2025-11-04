package com.purplerupter.bacchanalianmobs.raid.config.object;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.purplerupter.bacchanalianmobs.raid.config.object.modifiers.*;
import com.purplerupter.bacchanalianmobs.raid.config.object.modifiers.utils.ModifierBase;
import com.purplerupter.bacchanalianmobs.raid.config.object.modifiers.utils.OverrideMode;
import com.purplerupter.bacchanalianmobs.raid.config.object.modifiers.utils.SaveToNBT;
import com.purplerupter.bacchanalianmobs.raid.config.utils.EnumSpawnType;
import net.minecraft.nbt.NBTTagCompound;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;

public class RaidMobSpawn implements SaveToNBT {
    public String spawnName;
    public JsonObject conditions;
    public String mobList;
    public EnumSpawnType spawnType;
    public boolean passibleBlocksAreBanned;
    public boolean strictSpaceCheck;
    public byte extraSpace;
    public short minimumDistance;
    public short maximumDistance;
    public int spawnInterval;

//    public int spawnCountRaw;
    public int spawnCountMultiplied;

    public boolean infiniteSpawn;
    public int areaSize;
//    public int cachedSpawns; // TODO эта опция ничего не делает
    public int slowdownSpawnLimit;
    public int stopSpawnLimit;
    public int speedupSpawnLimit;
    public boolean nonRaidMobsCountToo;

    private @Nullable List<String> mobOffenseRules;
    private @Nullable List<String> mobDefenseRules;
    private @Nullable List<String> damageSourceMultRules;
    private @Nullable List<String> entityDamageMultRules;

    private OverrideMode mobOffenseOverrideMode;
    private OverrideMode mobDefenseOverrideMode;
    private OverrideMode damageSourceMultOverrideMode;
    private OverrideMode entityDamageMultOverrideMode;

    // Modifiers
//    public List<ModifierBase> modifiers;
    public Set<ModifierBase> modifiers;

    public RaidMobSpawn(
            String ruleName, JsonObject conditions, String mobList,
            EnumSpawnType spawnType, boolean passibleBlocksAreBanned, boolean strictSpaceCheck, byte extraSpace, short minimumDistance, short maximumDistance,
//            int spawnInterval, int spawnCountRaw, int spawnCountMultiplied,
            int spawnInterval, int spawnCountMultiplied,
//                        boolean infiniteSpawn, String areaSizeRaw, int cachedSpawns, boolean nonRaidMobsCountToo,
            boolean infiniteSpawn, String areaSizeRaw, boolean nonRaidMobsCountToo,
            int slowdownSpawnLimit, int stopSpawnLimit, int speedupSpawnLimit,
//            List<ModifierBase> modifiers,
            Set<ModifierBase> modifiers,
            JsonArray mobOffenseRules, JsonArray mobDefenseRules, JsonArray damageSourceMultRules, JsonArray entityDamageMultRules,
            OverrideMode mobOffenseOverrideMode, OverrideMode mobDefenseOverrideMode, OverrideMode damageSourceMultOverrideMode, OverrideMode entityDamageMultOverrideMode
    ) {
        this.spawnName = ruleName;
        this.conditions = conditions;
        this.mobList = mobList;

        this.spawnType = spawnType;
        this.passibleBlocksAreBanned = passibleBlocksAreBanned;
        this.strictSpaceCheck = strictSpaceCheck;
        this.extraSpace = extraSpace;
        this.minimumDistance = minimumDistance;
        this.maximumDistance = maximumDistance;

        this.spawnInterval = spawnInterval;
//        this.spawnCountRaw = spawnCountRaw;
        this.spawnCountMultiplied = spawnCountMultiplied;

        this.infiniteSpawn = infiniteSpawn;
        this.areaSize = processAreaSize(areaSizeRaw);
//        this.cachedSpawns = cachedSpawns;
        if (infiniteSpawn) {
            processSpawnLimits(slowdownSpawnLimit, stopSpawnLimit, speedupSpawnLimit);
        }
        this.nonRaidMobsCountToo = nonRaidMobsCountToo;

        this.modifiers = modifiers;

        processJsonArrays(mobOffenseRules, mobDefenseRules, damageSourceMultRules, entityDamageMultRules);

        this.mobOffenseOverrideMode = mobOffenseOverrideMode;
        this.mobDefenseOverrideMode = mobDefenseOverrideMode;
        this.damageSourceMultOverrideMode = damageSourceMultOverrideMode;
        this.entityDamageMultOverrideMode = entityDamageMultOverrideMode;
    }

    private void processSpawnLimits(int slowdownSpawnLimit, int stopSpawnLimit, int speedupSpawnLimit) {
        this.slowdownSpawnLimit = Math.min(slowdownSpawnLimit, stopSpawnLimit);
        this.stopSpawnLimit = Math.max(slowdownSpawnLimit, stopSpawnLimit);
        this.speedupSpawnLimit = speedupSpawnLimit;
    }

    private void processJsonArrays(
            final JsonArray mobOffenseRules, final JsonArray mobDefenseRules,
            final JsonArray damageSourceMultRules, final JsonArray entityDamageMultRules
    ) {
        this.mobOffenseRules = stringListFromJsonArray(mobOffenseRules);
        this.mobDefenseRules = stringListFromJsonArray(mobDefenseRules);
        this.damageSourceMultRules = stringListFromJsonArray(damageSourceMultRules);
        this.entityDamageMultRules = stringListFromJsonArray(entityDamageMultRules);
    }

    // TODO move to public utils
    @Nullable
    private static List<String> stringListFromJsonArray(final JsonArray array) {
//        if (debug) { System.out.println("JsonArray is: " + array.toString()); }
        if (debug) { System.out.println("JsonArray is: " + (array != null ? array.toString() : "null")); }

        if (array == null) {
            return null;
        }

        List<String> returnList = new ArrayList<>();
        for (JsonElement element : array) {
            try {
                returnList.add(element.getAsString());
            } catch (Exception e) {

            }
        }
        return returnList;
    }

    private static int processAreaSize(String areaSizeRaw) {
        int areaSize;
        try {
            areaSize = Integer.parseInt(areaSizeRaw);
        } catch (Exception e) {
            areaSize = Integer.MIN_VALUE;
        }
        return areaSize;
    }

    @Override
    public NBTTagCompound toNBT() {
        NBTTagCompound mobSpawnNBT = new NBTTagCompound();

        mobSpawnNBT.setString("SpawnName", this.spawnName);
        mobSpawnNBT.setString("Mob", this.mobList);
        mobSpawnNBT.setByte("SpawnType", EnumSpawnType.enumToByte(this.spawnType));
        mobSpawnNBT.setInteger("SpawnInterval", this.spawnInterval);

//        mobSpawnNBT.setInteger("SpawnCountRaw", this.spawnCountRaw); // бесполезно, т.к. нигде не используется
        mobSpawnNBT.setInteger("SpawnCountMultiplied", this.spawnCountMultiplied);

        mobSpawnNBT.setBoolean("InfiniteSpawn", this.infiniteSpawn);
        if (this.infiniteSpawn) {
            mobSpawnNBT.setInteger("SlowdownSpawnLimit", this.slowdownSpawnLimit);
            mobSpawnNBT.setInteger("StopSpawnLimit", this.stopSpawnLimit);
            mobSpawnNBT.setInteger("SpeedupSpawnLimit", this.speedupSpawnLimit);
        }
        mobSpawnNBT.setBoolean("NonRaidMobsCountToo", this.nonRaidMobsCountToo);

        // Modifiers
        NBTTagCompound modifierListTag = new NBTTagCompound();
        String defaultModifierName = "Modifier_n";
        int index = 0;
        for (ModifierBase modifier : this.modifiers) {
            index++;

            if (modifier instanceof SpawnModHealthBoost) {
                modifierListTag.setTag(defaultModifierName + index, ((SpawnModHealthBoost) modifier).toNBT());
                continue;
            }

            if (modifier instanceof SpawnModEffects) {
                modifierListTag.setTag(defaultModifierName + index, ((SpawnModEffects) modifier).toNBT());
                continue;
            }

            if (modifier instanceof SpawnModEquipment) {
                modifierListTag.setTag(defaultModifierName + index, ((SpawnModEquipment) modifier).toNBT());
                continue;
            }

            if (modifier instanceof SpawnModFeatures) {
                modifierListTag.setTag(defaultModifierName + index, ((SpawnModFeatures) modifier).toNBT());
                continue;
            }

            if (modifier instanceof SpawnModTransport) {
                modifierListTag.setTag(defaultModifierName + index, ((SpawnModTransport) modifier).toNBT());
                continue;
            }
        }
        mobSpawnNBT.setTag("Modifiers", modifierListTag);

        // Offense, deffense, damage source and damage entity rules
        NBTTagCompound offenseRules = new NBTTagCompound();
        String defaultOffenseName = "n";
        int indexOffense = 0;
        for (String rule : this.mobOffenseRules) {
            indexOffense++;
            offenseRules.setString(defaultOffenseName + indexOffense, rule);
        }
        mobSpawnNBT.setTag("OffenseRules", offenseRules);
        mobSpawnNBT.setByte("OffenseOverride", OverrideMode.enumToByte(this.mobOffenseOverrideMode));

        NBTTagCompound defenseRules = new NBTTagCompound();
//        String defaultDefenseName = "MobDefense_n";
        String defaultDefenseName = "n";
        int indexDefense = 0;
        for (String rule : this.mobDefenseRules) {
            indexDefense++;
            defenseRules.setString(defaultDefenseName + indexDefense, rule);
        }
        mobSpawnNBT.setTag("DefenseRules", defenseRules);
        mobSpawnNBT.setByte("DefenseOverride", OverrideMode.enumToByte(this.mobDefenseOverrideMode));

        NBTTagCompound damageSourceMultRules = new NBTTagCompound();
        String defaultDamageSourceMultName = "n";
        int indexDamageSourceMult = 0;
        for (String rule : this.damageSourceMultRules) {
            indexDamageSourceMult++;
            damageSourceMultRules.setString(defaultDamageSourceMultName + indexDamageSourceMult, rule);
        }
        mobSpawnNBT.setTag("DamageSourceMultRules", damageSourceMultRules);
        mobSpawnNBT.setByte("DamageSourceMultOverride", OverrideMode.enumToByte(this.damageSourceMultOverrideMode));

        NBTTagCompound entityDamageMulRules = new NBTTagCompound();
        String defaultEntityDamageMultName = "n";
        int indexEntityDamageMult = 0;
        for (String rule : this.entityDamageMultRules) {
            indexEntityDamageMult++;
            entityDamageMulRules.setString(defaultEntityDamageMultName + indexEntityDamageMult, rule);
        }
        mobSpawnNBT.setTag("EntityDamageMult", entityDamageMulRules);
        mobSpawnNBT.setByte("EntityDamageMultOverride", OverrideMode.enumToByte(this.entityDamageMultOverrideMode));

        return mobSpawnNBT;
    }

    @Override
    public String toString() {
        String returnString = "";
        returnString = returnString + "Mob list: " + this.mobList + ", spawn type: " + this.spawnType + ", spawn interval: " + this.spawnInterval
//                + ", spawn count (default): " + this.spawnCountRaw + ", spawn count (multiplied): " + this.spawnCountMultiplied
                + ", spawn count: " + this.spawnCountMultiplied
                + ", spawn is: " + (infiniteSpawn ? "infinite!" : "limited")
                + (infiniteSpawn ? "\nInfinite spawn info: slowdown limit: " + this.slowdownSpawnLimit + ", stop limit: " + this.stopSpawnLimit + ", speedup limit: " + this.speedupSpawnLimit
                : "") + ", " + (nonRaidMobsCountToo ? "Non-raid mobs count too!" : "Only raid mobs count.") + "\nMODIFIERS:" + modifiersToString(this.modifiers) + printRuleArrays();
        return returnString;
    }

//    private static String modifiersToString(List<ModifierBase> modifiers) {
    private static String modifiersToString(Set<ModifierBase> modifiers) {
        String returnString = "";

        if (modifiers == null || modifiers.isEmpty()) {
            returnString = "Modifier list is null or empty!";
            if (debug) { System.out.println(returnString); }
            return returnString;
        }

        for (ModifierBase modifier : modifiers) {

            if (modifier == null) {
                if (debug) { System.out.println("Modifier is null!"); }
                continue;
            }

            returnString = returnString + "\n" + modifier.toString();
        }
        return returnString;
    }

    private String printRuleArrays() {
        String returnString;
        returnString = printRuleArray("mob offense", this.mobOffenseRules);
        returnString = returnString + printRuleArray("mob defense", this.mobDefenseRules);
        returnString = returnString + printRuleArray("damage source multiply", this.damageSourceMultRules);
        returnString = returnString + printRuleArray("entity damage multiply", this.entityDamageMultRules);
        return returnString;
    }

    private static String printRuleArray(String name, List<String> rules ) {
        String returnString = "";
        if (rules != null && !rules.isEmpty()) {

            returnString = "\nThis spawn rule has this " + name + " rules: [";
            for (String rule : rules) {
                returnString = returnString + rule + ", ";
            }
            returnString.substring(0, returnString.length() - 2);
            returnString = returnString + "].";

        } else {
            if (debug) { System.out.println("Rules array is null or empty!"); }
        }

        return returnString;
    }

    public boolean anyConfigMix() {
        if (this.mobOffenseOverrideMode.anyMix()) {
            return true;
        }
        if (this.mobDefenseOverrideMode.anyMix()) {
            return true;
        }
        if (this.damageSourceMultOverrideMode.anyMix()) {
            return true;
        }
        if (this.entityDamageMultOverrideMode.anyMix()) {
            return true;
        }

        for (ModifierBase modifier : this.modifiers) {
            if (modifier.overrideMode.anyMix()) {
                return true;
            }
        }

        return false;
    }
}
