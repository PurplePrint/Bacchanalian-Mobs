package com.purplerupter.bacchanalianmobs.entityconfig.objects;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import it.unimi.dsi.fastutil.floats.FloatOpenHashSet;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;

public class OffenseDefensePreApply {

    public final String ruleName;

    public final float damageAmount;
    public final EnumDamageMode damageMode;
    public final DamageSource damageSource;

//    public final List<Float> multipliers;
    public final FloatOpenHashSet multipliers;

    public final List<EffectEntry> effects;

    public OffenseDefensePreApply(
            final String ruleName, final float damageAmount, final EnumDamageMode damageMode, final DamageSource damageSource,
            final FloatOpenHashSet multipliers, final List<EffectEntry> effects
    ) {
        this.ruleName = ruleName;
        this.damageAmount = damageAmount;
        this.damageMode = damageMode;
        this.damageSource = damageSource;
        this.multipliers = multipliers;
        this.effects = effects;

        if (debug) { System.out.println(OffenseDefensePreApply.class.getSimpleName() + " with name " + this.ruleName + " successfully created!"); }
    }

    public static OffenseDefensePreApply preApplyFromConfig(
            final String ruleName, final JsonObject damageConfig, final JsonObject effectsConfig, final FloatOpenHashSet multipliers,
            final EntityPlayer player, final Entity entity
    ) {

        float amount = Float.MIN_VALUE;
        EnumDamageMode damageMode = EnumDamageMode.INVALID;
        DamageSource source = null;

        if (damageConfig != null) {
            amount = damageConfig.get("amount").getAsFloat();

            String damageModRaw = damageConfig.get("mode").getAsString();
            source = new DamageSource(damageConfig.get("source").getAsString());
            if (debug) { System.out.println("Damage amount is: " + amount + " // Damage mode is: " + damageModRaw + " // Damage source is: " + source); }
            damageMode = EnumDamageMode.fromString(damageModRaw);

//            if (damageModRaw.equals("HP")) {
//                player.attackEntityFrom(source, (float) amount);
//            }
//            if (damageModRaw.equals("PERCENT")) {
//                float damageAmount = player.getMaxHealth() / 100 * (float) amount;
//                player.attackEntityFrom(source, damageAmount);
//            } else {
//                if (debug) { System.out.println("Error! The damage damageModRaw is not 'HP' and not 'PERCENT'! It's: " + damageModRaw); }
//            }
        }

        final List<EffectEntry> effectEntries = new ArrayList<>();
        if (effectsConfig != null) {
            for (Map.Entry<String, JsonElement> entry : effectsConfig.entrySet()) {
                final String effectID = entry.getValue().getAsJsonObject().get("effectID").getAsString();
                final int duration = entry.getValue().getAsJsonObject().get("duration").getAsInt();
                final short level = entry.getValue().getAsJsonObject().get("level").getAsShort();
                byte chance;
                if (entry.getValue().getAsJsonObject().has("chance")) {
                    chance = entry.getValue().getAsJsonObject().get("chance").getAsByte();
                    if (chance > 100)
                        chance = 100;
                } else {
                    chance = 100;
                }
                if (debug) { System.out.println(effectID + " // " + level + " // " + duration
                        + (chance < 100 ? " // chance to apply " + chance : "")); } // TODO debug spam

                if (effectID != null) {
//                player.addPotionEffect(new PotionEffect(Potion.getPotionFromResourceLocation(effectID), duration, level));
                    if (chance > 0) {
                        EffectEntry effect = new EffectEntry(effectID, duration, level, chance);
                        effectEntries.add(effect);
                    } else {
                        if (debug) { System.out.println("Chance to apply is 0 or less - unable to apply this effect"); }
                        continue;
                    }
                } else {
                    if (debug) { System.out.println("Error! The effectID is null!"); }
                }
            }
        }

        return new OffenseDefensePreApply(
                ruleName,
                amount, damageMode, source, multipliers, effectEntries
        );
//        return null;
    }
}
