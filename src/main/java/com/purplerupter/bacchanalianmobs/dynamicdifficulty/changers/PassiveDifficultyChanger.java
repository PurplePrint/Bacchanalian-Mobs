package com.purplerupter.bacchanalianmobs.dynamicdifficulty.changers;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.purplerupter.bacchanalianmobs.dynamicdifficulty.DynamicDifficulty;
import com.purplerupter.bacchanalianmobs.dynamicdifficulty.objects.DifficultyPointsTempStorage;
import com.purplerupter.bacchanalianmobs.dynamicdifficulty.passive.*;
import com.purplerupter.bacchanalianmobs.dynamicdifficulty.passive.effects.EffectsDifficulty;
import com.purplerupter.bacchanalianmobs.dynamicdifficulty.passive.items.PointsPerItems;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.*;
import java.util.logging.Logger;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;

import static com.purplerupter.bacchanalianmobs.dynamicdifficulty.utils.access.ChangeDifficultyPoints.changeDifficultyPointsPassive;
import static com.purplerupter.bacchanalianmobs.aaalib.config.util.defaultconfig.DefaultConfigCreator.createDefaultConfig;
import static com.purplerupter.bacchanalianmobs.aaalib.util.nbt.PlayerTag.getPersistent;

public class PassiveDifficultyChanger {
    public static final String PASSIVE_BONUSES_NBT_TAG = DynamicDifficulty.DIFFICULTY_NBT_PREFIX + "PassiveBonuses";

    private static PassiveDifficultyConfig passiveDifficultyConfig;
    private static File configPath;
    private static final String CONFIG_FILE_NAME = "Dynamic_Difficulty_PointsCost.json";
//    private final Effects effects;
    private final EffectsDifficulty effects;
    private static final Logger LOGGER = Logger.getLogger(PassiveDifficultyChanger.class.getName());

    private int tickCounter = 0;
    public static final int difficultyUpdateInterval = 600;

//    private static double pointsPerHealth;
//    private static double pointsPerDPS;
//    private static double pointsPerArmorDefense;
//    private static double pointsPerArmorToughness;
//    private static double pointsPerItems;
//    private static double pointsForEffectsLevel;
//    private static double pointsForEffectsDuration;
//    private static Map<String, Double> itemPointsMap;

    public static final Map<String, DifficultyPointsTempStorage> DIFFICULTY_POINTS_STORAGE = new HashMap<>();
    private static final int cleanUpTimerMax = 3;
    private int cleanUpTimerCurrent = 0;

    private static long timeStampInTicks = 0L;

//    private static final Map<String, Double> PassivePointsComposition = new HashMap<>();

    // TODO from config
//    public static final double maximumPointsValue = 1000.0;
//    public static final double maximumPointsValue = DifficultyConfig.pointsLimit;

//    public PassiveDifficultyChanger(Effects effects, File configDir) {
    public PassiveDifficultyChanger(EffectsDifficulty effects, File configDir) {
        configPath = new File(configDir, CONFIG_FILE_NAME);
        loadConfig(configPath);
        MinecraftForge.EVENT_BUS.register(this);
        this.effects = effects;
    }

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            tickCounter++;
//            currentTimestamp++;

