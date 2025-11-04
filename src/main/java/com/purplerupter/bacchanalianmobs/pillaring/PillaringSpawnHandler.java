package com.purplerupter.bacchanalianmobs.pillaring;

import com.google.gson.JsonObject;
import com.purplerupter.bacchanalianmobs.etc.datastorage.CustomMobPillaring;
import com.purplerupter.bacchanalianmobs.pillaring.ai.Pillaring;
import net.minecraft.entity.EntityLiving;
import net.minecraft.util.ResourceLocation;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;
import static com.purplerupter.bacchanalianmobs.pillaring.PillaringConfigHandler.getPillaringRule;

public class PillaringSpawnHandler {
    public static CustomMobPillaring processPillaring(EntityLiving livingEntity) {
        JsonObject ruleObject;
        try {
            ruleObject = getPillaringRule(livingEntity);
        } catch (Exception e) {
            if (debug) { System.out.println("Cannot get pillaring rule for mob: " + livingEntity); }
            ruleObject = null;
            e.printStackTrace();
        }
        if (ruleObject != null) {
//            livingEntity.tasks.addTask(4, new Pillaring(livingEntity, ruleObject.get("Block").getAsString()));
            return new CustomMobPillaring(true,
                    new ResourceLocation(ruleObject.get("Pillaring block").getAsString())
                    ,4
            );
        }

        return null;
    }
}
