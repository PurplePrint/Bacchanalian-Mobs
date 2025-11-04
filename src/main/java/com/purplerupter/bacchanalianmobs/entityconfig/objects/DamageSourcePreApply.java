package com.purplerupter.bacchanalianmobs.entityconfig.objects;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.client.Minecraft;
import net.minecraft.util.text.TextComponentString;

import java.util.HashMap;
import java.util.Map;

public class DamageSourcePreApply {

    public final String ruleName;
    public final Map<String, Float> sourceMultipliers;

    public DamageSourcePreApply(String ruleName, Map<String, Float> sourceMultipliers) {
        this.ruleName = ruleName;
        this.sourceMultipliers = sourceMultipliers;
    }

    public static DamageSourcePreApply getFromConfig(String ruleName, JsonObject config) {

        Map<String, Float> multipliers = new HashMap<>();

        for (Map.Entry<String, JsonElement> entry : config.get("DamageChanges").getAsJsonObject().entrySet()) {
//            if (Minecraft.getMinecraft() != null) {
//                Minecraft.getMinecraft().player.sendMessage(new TextComponentString(entry.getKey() + " // " + entry.getValue()));
//            }
            multipliers.put(entry.getKey(), entry.getValue().getAsFloat());
        }

        return new DamageSourcePreApply(
                ruleName,
                multipliers
        );
    }

}
