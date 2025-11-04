package com.purplerupter.bacchanalianmobs.content.loot;

import com.google.gson.JsonObject;

import java.util.Map;

public class LootRule {
    public final int chance;
    public final int stackSizeMin;
    public final int stackSizeMax;
    public final float multiplierForGuns;
    public final float multiplierForApogee;
    public final float multiplierForLord;
    public final float multiplierForEachLordLevel;

    public LootRule(int chance, int stackSizeMin, int stackSizeMax,
                    float multiplierForGuns, float multiplierForApogee, float multiplierForLord, float multiplierForEachLordLevel) {

        this.chance = chance;
        this.stackSizeMin = stackSizeMin;
        this.stackSizeMax = stackSizeMax;
        this.multiplierForGuns = multiplierForGuns;
        this.multiplierForApogee = multiplierForApogee;
        this.multiplierForLord = multiplierForLord;
        this.multiplierForEachLordLevel = multiplierForEachLordLevel;
    }

    public static LootRule getLootRuleFromConfig(final JsonObject config) {
        try {

            int chance = config.get("Chance (1 of ? mobs)").getAsInt();

            int min = config.get("Stack size - min").getAsInt();
            int max = config.get("Stack size - max").getAsInt();
            int stackSizeMin = Math.min(min, max);
            int stackSizeMax = Math.max(min, max);

            float multiplierForGuns = config.get("Multiplier if killed by a gun").getAsFloat();
            float multiplierForApogee = config.get("Multiplier if killer has Apogee effect").getAsFloat();
            float multiplierForLord = config.get("Multiplier for lord").getAsFloat();
            float multiplierForEachLordLevel = config.get("Multiplier for each lord level").getAsFloat();

            return new LootRule(chance, stackSizeMin, stackSizeMax, multiplierForGuns, multiplierForApogee, multiplierForLord, multiplierForEachLordLevel);

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
