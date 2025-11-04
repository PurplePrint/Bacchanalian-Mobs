package com.purplerupter.bacchanalianmobs.lords.spawn;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.purplerupter.bacchanalianmobs.BacchanalianMobs;
import com.purplerupter.bacchanalianmobs.aaalib.cache.data.entity.CachedPlayerData;
import com.purplerupter.bacchanalianmobs.aaalib.config.ConfigConstants;
import com.purplerupter.bacchanalianmobs.aaalib.provider.entity.EntityLivingBaseDataProvider;
import com.purplerupter.bacchanalianmobs.aaalib.provider.entity.EntityLivingDataProvider;
import com.purplerupter.bacchanalianmobs.aaalib.provider.entity.EntityPlayerDataProvider;
import com.purplerupter.bacchanalianmobs.aaalib.systems.multipliers.Multipliers;
import com.purplerupter.bacchanalianmobs.aaalib.util.math.IntFromFloatPlusOne;
import com.purplerupter.bacchanalianmobs.etc.datastorage.CustomMobLord;
import com.purplerupter.bacchanalianmobs.etc.datastorage.RaidSpecificLordConfig;
import com.purplerupter.bacchanalianmobs.etc.utils.object.EntityKey;
import com.purplerupter.bacchanalianmobs.lords.config.LordsConfigHandler_NEW;
import com.purplerupter.bacchanalianmobs.lords.spawn.data.LordCompressionStorage;
import com.purplerupter.bacchanalianmobs.lords.spawn.data.LordLevelMode;
import com.purplerupter.bacchanalianmobs.lords.spawn.data.LordPreferredDistanceStorage;
import com.purplerupter.bacchanalianmobs.lords.spawn.data.LordSpawnType;
import com.purplerupter.bacchanalianmobs.lords.spawn.etc.LordSpawnInputData;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;
import static com.purplerupter.bacchanalianmobs.lords.LordsMain.MAX_LORD_LEVEL;
import static com.purplerupter.bacchanalianmobs.lords.LordsMain.makeLordData;
import static com.purplerupter.bacchanalianmobs.lords.spawn.data.LordCompressionStorage.anyStorageForMob;
import static com.purplerupter.bacchanalianmobs.lords.spawn.data.LordCompressionStorage.getStorageForPlayer;
import static com.purplerupter.bacchanalianmobs.lords.spawn.data.LordPreferredDistanceStorage.getStorageForPlayer;
import static com.purplerupter.bacchanalianmobs.raid.RaidMain.RAID_MOB_CONFIG_MIX;
import static com.purplerupter.bacchanalianmobs.raid.RaidMain.RAID_STRING;

public class LordSpawnEvent {

    private static LordsConfigHandler_NEW configHandler;

    // Кэшированные имена правил для индивидуально для каждого живого моба.
    // Заносятся в хранилище при вызове первого метода, читаются во время второго метода обработки.
    public static final Map<EntityKey, String> lordRuleForMobs = new HashMap<>();

    public static final String LORD_COMPRESSION_NBT_TAG = RAID_STRING + "LordCompression"; // TODO сбрасывать после смерти
    //public static final Map< String, Map<String, Integer> > MOB_TYPES_TO_LORD_COMPRESSION = new HashMap<>();
    public static final List<LordCompressionStorage> MOB_TYPES_TO_LORD_COMPRESSION = new ArrayList<>();
    //public static final Map<String, Integer> MOB_TYPES_TO_LORD_COMPRESSION_NO_PLAYER = new HashMap<>();
    public static final List<LordCompressionStorage> MOB_TYPES_TO_LORD_COMPRESSION_NO_PLAYER = new ArrayList<>();

    public static final String COMPRESSED_LORD_NBT_TAG = RAID_STRING + "CompressedLord" ;

    public static final List<LordPreferredDistanceStorage> PREFERRED_DISTANCE_FOR_LORDS = new ArrayList<>();
    public static final String PREFERRED_DISTANCES_LORD_NBT_TAG = RAID_STRING + "PreferredDistances"; // TODO сбрасывать после смерти

    public static final String NEXT_MOB_WILL_BE_LORD_TAG = RAID_STRING + "NextMobWillBeLord" ;

    public static void setHandler(final LordsConfigHandler_NEW configHandlerArg) {
        configHandler = configHandlerArg;
    }

