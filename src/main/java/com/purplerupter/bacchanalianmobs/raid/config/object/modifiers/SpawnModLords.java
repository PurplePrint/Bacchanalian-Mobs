package com.purplerupter.bacchanalianmobs.raid.config.object.modifiers;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.purplerupter.bacchanalianmobs.aaalib.config.ConfigConstants;
import com.purplerupter.bacchanalianmobs.lords.LordsMain;
import com.purplerupter.bacchanalianmobs.lords.spawn.data.LordLevelMode;
import com.purplerupter.bacchanalianmobs.lords.spawn.data.LordSpawnType;
import com.purplerupter.bacchanalianmobs.raid.config.object.modifiers.utils.ModifierBase;
import com.purplerupter.bacchanalianmobs.raid.config.object.modifiers.utils.OverrideMode;
import com.purplerupter.bacchanalianmobs.raid.config.object.modifiers.utils.SaveToNBT;
import net.minecraft.nbt.NBTTagCompound;

import static com.purplerupter.bacchanalianmobs.etc.datastorage.RaidSpecificLordConfig.*;
import static com.purplerupter.bacchanalianmobs.raid.RaidMain.RAID_CONFIG_STRING;

public class SpawnModLords extends ModifierBase implements SaveToNBT {

    public static final String RAID_CONFIG_LORD = RAID_CONFIG_STRING + "Lord";

    public JsonObject lordsConfig;

    public SpawnModLords(JsonObject lordsConfig) {
        super(lordsConfig.get("Override mode").getAsString());
        this.lordsConfig = lordsConfig;
    }

    @Override
    public NBTTagCompound toNBT() {
        NBTTagCompound tag = new NBTTagCompound();
        tag.setByte("OverrideMode", OverrideMode.enumToByte(this.overrideMode));

        tag.setBoolean("DynamicConpression", this.lordsConfig.get("Dynamic Conpression").getAsBoolean());
        tag.setString("DynamicCompressionRule", this.lordsConfig.get("Dynamic Compression rule").getAsString());

        // TODO
        // Оставлять ли режим 'COMPRESSION' для рейдов (а вместе с тем - выбор SpawnType) - под вопросом.
        // Конечно же, он будет работать иначе чем для натурального спавна.
        tag.setByte("SpawnType", LordSpawnType.enumToByte(
                LordSpawnType.fromJson(
                        this.lordsConfig.get("Spawn type").getAsString())
        ));
        tag.setByte("LevelSelectionMode", LordLevelMode.enumToByte(
                LordLevelMode.fromJson(
                        this.lordsConfig.get("Level mode").getAsString())
        ));
        tag.setString("SpawnRule", this.lordsConfig.get("Spawn Rule").getAsString());
        tag.setString("LevelRule", this.lordsConfig.get("Level Rule").getAsString());

        // TODO Dynamic Compression
        // что??? не понятно

        tag.setBoolean(FORCED_ABILITIES_OUT_OF_LIMIT_TAG, this.lordsConfig.get("Forced abilities exceeds limit for lord level").getAsBoolean());
        tag.setBoolean(HIDE_FORCED_ABILITIES_TAG, this.lordsConfig.get("Forced abilities are hidden from lord's HUD").getAsBoolean());

        final String prefix = "n";
        int counter = 1;

//        NBTTagCompound multipliersSpawn = new NBTTagCompound();
//        for (JsonElement entry : this.lordsConfig.get("Multipliers: Spawn").getAsJsonArray()) {
//            String multiplierRuleName = entry.getAsString();
//            multipliersSpawn.setString(prefix + counter, multiplierRuleName);
//            counter++;
//        }
//        tag.setTag(MULTIPLIERS_SPAWN_LIST_TAG, multipliersSpawn);
//        counter = 1;

//        NBTTagCompound multipliersLevel = new NBTTagCompound();
//        for (JsonElement entry : this.lordsConfig.get("Multipliers: Level").getAsJsonArray()) {
//            String multiplierRuleName = entry.getAsString();
//            multipliersLevel.setString(prefix + counter, multiplierRuleName);
//            counter++;
//        }
//        tag.setTag(MULTIPLIERS_LEVEL_LIST_TAG, multipliersLevel);
//        counter = 1;

        NBTTagCompound forcedAbilities = new NBTTagCompound();
        for (JsonElement entry : this.lordsConfig.get("Forced abilities").getAsJsonArray()) {
            String abilityName = entry.getAsString();
            forcedAbilities.setString(prefix + counter, abilityName);
            counter++;
        }
        tag.setTag(FORCED_ABILITIES_LIST_TAG, forcedAbilities);
        counter = 1;

        NBTTagCompound bannedAbilities = new NBTTagCompound();
        for (JsonElement entry : this.lordsConfig.get("Banned abilities").getAsJsonArray()) {
            String abilityName = entry.getAsString();
            bannedAbilities.setString(prefix + counter, abilityName);
            counter++;
        }
        tag.setTag(BANNED_ABILITIES_LIST_TAG, bannedAbilities);
        counter = 1;

        boolean hideLordData = false;
        if (this.lordsConfig.has(ConfigConstants.Lords.HIDE_LORD_DATA)) {
            hideLordData = this.lordsConfig.get(ConfigConstants.Lords.HIDE_LORD_DATA).getAsBoolean();
        }
//        tag.setBoolean(ConfigConstants.Lords.HIDE_LORD_DATA, hideLordData);
        tag.setBoolean(LordsMain.HIDE_FOR_CLIENTS_NBT_TAG, hideLordData);

        boolean showParticlesWhenHidden = false;
        if (this.lordsConfig.has(ConfigConstants.Lords.SHOW_PARTICLES_WHEN_HIDDEN)) {
            showParticlesWhenHidden = this.lordsConfig.get(ConfigConstants.Lords.SHOW_PARTICLES_WHEN_HIDDEN).getAsBoolean();
        }
//        tag.setBoolean(ConfigConstants.Lords.SHOW_PARTICLES_WHEN_HIDDEN, showParticlesWhenHidden);
        tag.setBoolean(LordsMain.SHOW_ONLY_PARTICLES_NBT_TAG, showParticlesWhenHidden);

        return tag;
    }
}