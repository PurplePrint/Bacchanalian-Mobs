package com.purplerupter.bacchanalianmobs.etc.datastorage;

import com.purplerupter.bacchanalianmobs.lords.ability.main.AbilityBase;
import com.purplerupter.bacchanalianmobs.lords.buff.main.LordBuff;
import com.purplerupter.bacchanalianmobs.lords.spawn.data.LordLevelMode;
import com.purplerupter.bacchanalianmobs.lords.spawn.data.LordSpawnType;

import javax.annotation.Nullable;
import java.util.List;

/**
 * Этот класс хранит в себе данные лорда для работы в обработчике EntityJoinWorldEvent с учётом всех конфигов.
 * Дополнительные данные нужны для местного кода.
 */
public class CustomMobLord {
    public byte level;
    public List<AbilityBase> abilities; // List<> вместо Set<> нужен, т.к. последовательность абилок может быть отсортирована! На это указывает мой код.
    public List<LordBuff> buffs;
    public LordSpawnType spawnType;
    public LordLevelMode levelMode;
//    public float spawnMultiplier;
//    public float levelMultiplier;
    public float multipliedAmountToSpawn;
    public float multipliedAmountToLevel;

    public boolean hideLordData;
    public boolean showParticlesWhenHidden;

    public boolean dynamicCompressionEnabled;
    public String dynamicCompressionRule;

    public final RaidSpecificLordConfig raidConfig;

    public String targetPlayerName;

    public CustomMobLord(
            byte level, List<AbilityBase> abilities, List<LordBuff> buffs,
            LordSpawnType spawnType, LordLevelMode levelMode, float spawnMultiplier, float levelMultiplier,
            final boolean hideLordData, final boolean showParticlesWhenHidden,
            boolean dynamicCompressionEnabled, String dynamicCompressionRule,
            @Nullable RaidSpecificLordConfig raidConfig, @Nullable String targetPlayerName
    ) {
        this.level = level;
        this.abilities = abilities;
        this.buffs = buffs;
        this.spawnType = spawnType;
        this.levelMode = levelMode;
        this.multipliedAmountToSpawn = spawnMultiplier;
        this.multipliedAmountToLevel = levelMultiplier;
        this.hideLordData = hideLordData;
        this.showParticlesWhenHidden = showParticlesWhenHidden;
        this.dynamicCompressionEnabled = dynamicCompressionEnabled;
        this.dynamicCompressionRule = dynamicCompressionRule;
        this.raidConfig = raidConfig;
        this.targetPlayerName = targetPlayerName;
    }

    @Override
    public String toString() {
        return "CustomMobLord. Level: " + this.level + ", abilities: " + this.abilities + ", buffs: " + this.buffs
                + ", spawn type: " + this.spawnType + ", level mode: " + this.levelMode
                + ", multiplied amount to spawn: " + this.multipliedAmountToSpawn
                + ", multiplied amount to level: " + this.multipliedAmountToLevel
                + ", dynamic compression? " + this.dynamicCompressionEnabled
                + (this.dynamicCompressionEnabled ? ", dynamic compression rule: " + this.dynamicCompressionRule : "")
                + ", target player: " + this.targetPlayerName + "." + (raidConfig != null ? " Raid config is: " + this.raidConfig.toString() : "");
    }

//    public static CustomMobLord readFromNBT(NBTTagCompound tag) {
//        CustomMobLord customMobLord = null;
//
//        try {
//            byte level = tag.
//        } catch (Exception e) {
//
//        }
//
//        return customMobLord;
//    }

//    public static CustomMobLord parsePrefer(CustomMobLord raidConfig, CustomMobLord naturalConfig, boolean preferRaid) {
//        CustomMobLord finalLord = raidConfig;
//        finalLord.level = Byte.MIN_VALUE;
//        finalLord.abilities = null;
//        finalLord.buffs = null;
//
//        if (preferRaid) {
//
//        } else {
//            finalLord.dynamicCompressionEnabled = naturalConfig.dynamicCompressionEnabled;
//            finalLord.dynamicCompressionRule = naturalConfig.dynamicCompressionRule;
//            finalLord.spawnType = naturalConfig.spawnType;
//            finalLord.levelMode = naturalConfig.levelMode;
//        }
//    }

}