    /**
     * 'true' - продолжить выполнение `EntityJoinWorldEvent`,
     * 'false' - отменить событие и приостановить выполнение кода:
     * моб будет учитываться в списке для дальнейшего спавна лордов.
     * ТАК ЖЕ: если событие будет отменено, это произойдёт до выполнения остального кода в асинхронной задаче.
     */
//    public static boolean processLordSpawnFIRST(
//            final EntityLiving mob, final String mobID, final World world, final @Nullable EntityPlayer targetPlayer
//    ) {
//        // Последовательность для скорейшего возврата 'false', чтобы как можно больше кода после этого выполнялось асинхронно
//        if (debug) { System.out.println("processLordSpawnFIRST"); }
////        LORD_DATA_NBT_TAG // TODO
//
//        final JsonObject config = getNaturalSpawnConfig();
//        if (config == null) {
//            return true;
//        }
//
//        for (Map.Entry<String, JsonElement> entry : config.entrySet()) {
//            final String name = entry.getKey();
//
//            String mobListName = entry.getValue().getAsJsonObject().get("Mob list").getAsString();
//            if (!isMobInList(mobID, mobListName)) {
//                continue;
//            }
//
//            if (entry.getValue().getAsJsonObject().has("Conditions")) {
//                boolean conditionsPassed = checkConditions(entry.getValue().getAsJsonObject().get("Conditions").getAsJsonObject(), mob);
//                if (!conditionsPassed) {
//                    continue;
//                }
//            }
//
//            if (debug) { System.out.println("'Mob list' and 'Conditions' checks passed"); }
//
//            String spawnTypeRaw = entry.getValue().getAsJsonObject().get("Spawn type").getAsString();
//            LordSpawnType spawnType = LordSpawnType.fromJson(spawnTypeRaw);
//
//            // С наибольшей вероятностью, спавн моба будет отменён, чтобы увеличить счётчик и заспавнить лорда потом (режим 'COMPRESSION')
//            boolean canceledByCompression = false;
//            boolean skip = false;
//
//            // Бан по расстоянию (второй метод) не должен отменять результаты сжатия
//            if (targetPlayer != null) {
//                NBTTagCompound persistent = getPersistent(targetPlayer);
//                if (persistent.hasKey(NEXT_MOB_WILL_BE_LORD_TAG)) {
//                    if (persistent.getCompoundTag(NEXT_MOB_WILL_BE_LORD_TAG).hasKey(mobID)) {
//                        if (persistent.getCompoundTag(NEXT_MOB_WILL_BE_LORD_TAG).getBoolean(mobID)) {
//                            skip = true;
//                            persistent.getCompoundTag(NEXT_MOB_WILL_BE_LORD_TAG).setBoolean(mobID, false);
//                        }
//                    }
//                }
//            }
//
//            if (spawnType == LordSpawnType.COMPRESSION && !skip) {
//                if (debug) { System.out.println("The spawn type is " + LordSpawnType.COMPRESSION); }
//                int mobsAmountToLord = getMobsAmountToLord(entry.getValue().getAsJsonObject(), mob, mobID, world, targetPlayer);
//                canceledByCompression = isCanceledByCompression(mobsAmountToLord, mob, mobID, targetPlayer);
//            }
//
//            // Сохранить правило на будущее, чтобы потом не вычислять его условия снова
//            if (!canceledByCompression) {
//                lordRuleForMobs.put(
//                        EntityKey.getKey(mob),
//                        name
//                );
//            }
//
//            // Применяется первое подходящее правило из перебора
//            return !canceledByCompression;
//        }
//
//        return true;
//    }

    public static boolean processLordSpawnFIRST(
            final EntityLivingDataProvider entityData, final String mobID, final World world, final EntityPlayerDataProvider playerData
    ) {
        if (playerData == null) {
            return true;
        }

        // Последовательность для скорейшего возврата 'false', чтобы как можно больше кода после этого выполнялось асинхронно
        if (debug) { System.out.println("processLordSpawnFIRST"); }
//        LORD_DATA_NBT_TAG // TODO

//        final JsonObject config = getNaturalSpawnConfig();
        final JsonObject config = LordsConfigHandler_NEW.getNaturalSpawnConfig();
//        if (config == null) {
//            if (debug) { System.err.println("Config is null!"); }
//            return true;
//        }

        for (final Map.Entry<String, JsonElement> entry : config.entrySet()) {
            final String name = entry.getKey();

//            final String mobListName = entry.getValue().getAsJsonObject().get("Mob list").getAsString();
//            if (!isMobInList(mobID, mobListName)) {
//                continue;
//            }
//
//            if (entry.getValue().getAsJsonObject().has("Conditions")) {
//                // TODO в условиях могут использоваться данные игрока, но этот код может быть выполнен до того, как ближайший игрок присоединился
//                boolean conditionsPassed = checkConditions(entry.getValue().getAsJsonObject().get("Conditions").getAsJsonObject(), entityData);
//                if (!conditionsPassed) {
//                    continue;
//                }
//            }
//
//            if (debug) { System.out.println("'Mob list' and 'Conditions' checks passed"); }

            final JsonObject rule = entry.getValue().getAsJsonObject();

//            if (!configHandler.ruleAppliesToMob(rule, entityData)) {
            if (!configHandler.ruleAppliesToMob(rule, entityData)) {
                continue;
            }

            final String spawnTypeRaw = rule.get(ConfigConstants.Lords.SPAWN_TYPE).getAsString();
            // TODO преждевременная проверка LordSpawnType, чтобы не выполнять ненужный код для неподходящих режимов
            final LordSpawnType spawnType = LordSpawnType.fromJson(spawnTypeRaw);

            final String spawnTypeRuleName = rule.get(ConfigConstants.Lords.SPAWN_TYPE_RULE).getAsString();
            final JsonObject spawnTypeRule = LordsConfigHandler_NEW.getSpawnTypeRule(spawnTypeRuleName, spawnType);
            if (spawnTypeRule == null || spawnTypeRule.entrySet().isEmpty()) {
                continue;
            }

            // С наибольшей вероятностью, спавн моба будет отменён, чтобы увеличить счётчик и заспавнить лорда потом (режим 'COMPRESSION')
            boolean canceledByCompression = false;
            boolean skip = false;

            // Бан по расстоянию (второй метод) не должен отменять результаты сжатия
//            final NBTTagCompound persistent = playerData.persistent;
//            final NBTTagCompound persistent = playerData.getPersistentNBT();
//            if (persistent.hasKey(NEXT_MOB_WILL_BE_LORD_TAG)) {
            if (playerData.hasKeyInPersistentNBT(nbt -> nbt.hasKey(NEXT_MOB_WILL_BE_LORD_TAG))) {
//                if (persistent.getCompoundTag(NEXT_MOB_WILL_BE_LORD_TAG).hasKey(mobID)) {
                if (playerData.hasKeyInPersistentNBT(nbt -> nbt.getCompoundTag(NEXT_MOB_WILL_BE_LORD_TAG).hasKey(mobID))) {
//                    if (persistent.getCompoundTag(NEXT_MOB_WILL_BE_LORD_TAG).getBoolean(mobID)) {
                    if (playerData.readFromPersistentNBT(nbt -> nbt.getCompoundTag(NEXT_MOB_WILL_BE_LORD_TAG).getBoolean(mobID))) {
                        skip = true;
//                        persistent.getCompoundTag(NEXT_MOB_WILL_BE_LORD_TAG).setBoolean(mobID, false);
//                        CachedPlayerData.addNBTTagToSyncWaitingStorage(playerData, NEXT_MOB_WILL_BE_LORD_TAG);
                        playerData.writePersistentNBT(nbt -> {
                            nbt.getCompoundTag(NEXT_MOB_WILL_BE_LORD_TAG).setBoolean(mobID, false);
                        });
                    }
                }
            }

            if (spawnType == LordSpawnType.COMPRESSION && !skip) {
                if (debug) { System.out.println("The spawn type is " + LordSpawnType.COMPRESSION); }
                final int mobsAmountToLord = getMobsAmountToLord(rule, spawnTypeRule, entityData, mobID, world, playerData);
                canceledByCompression = isCanceledByCompression(mobsAmountToLord, entityData, mobID, playerData);
            }

            // Сохранить правило на будущее, чтобы потом не вычислять его условия снова
            if (!canceledByCompression) {
                lordRuleForMobs.put(
                        EntityKey.getKey(entityData),
                        name
                );
            }

            // Применяется первое подходящее правило из перебора всех правил в конфиге
            return !canceledByCompression;
        }

        if (debug) { System.out.println("True! (Keep this entity)"); }
        return true;
    }

