package com.purplerupter.bacchanalianmobs.aaalib.config.util;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.purplerupter.bacchanalianmobs.aaalib.config.ConfigConstants;
import com.purplerupter.bacchanalianmobs.equipment.EquipmentConfigHandler;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

public class EmptyConfigChecker {
    public static boolean isEmptyConfig(final JsonObject config) {
        return isEmptyConfig(config, EnumConfigType.NORMAL);
    }
    public static boolean isEmptyConfig(final JsonObject config, final EnumConfigType configType) {
        if (config == null) {
            return true;
        }

        final List<String> sections = new ArrayList<>();
        sections.addAll(Arrays.asList(
//                "Rules"
                ConfigConstants.RULES
        ));

        if (configType == EnumConfigType.EQUIPMENT) {
            sections.addAll(Arrays.asList(
//                    "Appointments",
//                    "Item Groups"
                    EquipmentConfigHandler.APPOINTMENTS,
                    EquipmentConfigHandler.ITEM_GROUPS
            ));
        }

//        if (!config.has("Rules")) {
//            return true;
//        }
//
//        if (!config.get("Rules").isJsonObject()) {
//            return true;
//        }
//
//        if (config.get("Rules").getAsJsonObject().entrySet().isEmpty()) {
//            return true;
//        }

        for (final String sectionName : sections) {
            if (!config.has(sectionName)) {
                return true;
            }
            if (!config.get(sectionName).isJsonObject()) {
                return true;
            }
            if (config.get(sectionName).getAsJsonObject().entrySet().isEmpty()) {
                return true;
            }
        }

        boolean multipleEmptyRules = true;
        for (final Map.Entry<String, JsonElement> entry : config.entrySet()) {
            if (entry.getValue().getAsJsonObject().entrySet().isEmpty()) {
                continue;
            } else {
                multipleEmptyRules = false;
                break;
            }
        }
        if (multipleEmptyRules) {
            return true;
        }

        return false;
    }
}
