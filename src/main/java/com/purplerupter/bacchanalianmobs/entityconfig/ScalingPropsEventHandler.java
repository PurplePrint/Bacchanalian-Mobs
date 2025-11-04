package com.purplerupter.bacchanalianmobs.entityconfig;

import com.google.gson.JsonObject;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.IAttributeInstance;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;

public class ScalingPropsEventHandler {

//    private ScalingPropsConfig config;
//    private static ArrayList<String> processedRulesScalingProps = new ArrayList<>();

//    public ScalingPropsEventHandler(ScalingPropsConfig trueConfig) {
////        this.config = trueConfig;
//    }

    public static long getTimeMax(JsonObject changeByTime) {
        // Получение TimeMax (либо число, либо строка "x")
        if (changeByTime.get("TimeMax").isJsonPrimitive()) {
            if (changeByTime.get("TimeMax").getAsJsonPrimitive().isNumber()) {
                return changeByTime.get("TimeMax").getAsLong();
            } else if ("x".equals(changeByTime.get("TimeMax").getAsString())) {
                return Long.MAX_VALUE;
            }
        }
        return 0;
    }

    public static float getTargetMultiplier(JsonObject ruleSection, byte index) {
        if (ruleSection.get("TargetMultiplier").isJsonArray()) {
            return ruleSection.get("TargetMultiplier").getAsJsonArray().get(index).getAsFloat();
        } else {
            return ruleSection.get("TargetMultiplier").getAsFloat();
        }
    }
}