    public static LordSpawnInputData processLordSpawnSECOND(
            final EntityLiving mob, final String mobID, final World world,
            final @Nullable EntityPlayer targetPlayer,
            final @Nullable RaidSpecificLordConfig raidSpecificLordConfig
    ) {

//        if (mob.getEntityData().hasKey(AbilityMinions.MINION_NBT_TAG)) {
//            return null;
//        }

        if (debug) { System.out.println("processLordSpawnSECOND (1/2)"); }
        String ruleName = lordRuleForMobs.get(EntityKey.getKey(mob));

        final JsonObject config = LordsConfigHandler_NEW.getNaturalSpawnConfig();

        if (ruleName == null) {
//            final JsonObject config = getNaturalSpawnConfig();
//            if (config == null) {
//                return null;
//            }
            for (final Map.Entry<String, JsonElement> entry : config.entrySet()) {
                final String name = entry.getKey();
                final JsonObject rule = entry.getValue().getAsJsonObject();

//                String mobListName = entry.getValue().getAsJsonObject().get("Mob list").getAsString();
//                if (!isMobInList(mobID, mobListName)) {
//                    continue;
//                }
//
//                if (entry.getValue().getAsJsonObject().has("Conditions")) {
//                    boolean conditionsPassed = checkConditions(entry.getValue().getAsJsonObject().get("Conditions").getAsJsonObject(), mob);
//                    if (!conditionsPassed) {
//                        continue;
//                    }
//                }

                if (!configHandler.ruleAppliesToMob(rule, mob)) {
                    continue;
                }

                ruleName = name;
                break;
            }
        }

        if (ruleName == null) {
            return null;
        }
//        return processLordSpawnSECOND(mob, mobID, world, targetPlayer, ruleName, raidSpecificLordConfig);

        return new LordSpawnInputData(
//                getNaturalSpawnConfig().get(ruleName).getAsJsonObject()
                config.get(ruleName).getAsJsonObject()
        );
    }

//    public static CustomMobLord processLordSpawnSECOND(EntityLiving mob, String mobID, World world,
//                                                       @Nullable EntityPlayer targetPlayer,
//                                                       String ruleName,
//                                                       @Nullable RaidSpecificLordConfig raidSpecificLordConfig
//    ) {
//        if (debug) { System.out.println("processLordSpawnSECOND (search for rule by name)"); }
//
//        return processLordSpawnSECOND(mob, mobID, world, targetPlayer,
//                getNaturalSpawnConfig().get(ruleName).getAsJsonObject(),
//                raidSpecificLordConfig
//        );
//
//    }

    public static CustomMobLord processLordSpawnSECOND(
            final EntityLiving mob, final String mobID, final World world,
            final @Nullable String spawnTypeRuleName,
            final @Nullable CachedPlayerData targetPlayerData,
            final LordSpawnInputData inputData,
            final @Nullable RaidSpecificLordConfig raidSpecificLordConfig
    ) {
//        System.out.println("Hide lord data? " + inputData.hideLordData + " || Show particles? " + inputData.showParticlesWhenDataHidden); // TODO remove debug
        return processLordSpawnSECOND(
                mob, mobID, world,
                spawnTypeRuleName == null ? null : LordsConfigHandler_NEW.getSpawnTypeRule(spawnTypeRuleName, inputData.spawnType),
                targetPlayerData, inputData, raidSpecificLordConfig
        );
    }

