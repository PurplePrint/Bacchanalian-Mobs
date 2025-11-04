package com.purplerupter.bacchanalianmobs.aaalib.config.util;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.Map;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;
import static com.purplerupter.bacchanalianmobs.etc.MobList.isMobInList;

@Deprecated
public class IsRuleForMob {
    public static boolean isRuleForMob(JsonObject configData, String mobID) {
        for (Map.Entry<String, JsonElement> entry : configData.getAsJsonObject("Rules").entrySet()) {
            if (isMobInList(mobID, entry.getValue().getAsJsonObject().get("Mob list").getAsString())) {
                if (debug) { System.out.println("Rule for mob is true"); }
                return true;
            }
        }

        if (debug) { System.out.println("Rule for mob is false"); }
        return false;
    }
}
