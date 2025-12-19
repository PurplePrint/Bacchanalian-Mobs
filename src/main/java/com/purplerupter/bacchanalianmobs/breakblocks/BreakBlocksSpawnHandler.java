package com.purplerupter.bacchanalianmobs.breakblocks;

import com.google.gson.JsonObject;
import com.purplerupter.bacchanalianmobs.etc.datastorage.CustomMobBreaking;
import net.minecraft.entity.EntityLiving;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;
import static com.purplerupter.bacchanalianmobs.aaalib.util.json.JsonUtils.jsonBooleanGetOrDefault;
import static com.purplerupter.bacchanalianmobs.aaalib.util.json.JsonUtils.jsonFloatGetOrDefault;
import static com.purplerupter.bacchanalianmobs.breakblocks.config.BreakBlocksConfigHandler.getDiggingRuleForMob;

public class BreakBlocksSpawnHandler {
    public static CustomMobBreaking processBreakBlocks(EntityLiving livingEntity, String entityID) {
        JsonObject ruleObject;
        try {
            ruleObject = getDiggingRuleForMob(livingEntity);
        } catch (Exception e) {
            if (debug) {
                System.err.println("Cannot get diging rule for mob: " + livingEntity);
                e.printStackTrace();
            }
            ruleObject = null;
        }
        if (ruleObject != null) {

//            // Pointless trick?
//            JsonObject configObject = new JsonObject();
//            boolean breakSoftBlocks = ruleObject.get("Break soft blocks").getAsBoolean();
//            configObject.addProperty("Break soft blocks", breakSoftBlocks);
//            if (breakSoftBlocks) {
//                configObject.addProperty("Tool for soft", ruleObject.get("Required tool for soft blocks").getAsBoolean());
//                configObject.addProperty("Soft multiplier", ruleObject.get("Soft blocks break speed multiplier").getAsFloat());
//                configObject.addProperty("Soft multiplier (no tool)", ruleObject.get("Soft blocks break speed multiplier (without tool)").getAsFloat());
//                boolean breakStoneBlocks = ruleObject.get("Break stone blocks").getAsBoolean();
//                configObject.addProperty("Break stone blocks", breakStoneBlocks);
//                if (breakStoneBlocks) {
//                    configObject.addProperty("Tool for stone", ruleObject.get("Required tool for stone blocks").getAsBoolean());
//                    configObject.addProperty("Stone multiplier", ruleObject.get("Stone blocks break speed multiplier").getAsFloat());
//                    configObject.addProperty("Stone multiplier (no tool)", ruleObject.get("Stone blocks break speed multiplier (without tool)").getAsFloat());
//                }
//            }

            // TODO в другом месте кода
//            livingEntity.tasks.addTask(3, new Digging(livingEntity, configObject));
            return new CustomMobBreaking(
//                    ruleObject.get("Break soft blocks").getAsBoolean(),
                    jsonBooleanGetOrDefault(ruleObject, "Break soft blocks"),
                    jsonBooleanGetOrDefault(ruleObject, "Required tool for soft blocks"),
                    jsonFloatGetOrDefault(ruleObject, "Soft blocks break speed multiplier"),
                    jsonFloatGetOrDefault(ruleObject, "Soft blocks break speed multiplier (without tool)"),
                    jsonBooleanGetOrDefault(ruleObject, "Break stone blocks"),
                    jsonBooleanGetOrDefault(ruleObject, "Required tool for stone blocks"),
                    jsonFloatGetOrDefault(ruleObject, "Stone blocks break speed multiplier"),
                    jsonFloatGetOrDefault(ruleObject, "Stone blocks break speed multiplier (without tool)"),
                    jsonBooleanGetOrDefault(ruleObject, "Allow turret blocks destroying"),
                    jsonBooleanGetOrDefault(ruleObject, "Required tool for turret destroying"),
                    jsonFloatGetOrDefault(ruleObject, "Turret blocks break speed"),
                    jsonBooleanGetOrDefault(ruleObject, "Use turret block hardness"),
                    jsonBooleanGetOrDefault(ruleObject, "Break tile entities")
            );

        } else {
            if (debug) { System.err.println("Error, the ruleObject is null!"); }
            return null;
        }
    }
}
