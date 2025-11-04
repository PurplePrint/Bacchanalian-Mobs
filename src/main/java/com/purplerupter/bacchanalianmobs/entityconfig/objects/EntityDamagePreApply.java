package com.purplerupter.bacchanalianmobs.entityconfig.objects;

import com.google.gson.JsonObject;

public class EntityDamagePreApply {
    public final String ruleName;
    public final float multiplier;

    public EntityDamagePreApply(String ruleName, float multiplier) {
        this.ruleName = ruleName;
        this.multiplier = multiplier;
    }

    public static EntityDamagePreApply getFromConfig(String ruleName, JsonObject config) {

        return new EntityDamagePreApply(
                ruleName,
                config.get("multiplier").getAsFloat()
        );
    }
}
