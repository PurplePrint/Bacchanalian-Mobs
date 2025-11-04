package com.purplerupter.bacchanalianmobs.pillarbreaking;

import com.google.gson.JsonObject;
import com.purplerupter.bacchanalianmobs.etc.datastorage.CustomMobPillarBreaking;
import com.purplerupter.bacchanalianmobs.aaalib.util.enumutils.SerializableEnum;
import net.minecraft.entity.EntityLiving;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;
import static com.purplerupter.bacchanalianmobs.pillarbreaking.PillarBreakingConfigHandler.getPillarBreakingRule;

public class PillarBreakingSpawnHandler {
    public static CustomMobPillarBreaking processPillarBreaking(EntityLiving mob) {
        JsonObject ruleObject;
        try {
            ruleObject = getPillarBreakingRule(mob);
        } catch (Exception e) {
            if (debug) { System.err.println("Cannot get pillaring rule for mob: " + mob); }
            ruleObject = null;
            e.printStackTrace();
        }

        if (ruleObject != null) {
            return new CustomMobPillarBreaking(
                    ruleObject.get("Minimum height difference").getAsFloat(),
                    SerializableEnum.fromJsonString(
                            CustomMobPillarBreaking.HeightDifferenceMode.class, ruleObject.get("Height difference Mode").getAsString()
                    ),
                    ruleObject.get("Height of first block").getAsFloat(),
                    SerializableEnum.fromJsonString(
                            CustomMobPillarBreaking.FirstBlockSelectionMode.class, ruleObject.get("First block selection Mode").getAsString()
                    ),
                    ruleObject.get("Break levitated constructions").getAsBoolean(),
                    ruleObject.get("Maximum blocks in pillar construction").getAsInt(),
                    ruleObject.get("Chance to construction Going Lower").getAsByte(),
                    ruleObject.get("Falling blocks at a time").getAsFloat(),
                    SerializableEnum.fromJsonString(
                            CustomMobPillarBreaking.FallingBlocksMode.class, ruleObject.get("Falling blocks Mode").getAsString()
                    )
            );
        }

        return null;
    }
}