    private static CustomMobLord processLordSpawnSECOND(
            final EntityLiving mob, final String mobID, final World world,
            final @Nullable JsonObject spawnTypeRule,
//                                                       @Nullable EntityPlayer targetPlayer,
            final @Nullable CachedPlayerData targetPlayerData,
//                                                       String ruleName,
//                                                       final JsonObject ruleConfig, // TODO custom input data
            final LordSpawnInputData inputData,
            final @Nullable RaidSpecificLordConfig raidSpecificLordConfig
    ) {
//        System.out.println("Hide lord data? " + inputData.hideLordData + " || Show particles? " + inputData.showParticlesWhenDataHidden); // TODO remove debug
        if (debug) { System.out.println("processLordSpawnSECOND (2/2)"); }
//        final JsonObject config = getNaturalSpawnConfig();
//        final JsonObject ruleConfig = getNaturalSpawnConfig().get(ruleName).getAsJsonObject();

//        // TODO remove
//        System.out.println("VERY IMPORTANT MESSAGE");
//        System.out.println("The ruleConfig is: " + ruleConfig);

        if (inputData == null) {
            return null;
        }

        boolean allowLord = false;
        boolean bypassFarCheck = false;
        // Рейдовым мобам не нужна дополнительная проверка на близость к игроку
        if (mob.getEntityData().hasKey(RAID_MOB_CONFIG_MIX)) {
            bypassFarCheck = true;
        }
        boolean banCauseTooFar = false;
        int failedAttempts = 0;

        LordSpawnType spawnType;
        LordLevelMode levelMode;
        float multipliedAmountToSpawn = 0F;
        float multipliedAmountToLevel = 1F;

        // Моб уже обработан раньше и стал лордом
        if (mob.getEntityData().hasKey(COMPRESSED_LORD_NBT_TAG)) {
            // Сделать моба лордом
            allowLord = true;
            spawnType = LordSpawnType.COMPRESSION;
        }

        else {
//            String spawnTypeRaw = ruleConfig.get("Spawn type").getAsString();
            spawnType = inputData.spawnType;

            float multiplierSpawn = 1.0F;

            JsonObject configSpawnType;

            // Условие, которое может сработать только для рейдовых мобов.
            // Для рейдовых мобов компрессия работает иначе // TODO как именно?
            if (spawnType == LordSpawnType.COMPRESSION) {
//                boolean isCompressedLord = !getCanceledByCompression(ruleConfig, mob, mobID, world, targetPlayer);
//                int mobsAmountToLord = getMobsAmountToLord(inputData, mob, mobID, world, targetPlayerData);
                final int mobsAmountToLord = getMobsAmountToLord(inputData, spawnTypeRule, EntityLivingDataProvider.getProvider(mob), mobID, world, targetPlayerData);
                multipliedAmountToSpawn = mobsAmountToLord;
//                System.out.println("IMPORTANT! multipliedAmountToSpawn is " + multipliedAmountToSpawn); // TODO remove
                boolean isCompressedLord = !isCanceledByCompression(mobsAmountToLord, EntityLivingDataProvider.getProvider(mob), mobID, targetPlayerData);
                if (isCompressedLord) {
                    allowLord = true;
                    bypassFarCheck = true;
                }
            }

            else if (spawnType == LordSpawnType.CHOSEN) {
                if (debug) { System.out.println("The spawn type is 'CHOSEN'"); }
                try {
                    // DOTO ниже - заменить старую местную систему множителей на универсальную (уже сделано)
//                    configSpawnType = getSpawnTypeChosen();
                    configSpawnType = LordsConfigHandler_NEW.getSpawnTypeRule(inputData.spawnRuleName, spawnType);
                    byte chanceFromConfig = configSpawnType.get(ConfigConstants.Lords.MODE_CHOSEN_CHANCE).getAsByte();
                    if (chanceFromConfig < 0) {
                        chanceFromConfig = (byte) (chanceFromConfig * -1);}
                    if (chanceFromConfig > 100) {
                        chanceFromConfig = 100;}
//                    byte chanceCap = configSpawnType.get("Chance cap").getAsByte();
//                    if (chanceCap < 0) {
//                        chanceCap = (byte) (chanceCap * -1);}
//                    if (chanceCap > 100) {
//                        chanceCap = 100;}
//                    if (debug) { System.out.println("The chance cap: " + chanceCap); }

//                    if (configSpawnType.has("Multipliers: Spawn") && targetPlayerData != null) {
//                        JsonArray multipliersForSpawn = configSpawnType.get("Multipliers: Spawn").getAsJsonArray();
//                        for (JsonElement element : multipliersForSpawn) {
//                            String multiplierConfigName = element.getAsString();
//                            if (debug) { System.out.println("Name of a multiplier config: " + multiplierConfigName); }
//                            JsonObject multiplierConfig = getMultiplierConfig(multiplierConfigName);
//                            if (multiplierConfig != null) {
//
//                                if (multiplierConfig.has("Conditions")) {
//                                    if (!checkConditions(multiplierConfig.get("Conditions").getAsJsonObject(), mob)) {
//                                        continue;
//                                    }
//                                }
//
//                                if (multiplierConfig.has("Scale by Difficulty")) {
//                                    multiplierSpawn = scaleMobsCount(multiplierSpawn, ScaleMobsCount.EnumScaleMode.DIFFICULTY,
//                                            multiplierConfig.get("Scale by Difficulty").getAsJsonObject(), targetPlayerData, world);
//                                }
//
//                                if (multiplierConfig.has("Scale by Time")) {
//                                    multiplierSpawn = scaleMobsCount(multiplierSpawn, ScaleMobsCount.EnumScaleMode.TIME,
//                                            multiplierConfig.get("Scale by Time").getAsJsonObject(), targetPlayerData, world);
//                                }
//
//                            } else {
//                                if (debug) { System.out.println("This multiplier is null!"); }
//                            }
//                        }
//                        if (debug) { System.out.println("Multiplier for spawn is: " + multiplierSpawn); }
//                    }

                    final @Nullable JsonArray multipliers = configSpawnType.get(Multipliers.getMultipliersParameterName("Chance")).getAsJsonArray();
                    if (multipliers != null && multipliers.size() >= 1) {
                        multiplierSpawn = IntFromFloatPlusOne.getIntFromDouble(
                                Multipliers.getMultiplierFromJsonRule(
                                        multipliers,
                                        EntityLivingDataProvider.getProvider(mob),
                                        Multipliers.MODE_LORD
                                )
                        );
                    }

//                    boolean invalidValue = false;
//                    float chance = chanceFromConfig * multiplierSpawn;
                    float chance = Math.max(0,
                            Math.min(100, chanceFromConfig * multiplierSpawn)
                    );
//                    if (chance > chanceCap) {
//                        if (debug) { System.out.println("A chance " + chance + " is more than cap " + chanceCap); }
//                        chance = chanceCap;
//                        invalidValue = true;
//                    }
//                    if (chance > 100) {
//                        if (debug) { System.out.println("A chance " + chance + " is more than 100%"); }
//                        chance = 100;
//                        invalidValue = true;
//                    }
//                    if (!invalidValue) {
////                        chance = (byte) chance;
//                        chance = (byte) ( (chance) +
//                                (BacchanalianMobs.random.nextInt(100) < (chance - (byte) chance) * 100 ? 1 : 0) );
//                    }
                    chance = IntFromFloatPlusOne.getIntFromFloat(chance, BacchanalianMobs.random);

                    allowLord = BacchanalianMobs.random.nextInt(100) < chance;
                    multipliedAmountToSpawn = chance;
//                    banCauseTooFar = false;
//                    failedAttempts = 0;

//                    if (debug) { System.out.println("Allow lord? " + allowLord + " Ban cause too far? " + banCauseTooFar); }

//                    if (allowLord && !banCauseTooFar) {
//                        // TODO сделать моба лордом
//                    }

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            else {
                // TODO ???
                spawnType = LordSpawnType.DEFAULT;
            }
        }

        if (!allowLord) {
            return null;
        }

        if (allowLord && !bypassFarCheck) {

            if (targetPlayerData == null) {
                banCauseTooFar = false;

            } else {
                try {
                    int preferredDistance = LordsConfigHandler_NEW.getSpawnTypeChosen().get("Preferred distance to player").getAsInt();
//                    if (mob.getDistanceSq(targetPlayerData) > preferredDistance * preferredDistance) {
                    if (mob.getDistanceSq(targetPlayerData.position) > preferredDistance * preferredDistance) {

//                        LordPreferredDistanceStorage storage = getStorageForPlayer(targetPlayerData.getName(), (short) mob.dimension, mobID, PREFERRED_DISTANCE_FOR_LORDS);
                        final LordPreferredDistanceStorage storage = getStorageForPlayer(targetPlayerData.name, (short) mob.dimension, mobID, PREFERRED_DISTANCE_FOR_LORDS);
                        storage.failedAttempts += 1;
                        if (storage.failedAttempts > LordsConfigHandler_NEW.getSpawnTypeChosen().get("Give up limit for Preferred distance").getAsInt()) {
                            if (debug) { System.out.println("Give up"); }
                            storage.failedAttempts = 0;
                            failedAttempts = 0;
                            banCauseTooFar = false;
                        } else {
                            banCauseTooFar = true;
                            failedAttempts = storage.failedAttempts;
                        }

                    }

                } catch (Exception e) {
                    if (debug) {
                        e.printStackTrace();
                    }
                }
            }

            if (banCauseTooFar) {
                if (debug) { System.out.println("This mob was banned cause too far from target player"); }
//                NBTTagCompound playerNBT = getPersistent(targetPlayerData);
//                NBTTagCompound playerNBT = targetPlayerData.persistent;
//                NBTTagCompound playerNBT = targetPlayerData.getPersistentNBT();
//                if (!playerNBT.hasKey(PREFERRED_DISTANCES_LORD_NBT_TAG)) {
                if (!targetPlayerData.hasKeyInPersistentNBT(nbt -> nbt.hasKey(PREFERRED_DISTANCES_LORD_NBT_TAG))) {
                    NBTTagCompound preferredDistancesLordTag = new NBTTagCompound();
//                    playerNBT.setTag(PREFERRED_DISTANCES_LORD_NBT_TAG, preferredDistancesLordTag);
                    targetPlayerData.writePersistentNBT(nbt -> {
                        nbt.setTag(PREFERRED_DISTANCES_LORD_NBT_TAG, preferredDistancesLordTag);
                    });
                }

//                if (!playerNBT.getCompoundTag(PREFERRED_DISTANCES_LORD_NBT_TAG).hasKey(mobID)) {
                if (!targetPlayerData.hasKeyInPersistentNBT(nbt -> nbt.getCompoundTag(PREFERRED_DISTANCES_LORD_NBT_TAG).hasKey(mobID))) {
//                    playerNBT.getCompoundTag(PREFERRED_DISTANCES_LORD_NBT_TAG).setInteger(mobID, failedAttempts);
                    int finalFailedAttempts = failedAttempts;
                    targetPlayerData.writePersistentNBT(nbt -> {
                        nbt.getCompoundTag(PREFERRED_DISTANCES_LORD_NBT_TAG).setInteger(mobID, finalFailedAttempts);
                    });
                }

                // Бан по расстоянию не должен отменять результаты сжатия
                if (spawnType == LordSpawnType.COMPRESSION) {
//                    if (!playerNBT.hasKey(NEXT_MOB_WILL_BE_LORD_TAG)) {
                    if (!targetPlayerData.hasKeyInPersistentNBT(nbt -> nbt.hasKey(NEXT_MOB_WILL_BE_LORD_TAG))) {
                        NBTTagCompound tag = new NBTTagCompound();
//                        playerNBT.setTag(NEXT_MOB_WILL_BE_LORD_TAG, tag);
                        targetPlayerData.writePersistentNBT(nbt -> {
                            nbt.setTag(NEXT_MOB_WILL_BE_LORD_TAG, tag);
                        });
                    }
//                    if (!playerNBT.getCompoundTag(NEXT_MOB_WILL_BE_LORD_TAG).hasKey(mobID)) {
                    if (!targetPlayerData.hasKeyInPersistentNBT(nbt -> nbt.getCompoundTag(NEXT_MOB_WILL_BE_LORD_TAG).hasKey(mobID))) {
//                        playerNBT.getCompoundTag(NEXT_MOB_WILL_BE_LORD_TAG).setBoolean(mobID, true);
                        targetPlayerData.writePersistentNBT(nbt -> {
                            nbt.getCompoundTag(NEXT_MOB_WILL_BE_LORD_TAG).setBoolean(mobID, true);
                        });
                    }
                }

                // TODO ???
                return null;
            }

        }

        // DOTO ниже - заменить старую местную систему множителей на универсальную
        byte lordLevel = 0;
//        float multiplierLevel = 1.0F;
        double multiplierLevel = 1.0D;

//        if (ruleConfig.has("Multipliers: Level")) {
        if (!inputData.multipliersForLevel.isEmpty()) {
////            JsonArray multipliersConfigForLevel = ruleConfig.get("Multipliers: Level").getAsJsonArray();
//            for (String element : inputData.multipliersForLevel) {
//                JsonObject multiplierConfig = getMultiplierConfig(element);
//                if (multiplierConfig != null) {
//
//                    if (multiplierConfig.has("Conditions")) {
//                        if (!checkConditions(multiplierConfig.get("Conditions").getAsJsonObject(), mob)) {
//                            continue;
//                        }
//                    }
//
//                    if (multiplierConfig.has("Scale by Difficulty")) {
//                        multiplierLevel = scaleMobsCount(multiplierLevel, ScaleMobsCount.EnumScaleMode.DIFFICULTY,
//                                multiplierConfig.get("Scale by Difficulty").getAsJsonObject(), targetPlayerData, world);
//                    }
//
//                    if (multiplierConfig.has("Scale by Time")) {
//                        multiplierLevel = scaleMobsCount(multiplierLevel, ScaleMobsCount.EnumScaleMode.TIME,
//                                multiplierConfig.get("Scale by Time").getAsJsonObject(), targetPlayerData, world);
//                    }
//
//                }
//            }
//            if (debug) { System.out.println("Multiplier for level is: " + multiplierLevel); }
//            multipliedAmountToLevel = multiplierLevel;

            for (final String multiplierName : inputData.multipliersForLevel) {
                multiplierLevel *= Multipliers.getSingleMultiplier(multiplierName, EntityLivingBaseDataProvider.getProvider(mob), Multipliers.MODE_LORD);
            }
        }

//        String levelModeRaw = ruleConfig.get("Level mode").getAsString();
//        levelMode = LordLevelMode.fromJson(levelModeRaw);
        if (debug) { System.out.println("Level mode is: " + inputData.levelMode); }
        switch (inputData.levelMode) {
            case TRUE_RANDOM:
                lordLevel = (byte) (BacchanalianMobs.random.nextInt(MAX_LORD_LEVEL) + 1);

                // TODO remove debug
//                if (lordLevel > MAX_LORD_LEVEL) {
//                    for (EntityPlayer player : mob.world.playerEntities) {
//                        player.sendMessage(new TextComponentString("WRONG WORK WITH RANDOM!!!"));
//                    }
//                }

                break;

            case RANDOM_SCALED:
//                JsonObject randomScaledConfig = getRandomScaledLevelSelection(); // DOTO брать не централизованно, а из конкретного правила
                final JsonObject randomScaledConfig = LordsConfigHandler_NEW.getLevelModeRule(inputData.levelMode, inputData.levelRuleName);
                for (byte i = MAX_LORD_LEVEL; i > 1; i--) {
                    try {
                        double basicValueForHighestLevel = randomScaledConfig.get("Level " + i).getAsDouble();
                        double scaledValueForHighestLevel = basicValueForHighestLevel * multiplierLevel; // TODO
                        int result = (int) scaledValueForHighestLevel;
                        byte additionalResult = BacchanalianMobs.random.nextInt(100) <
                                ( (int) ((scaledValueForHighestLevel - result) * 100) )
                                ? (byte) 1 : (byte) 0;
                        if (debug) { System.out.println("Chance from config: " + basicValueForHighestLevel
                                + " || multiplier: " + multiplierLevel + " || result: " + result + " || additional result: " + additionalResult); }
                        result += additionalResult;
                        if (BacchanalianMobs.random.nextInt(100) < result) {
                            lordLevel = i;
                            break;
                        } else {
                            if (debug) { System.out.println("Random Scaled level selection: a level " + i
                                    + " was failed (roll is failed for chance " + result + ")"); }
                        }

                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }

                if (lordLevel <= 0) {
                    lordLevel = 1;
                }

                if (debug) { System.out.println("Lord level after a Random Scaled level selection mode: " + lordLevel); }
                break;

            case LINEAR:
//                JsonObject linearConfig = getLinearLevelSelection();
                JsonObject linearConfig = LordsConfigHandler_NEW.getLevelModeRule(inputData.levelMode, inputData.levelRuleName);
                double basicValue = linearConfig.get("Basic value").getAsFloat();
                double resultFloat = basicValue * multiplierLevel;
//                int result = ((int) resultFloat)
//                        + ( linearConfig.get("Remainder is chance to +1").getAsBoolean()
//                        ? ( BacchanalianMobs.random.nextInt(100) < (resultFloat - ((int) resultFloat)) ? 1 : 0 )
//                        : 0 );
                int result = (int) resultFloat;
                if (linearConfig.get("Remainder is chance to +1").getAsBoolean()) {
                    if (BacchanalianMobs.random.nextInt(100) < (int) (100 * (resultFloat - result)) ) {
                        result += 1;
                    }
                }
                lordLevel = (byte) Math.min(result, MAX_LORD_LEVEL);
                if (debug) { System.out.println("Scaled result for level: " + result + ", final level: " + lordLevel); }
                break;

            default:
//                try {
//                    levelMode = LordLevelMode.fromJson(
//                            getNaturalSpawnConfig().get("DEFAULT").getAsJsonObject().get("Level mode").getAsString()
//                    );
//                } catch (Exception e) {
//                    levelMode = LordLevelMode.DEFAULT;
//                    e.printStackTrace();
//                }
                levelMode = LordLevelMode.DEFAULT;
                break;
        }

//        boolean enableDynamicCompression = false;
//        String dynamicCompressionRule = null;
//        try {
//            enableDynamicCompression = ruleConfig.get("Dynamic Conpression").getAsBoolean();
//            dynamicCompressionRule = ruleConfig.get("Dynamic Compression rule").getAsString();
//        } catch (Exception e) {
//            e.printStackTrace();
//        }

        // TODO local variable is redundant
        boolean enableDynamicCompression = inputData.dynamicCompressionEnabled;
        String dynamicCompressionRule = inputData.dynamicCompressionRule;

        if (debug) { System.out.println("Make a lord data for this natural spawn"); }
//        makeRandomLord(mob, lordLevel, targetPlayer, spawnType, levelMode);
//        System.out.println("Hide lord data? " + inputData.hideLordData + " || Show particles? " + inputData.showParticlesWhenDataHidden); // TODO remove debug
        return makeLordData(mob, lordLevel, targetPlayerData, spawnType, inputData.levelMode, multipliedAmountToLevel, multipliedAmountToSpawn,
                inputData.hideLordData, inputData.showParticlesWhenDataHidden,
                enableDynamicCompression, dynamicCompressionRule, raidSpecificLordConfig);
    }

//    private static int getMobsAmountToLord(JsonObject ruleConfig, EntityLiving mob, String mobID, World world, @Nullable EntityPlayer targetPlayer) {

    private static int getMobsAmountToLord(
            final JsonObject ruleConfig, final JsonObject compressionRule,
            final EntityLivingDataProvider mob, final String mobID, final World world, final @Nullable EntityPlayerDataProvider targetPlayer
    ) {
        return getMobsAmountToLord(
                new LordSpawnInputData(ruleConfig),
//                mob, mobID, world, targetPlayer
//                mob, mobID, world, new CachedPlayerData(targetPlayer)
//                mob, mobID, world, CachedPlayerData.getDataForPlayer(targetPlayer)
//                mob, mobID, world, targetPlayer
                compressionRule, mob, mobID, world, targetPlayer
        );
    }

//    private static int getMobsAmountToLord(LordSpawnInputData inputData, EntityLiving mob, String mobID, World world, @Nullable EntityPlayer targetPlayer) {
    private static int getMobsAmountToLord(
//            final LordSpawnInputData inputData, final EntityLiving mob, final String mobID, final World world, final @Nullable CachedPlayerData targetPlayerData
            final LordSpawnInputData inputData, final @Nullable JsonObject compressionRule, final EntityLivingDataProvider mob, final String mobID, final World world,
            final @Nullable EntityPlayerDataProvider targetPlayerData
    ) {
        JsonObject compressionConfig = LordsConfigHandler_NEW.getSpawnTypeCompressionConfig();

//        int canceledMobsRaw = compressionConfig.get("Canceled mobs before lord").getAsInt();
        int canceledMobsRaw;
        if (compressionRule != null) {
            canceledMobsRaw = compressionRule.get(ConfigConstants.Lords.CANCELED_MOBS_PARAMETER_NAME).getAsInt();
        } else {
            canceledMobsRaw = ConfigConstants.Lords.COMPRESSION_DEFAULT_CANCELED_MOBS_COUNT;
        }
        if (debug) { System.out.println("Canceled mobs raw count: " + canceledMobsRaw); }
        int canceledMobs = 0;

//        if (!inputData.multipliersForSpawn.isEmpty() && targetPlayerData != null) { // Невозможно применить множители без игрока
//
//            float mult = 1F;
//            for (String element : inputData.multipliersForSpawn) {
//                JsonObject multiplierConfigForSpawn = getMultiplierConfig(element);
//                if (multiplierConfigForSpawn != null) {
//
//                    if (multiplierConfigForSpawn.has("Conditions")) {
////                        if (!checkConditions(multiplierConfigForSpawn.get("Conditions").getAsJsonObject(), mob)) {
//                        // Для проверки этих условий передаётся игрок
//                        if (!checkConditions(multiplierConfigForSpawn.get("Conditions").getAsJsonObject(), targetPlayerData, true)) {
//                            continue;
//                        }
//                    }
//
//                    if (multiplierConfigForSpawn.has("Scale by Difficulty")) {
//                        mult = scaleMobsCount(mult, ScaleMobsCount.EnumScaleMode.DIFFICULTY,
//                                multiplierConfigForSpawn.get("Scale by Difficulty").getAsJsonObject(), targetPlayerData, world);
//                    }
//
//                    if (multiplierConfigForSpawn.has("Scale by Time")) {
//                        mult = scaleMobsCount(mult, ScaleMobsCount.EnumScaleMode.TIME,
//                                multiplierConfigForSpawn.get("Scale by Time").getAsJsonObject(), targetPlayerData, world);
//                    }
//
//                }
//            }
//
////                    float canceledMobsFloat = canceledMobs * mult; // НАОБОРОТ! Чем выше сложность, тем меньше мобов нужно отменить!
//            float canceledMobsFloat = (float) canceledMobsRaw / mult;
//            canceledMobs = ((int) canceledMobsFloat) +
//                    ( BacchanalianMobs.random.nextInt(100) <
//                            (int) (100 * (canceledMobsFloat - ((int) canceledMobsFloat)))
//                            ? 1 : 0 );
////            int minimumCanceled = compressionConfig.get("Minimum canceled").getAsInt();
////            int maximumCanceled = compressionConfig.get("Maximum canceled").getAsInt();
////            if (canceledMobs > maximumCanceled) {
////                canceledMobs = maximumCanceled;
////            }
////            if (canceledMobs < minimumCanceled) {
////                canceledMobs = minimumCanceled;
////            }
//            if (debug) { System.out.println("Canceled mobs count after scaling: " + canceledMobs); }
//        }

        if (compressionRule != null) {
            canceledMobs = IntFromFloatPlusOne.getIntFromDouble(
                    canceledMobs *
                    Multipliers.getMultiplierFromJsonRule(compressionRule, ConfigConstants.Lords.CANCELED_MOBS_PARAMETER_NAME, mob)
            );
        }

        if (canceledMobs <= 0) {
            if (debug) { System.out.println("Use the raw value"); }
            canceledMobs = canceledMobsRaw;
        }

        return canceledMobs;
    }

//    private static boolean isCanceledByCompression(int canceledMobsToLord, EntityLiving mob, String mobID, @Nullable EntityPlayer targetPlayer) {

//    private static boolean isCanceledByCompression(final int canceledMobsToLord, final EntityLiving mob, final String mobID, final @Nullable EntityPlayer targetPlayer) {
//    private static boolean isCanceledByCompression(
//            final int canceledMobsToLord, final EntityLivingDataProvider mob, final String mobID, final @Nullable EntityPlayerDataProvider targetPlayer
//    ) {
////        return isCanceledByCompression(canceledMobsToLord, mob, mobID, new CachedPlayerData(targetPlayer));
//        return isCanceledByCompression(canceledMobsToLord, mob, mobID, targetPlayer);
//    }

//    private static boolean isCanceledByCompression(int canceledMobsToLord, EntityLiving mob, String mobID, @Nullable CachedPlayerData targetPlayerData) {
    private static boolean isCanceledByCompression(
            final int canceledMobsToLord, final EntityLivingDataProvider mob, final String mobID, final @Nullable EntityPlayerDataProvider targetPlayerData
    ) {
        /**
         * TODO
         * ВЕСЬ КОД НИЖЕ СТОИТ ПЕРЕНЕСТИ В ДРУГОЙ МЕТОД
         * TODO №2 Зачем?
         */

        boolean canceledByCompression = false;

        int newCount;
//        LordCompressionStorage storage;
        final LordCompressionStorage storage;

        boolean noPlayer = targetPlayerData == null;
        if (!noPlayer) {
            if (debug) { System.out.println("Target player: " + targetPlayerData); }

////            NBTTagCompound playerNBT = getPersistent(targetPlayerData);
////            NBTTagCompound playerNBT = targetPlayerData.persistent;
//            NBTTagCompound playerNBT = targetPlayerData.getPersistentNBT();
//            if (!playerNBT.hasKey(LORD_COMPRESSION_NBT_TAG)) {
//                NBTTagCompound lordCompressionTag = new NBTTagCompound();
//                playerNBT.setTag(LORD_COMPRESSION_NBT_TAG, lordCompressionTag);
//            }
//            if (!playerNBT.getCompoundTag(LORD_COMPRESSION_NBT_TAG).hasKey(mobID)) {
//                playerNBT.getCompoundTag(LORD_COMPRESSION_NBT_TAG).setInteger(mobID, 0);
//            }
            targetPlayerData.writePersistentNBT(nbt -> {
                if (!nbt.hasKey(LORD_COMPRESSION_NBT_TAG)) {
                    NBTTagCompound lordCompressionTag = new NBTTagCompound();
                    nbt.setTag(LORD_COMPRESSION_NBT_TAG, lordCompressionTag);
                }
                if (!nbt.getCompoundTag(LORD_COMPRESSION_NBT_TAG).hasKey(mobID)) {
                    nbt.getCompoundTag(LORD_COMPRESSION_NBT_TAG).setInteger(mobID, 0);
                }
            });

//            storage = getStorageForPlayer(targetPlayerData.getName(), (short) mob.dimension, mobID, MOB_TYPES_TO_LORD_COMPRESSION);
//            storage = getStorageForPlayer(targetPlayerData.getCustomName(), (short) mob.getDimensionID(), mobID, MOB_TYPES_TO_LORD_COMPRESSION);
            final LordCompressionStorage gottenStorage = getStorageForPlayer(
                    targetPlayerData.getCustomName(), (short) mob.getDimensionID(), mobID, MOB_TYPES_TO_LORD_COMPRESSION
            );
            if (gottenStorage == null) {
//                storage = new LordCompressionStorage(targetPlayerData.getName(), (short) mob.dimension, mobID, 0);
                storage = new LordCompressionStorage(targetPlayerData.getCustomName(), (short) mob.getDimensionID(), mobID, 0);
                MOB_TYPES_TO_LORD_COMPRESSION.add(storage);
            } else {
                storage = gottenStorage;
            }

            storage.canceledMobsCount += 1;
//            playerNBT.getCompoundTag(LORD_COMPRESSION_NBT_TAG).setInteger(mobID, storage.canceledMobsCount); // TODO разные измерения - стоит ли???
            targetPlayerData.writePersistentNBT(nbt -> {
                nbt.getCompoundTag(LORD_COMPRESSION_NBT_TAG).setInteger(mobID, storage.canceledMobsCount);
            });
            newCount = storage.canceledMobsCount;

        }
        // Нет ближайшего игрока, который был бы целевым - единое хранилище данных для всех мобов на сервере
        else {
            if (debug) { System.out.println("No target player!"); }

//                    if (!MOB_TYPES_TO_LORD_COMPRESSION_NO_PLAYER.containsKey(mobID)) {
//                        MOB_TYPES_TO_LORD_COMPRESSION_NO_PLAYER.put(mobID, 0);
//                    }
            storage = anyStorageForMob(MOB_TYPES_TO_LORD_COMPRESSION_NO_PLAYER, mobID, (short) mob.getDimensionID());
//                    newCount = storage.canceledMobsCount + 1;
            storage.canceledMobsCount += 1;
            newCount = storage.canceledMobsCount;

        }

        if (debug) { System.out.println("Count: " + newCount); }

        // Моб становится лордом
        if (newCount > canceledMobsToLord) {
            // Обнулить данные, применить лорда к мобу
            if (debug) { System.out.println("Make a lord data with the compression mode! Canceled mobs before: " + (newCount - 1)); }
//            mob.getEntityData_Actual().setInteger(COMPRESSED_LORD_NBT_TAG, newCount - 1);
            mob.writeEntityNBT(nbt -> {
                nbt.setInteger(COMPRESSED_LORD_NBT_TAG, newCount - 1);
            });
            storage.canceledMobsCount = 0;
            if (targetPlayerData != null) {
//                getPersistent(targetPlayerData).getCompoundTag(LORD_COMPRESSION_NBT_TAG).setInteger(mobID, 0);
//                targetPlayerData.persistent.getCompoundTag(LORD_COMPRESSION_NBT_TAG).setInteger(mobID, 0);
//                targetPlayerData.getPersistentNBT().getCompoundTag(LORD_COMPRESSION_NBT_TAG).setInteger(mobID, 0);
                targetPlayerData.writePersistentNBT(nbt -> {
                    nbt.getCompoundTag(LORD_COMPRESSION_NBT_TAG).setInteger(mobID, 0);
                });
            }
        }
        else {
            if (debug) { System.out.println("This mob: " + mob + " was canceled by the compression"); }
            canceledByCompression = true;
        }

        return canceledByCompression;
    }
}