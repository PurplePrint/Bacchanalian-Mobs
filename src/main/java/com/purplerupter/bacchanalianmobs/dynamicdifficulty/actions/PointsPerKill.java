package com.purplerupter.bacchanalianmobs.dynamicdifficulty.actions;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.purplerupter.bacchanalianmobs.aaalib.provider.entity.EntityLivingBaseDataProvider;
import com.purplerupter.bacchanalianmobs.aaalib.systems.multipliers.Multipliers;
import com.purplerupter.bacchanalianmobs.aaalib.systems.sequences.SequencesHandler;
import com.purplerupter.bacchanalianmobs.dynamicdifficulty.utils.access.ChangeDifficultyPoints;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.Map;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;
import static com.purplerupter.bacchanalianmobs.etc.MobList.isMobInList;
import static com.purplerupter.bacchanalianmobs.aaalib.systems.conditions.Conditions.checkConditions;
import static com.purplerupter.bacchanalianmobs.aaalib.config.util.defaultconfig.DefaultConfigCreator.createDefaultConfig;
import static com.purplerupter.bacchanalianmobs.aaalib.config.util.IsRuleForMob.isRuleForMob;

public class PointsPerKill {

    private static final String POINTS = "Points";


    private static File configPath;
    private static final String CONFIG_FILE_NAME = "points_per_kill.json";
    private static JsonObject configData;

    public PointsPerKill(File configDir) {
        configPath = new File(configDir, CONFIG_FILE_NAME);
        if (!configPath.exists()) {
            createDefaultConfig(CONFIG_FILE_NAME, configPath);
        }
        loadConfig();
    }

    private void loadConfig() {
        try (FileReader reader = new FileReader(configPath)) {
            configData = new JsonParser().parse(reader).getAsJsonObject();
            if (debug) { System.out.println("Config was loaded."); }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static JsonObject getRuleForMob(String mobId, EntityLiving entity) {
        for (Map.Entry<String, JsonElement> entry : configData.get("Rules").getAsJsonObject().entrySet()) {
            String ruleName = entry.getKey();
            if (debug) { System.out.println("The ruleName is: " + ruleName); }

            JsonObject ruleObject = entry.getValue().getAsJsonObject();
            if (debug) { System.out.println("The ruleObject is: " + ruleObject); }

//            if (arrayContains(ruleObject.getAsJsonArray("Mob list"), mobId)) {
            if (isMobInList(mobId, ruleObject.get("Mob list").getAsString())) {
                if (debug) { System.out.println("Match rule for this mob name: " + mobId + " // this rule called: " + ruleName); }

                if (checkConditions(ruleObject.get("Conditions").getAsJsonObject(), entity)) {
                    if (debug) { System.out.println("Conditions passed, return the rule object"); }

                    double pointsProcessed;
                    final EntityLivingBaseDataProvider provider = EntityLivingBaseDataProvider.getProvider(entity);
                    if (SequencesHandler.isSequence(ruleObject, POINTS)) {
                        pointsProcessed = SequencesHandler.getSequenceElement(
                                ruleObject, POINTS, provider
                        ).getAsDouble();
                    } else {
                        pointsProcessed = ruleObject.get(POINTS).getAsDouble();
                    }
                    pointsProcessed *= Multipliers.getMultiplierFromJsonRule(ruleObject, POINTS, provider);

                    ruleObject.addProperty(POINTS, pointsProcessed);
                    return ruleObject;
                }

            }
        }
        return null;
    }

    @SubscribeEvent
    public void onMobKilled(LivingDeathEvent event) {
        if (event.getEntity().world.isRemote) return;

        Entity source = event.getSource().getTrueSource();
//        if (debug) { System.out.println("LivingDeathEvent. Entity: " + event.getEntity() + " // source: " + source); }
        if (source instanceof EntityPlayer &&
                (event.getEntity() instanceof EntityLiving && !(event.getEntity() instanceof EntityPlayer) && !(event.getEntity() instanceof EntityArmorStand))) {
//            if (debug) { System.out.println("Source is EntityPlayerMP and event entity is EntityLiving"); }

            EntityLiving entity = (EntityLiving) event.getEntity();
            String mobId = EntityList.getKey(entity).toString();
            if (mobId != null) {
//                if (debug) { System.out.println("mobId is: " + mobId); }

                if (isRuleForMob(configData, mobId)) {
                    JsonObject rule = getRuleForMob(mobId, entity);
                    if (rule != null) {
//                        if (debug) { System.out.println("Rule is not null"); }

//                        if (debug) { System.out.println("Condition passed, now get points amount..."); }
                        double pointsAmount = rule.get(POINTS).getAsDouble();
//                        EntityPlayerMP player = (EntityPlayerMP) source;
                        EntityPlayer player = (EntityPlayer) source;
                        if (debug) { System.out.println("Points amount is: " + pointsAmount + ", now apply it to player: " + player); }
//                        ChangePoints.changeDifficultyPoints(player, pointsAmount, true);
                        ChangeDifficultyPoints.changeDifficultyPointsAction(player, pointsAmount);

                    }
                }

            }
        }
    }
}