            // 30 seconds = 600 ticks
            if (tickCounter >= difficultyUpdateInterval) {
                startPassiveDifficultyCalculationTask();
                tickCounter = 0;
            }
        }
    }

    private void startPassiveDifficultyCalculationTask() {
        if (passiveDifficultyConfig == null) {
            return;
        }

        // pointless?
        if (FMLCommonHandler.instance().getMinecraftServerInstance().getPlayerList().getCurrentPlayerCount() <= 0) {
            return;
        }

//        increaseLastPassiveCalculationTimestamp(difficultyUpdateInterval);

        for (EntityPlayerMP player : FMLCommonHandler.instance().getMinecraftServerInstance().getPlayerList().getPlayers()) {
            if (player == null || !player.isEntityAlive()) {
                return;
            }
            if (player.isCreative() || player.isSpectator()) {
                return;
            }

            String playerName = player.getName();

            initPointsStorageForPlayers(playerName);
            final DifficultyPointsTempStorage storage = DIFFICULTY_POINTS_STORAGE.get(playerName);

            if (storage == null) {
                return;
            }

            effects.calculateDataFromNBT(player, storage, player.world.getTotalWorldTime());
            timeStampInTicks = 0L;
            effects.clearNBT(player);

            storage.itemPointsMap = PointsPerItems.calculatePointsForInventory(player);
            if (storage.itemPointsMap != null) {
                calculatePointsPerItems(storage);
            }

            calculateAverageHealth(player, storage);
            calculateStatsArmor(player, storage);
            calculateMaximumDPS(player, storage);

            finishPassiveDifficultyCalculation(player, storage);
//            DynamicDifficulty.sendDifficultyPointsToClient(player);

            this.cleanUpTimerCurrent += 1;
            if (this.cleanUpTimerCurrent >= cleanUpTimerMax) {
                this.cleanUpTimerCurrent = 0;

                removeStoragesForOfflinePlayers();
            }
        }
    }

    public static void initPointsStorageForPlayers(String playerName) {
        if (!DIFFICULTY_POINTS_STORAGE.containsKey(playerName)) {
            DIFFICULTY_POINTS_STORAGE.put(
                    playerName,
                    new DifficultyPointsTempStorage()
            );
        }
    }

    private void calculatePointsPerItems(DifficultyPointsTempStorage storage) {
//        storage.pointsPerItems = 0.0;
        for (Double amount : storage.itemPointsMap.values()) {
            storage.pointsPerItems += amount;
        }
    }

    private void calculateAverageHealth(EntityPlayer player, DifficultyPointsTempStorage storage) {
        if (storage == null || passiveDifficultyConfig == null) {
            return;
        }

        List<Float> hpList = HPTracker.getListOfHP(player);
        if (hpList.isEmpty()) {
            float averageHP = player.getHealth();
            storage.pointsPerHealth = calculateDifficultyPoints(averageHP, passiveDifficultyConfig.PointsPerHealth);
//            player.sendMessage(new TextComponentString("HP has not changed in the last 30 seconds. Current HP: " + averageHP + " and points cost is: " + pointsPerHealth));
            return;
        }

        float sum = 0;
        for (float value : hpList) {
            sum += value;
        }
        float averageHP = sum / hpList.size();
        storage.pointsPerHealth = calculateDifficultyPoints(averageHP, passiveDifficultyConfig.PointsPerHealth);
//        player.sendMessage(new TextComponentString("Average HP in the last 30 seconds: " + averageHP + " and points cost is: " + pointsPerHealth));
        HPTracker.clearListOfHP(player);
    }

    private void calculateStatsArmor(EntityPlayer player, DifficultyPointsTempStorage storage) {
        if (storage == null || passiveDifficultyConfig == null) {
            return;
        }

        StatsArmorHandler.updateArmorStats(player);
        int defenseLevel = ArmorStats.getDefenseLevel(player.getName());
        int toughnessLevel = ArmorStats.getToughnessLevel(player.getName());
        storage.pointsPerArmorDefense = calculateDifficultyPoints(defenseLevel, passiveDifficultyConfig.PointsPerArmorDefense);
        storage.pointsPerArmorToughness = calculateDifficultyPoints(toughnessLevel, passiveDifficultyConfig.PointsPerArmorToughness);
//        player.sendMessage(new TextComponentString("Armor is " + defenseLevel + " // " + toughnessLevel + " and points cost is: " + pointsPerArmorDefense + " |/AND/| " + pointsPerArmorToughness));
    }

    private void calculateMaximumDPS(EntityPlayer player, DifficultyPointsTempStorage storage) {
        if (storage == null || passiveDifficultyConfig == null) {
            return;
        }

        double maximumDPS = MaximumDPS.getMaximumDPSValue(player);
//        String formattedMaximumDPS = DynamicDifficulty.df2.format(maximumDPS);
        storage.pointsPerDPS = calculateDifficultyPoints(maximumDPS, passiveDifficultyConfig.PointsPerDPS);
//        player.sendMessage(new TextComponentString("Strongest weapon in inventory has " + formattedMaximumDPS + " DPS and points cost is: " + pointsPerDPS));
    }

    private double calculateDifficultyPoints(double currentValue, PassiveDifficultyConfig.PointsConfig config) {
        if (currentValue < config.MinimumAmount) {
            return 0;
        }
        if (currentValue > config.MaximumAmount) {
            currentValue = config.MaximumAmount;
        }
        return currentValue / config.TargetAmount * config.Cost;
    }

    private void finishPassiveDifficultyCalculation(EntityPlayerMP player, DifficultyPointsTempStorage storage) {
        if (player == null || storage == null || passiveDifficultyConfig == null) {
            return;
        }

        NBTTagCompound persistentData = getPersistent(player);

        double totalPoints = storage.pointsForEffectsLevel + storage.pointsForEffectsDuration +
                storage.pointsPerItems +
                storage.pointsPerHealth + storage.pointsPerDPS + storage.pointsPerArmorDefense + storage.pointsPerArmorToughness;

        double passiveBonusPoints = 0;
        NBTTagCompound passiveBonuses = persistentData.getCompoundTag(PASSIVE_BONUSES_NBT_TAG);
        for (String key : passiveBonuses.getKeySet()) {
            passiveBonusPoints += passiveBonuses.getDouble(key);
        }
        if (debug) { System.out.println("Player " + player + " get " + passiveBonusPoints + " from all their passive bonuses."); }
        totalPoints += passiveBonusPoints;

//        double currentDifficultyPoints = persistentData.getDouble("PlayerDifficultyPoints");
//        persistentData.setDouble("PlayerDifficultyPoints", Math.min(currentDifficultyPoints + totalPoints, maximumPointsValue));
        changeDifficultyPointsPassive(player, totalPoints);

//        pointsForEffectsLevel = 0; pointsForEffectsDuration = 0;
//        pointsPerItems = 0;
//        pointsPerHealth = 0; pointsPerDPS = 0; pointsPerArmorDefense = 0; pointsPerArmorToughness = 0;
        storage.resetPoints();
    }

    // TODO что делает этот метод?
    @Deprecated
    public static void changeTimeInTicks(long timeStamp) {
        timeStampInTicks = timeStamp;
    }

    public static void addPointsForEffects(DifficultyPointsTempStorage storage, double forLevel, double forDuration) {
//        storage.pointsForEffectsLevel = forLevel;
//        storage.pointsForEffectsDuration = forDuration;
        storage.pointsForEffectsLevel += forLevel;
        storage.pointsForEffectsDuration += forDuration;
    }

    private void loadConfig(File configPath) {
        Gson gson = new Gson();
        if (!configPath.exists()) {
            createDefaultConfig(CONFIG_FILE_NAME, configPath);
        }
        try (FileReader reader = new FileReader(configPath)) {
            Type configType = new TypeToken<PassiveDifficultyConfig>() {}.getType();
            passiveDifficultyConfig = gson.fromJson(reader, configType);
            LOGGER.info("Config loaded successfully.");
        } catch (IOException e) {
            LOGGER.severe("Failed to load config: " + e.getMessage());
        }
    }

    private static void removeStoragesForOfflinePlayers() {
        final Set<String> onlinePlayers = new HashSet<>();

        for (EntityPlayer player : FMLCommonHandler.instance().getMinecraftServerInstance().getPlayerList().getPlayers()) {
            onlinePlayers.add(player.getName());
        }

        for (String ownerName : DIFFICULTY_POINTS_STORAGE.keySet()) {
            if (onlinePlayers.contains(ownerName)) {
                continue;
            } else {
                DIFFICULTY_POINTS_STORAGE.remove(ownerName);
            }
        }
    }

    public String addPassiveBonusPointsToPlayer(EntityPlayer player, String identifier, double value) {
        NBTTagCompound persistentData = getPersistent(player);
        if (persistentData == null) {
            return "Unable to add passive bonus: PersistentData is null!";
        }

        NBTTagCompound passiveBonuses;
        if (persistentData.hasKey(PASSIVE_BONUSES_NBT_TAG)) {
            passiveBonuses = persistentData.getCompoundTag(PASSIVE_BONUSES_NBT_TAG);
        } else {
            passiveBonuses = new NBTTagCompound();
            persistentData.setTag(PASSIVE_BONUSES_NBT_TAG, passiveBonuses);
        }

        if (passiveBonuses.hasKey(identifier)) {
            return "Unable to add passive bonus: identifier " + identifier +
                    " already exists and it is equals: " + passiveBonuses.getDouble(identifier);
        }

        passiveBonuses.setDouble(identifier, value);
//        player.sendMessage(new TextComponentString("Added passive bonus " + value + " with identifier " + identifier));
        return "Added passive bonus " + value + " with identifier " + identifier + " to player " + player.getName();
    }

    public String removePassiveBonusPointsFromPlayer(EntityPlayer player, String identifier) {
        NBTTagCompound persistentData = getPersistent(player);
        if (persistentData == null) {
            return "Unable to remove passive bonus: PersistentData is null";
        }

        if (persistentData.hasKey(PASSIVE_BONUSES_NBT_TAG)) {
            NBTTagCompound passiveBonuses = persistentData.getCompoundTag(PASSIVE_BONUSES_NBT_TAG);
            double amount = passiveBonuses.getDouble(identifier);
            passiveBonuses.removeTag(identifier);
//            player.sendMessage(new TextComponentString("Removed passive bonus with identifier " + identifier));
            return "Removed passive bonus with identifier " + identifier + " and amount " + amount + " for player " + player;

        } else {
            return "No 'PassiveBonuses' NBT tag for this player - nothing to remove";
        }
    }

    private static class PassiveDifficultyConfig {
        PointsConfig PointsPerHealth;
        PointsConfig PointsPerDPS;
        PointsConfig PointsPerArmorDefense;
        PointsConfig PointsPerArmorToughness;

        private static class PointsConfig {
            double MinimumAmount;
            double MaximumAmount;
            double Cost;
            double TargetAmount;
        }
    }

//    @SubscribeEvent
//    public void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
//        if (event.player == null) return;
//        NBTTagCompound persistentData = getPersistent(event.player);
//        if (persistentData == null) return;
//
//        if (!persistentData.hasKey(DynamicDifficulty.DIFFICULTY_POINTS_NBT_TAG)) {
//            persistentData.setDouble(DynamicDifficulty.DIFFICULTY_POINTS_NBT_TAG, 0D);
//        }
//    }
}
