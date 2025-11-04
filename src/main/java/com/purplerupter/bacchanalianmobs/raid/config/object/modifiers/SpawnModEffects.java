package com.purplerupter.bacchanalianmobs.raid.config.object.modifiers;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.purplerupter.bacchanalianmobs.etc.datastorage.CustomMobEffect;
import com.purplerupter.bacchanalianmobs.raid.config.object.modifiers.utils.ModifierBase;
import com.purplerupter.bacchanalianmobs.raid.config.object.modifiers.utils.OverrideMode;
import com.purplerupter.bacchanalianmobs.raid.config.object.modifiers.utils.SaveToNBT;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;

import static com.purplerupter.bacchanalianmobs.aaalib.util.potion.GetMaxValue.getMaxPotionDuration;
import static com.purplerupter.bacchanalianmobs.raid.RaidMain.RAID_CONFIG_STRING;
import static com.purplerupter.bacchanalianmobs.raid.config.object.modifiers.utils.ScaleValue.processAmountByPhaseSRP;

public class SpawnModEffects extends ModifierBase implements SaveToNBT {

    public static final String RAID_CONFIG_EFFECTS = RAID_CONFIG_STRING + "Effects";

//    public List<EffectsRule> effectsRules = new ArrayList<>();
    public List<CustomMobEffect> effectsRules = new ArrayList<>();

    public SpawnModEffects(JsonObject effectsConfig, World world) {
        super(effectsConfig.get("Override mode").getAsString());

        for (Map.Entry<String, JsonElement> entry : effectsConfig.get("Effect list").getAsJsonObject().entrySet()) {
            if (debug) { System.out.println("This entry is: " + entry.toString()); }

            final String effectID = entry.getValue().getAsJsonObject().get("EffectID").getAsString();

            boolean pass = false;
            for (CustomMobEffect effect : this.effectsRules) {
                if (effect.effectID.equals(effectID)) {
                    if (debug) { System.out.println("A rule for this effect (" + effect.effectID + ")" +
                            " already exists in the list. The duplicate entry will be skipped."); }
                    pass = true;
                }
            }
            if (pass) {
                continue;
            }

            int duration;

            boolean infinite = false;
            if (entry.getValue().getAsJsonObject().has("Infinite")) {
                if (entry.getValue().getAsJsonObject().get("Infinite").getAsBoolean()) {
                    infinite = true;
                }
            }

            if (infinite) {
                duration = getMaxPotionDuration();

            } else {
                if (entry.getValue().getAsJsonObject().has("Duration")) {
                    duration = (int) processAmountByPhaseSRP(entry.getValue().getAsJsonObject().get("Duration"), world);
                } else {
                    duration = 60; // TODO дефолтные значения из централизованного источника
                }
            }

            short level;
            if (entry.getValue().getAsJsonObject().has("Level")) {
                level = (short) processAmountByPhaseSRP(entry.getValue().getAsJsonObject().get("Level"), world);
            } else {
                level = 0;
            }

            boolean particles = true;
            if (entry.getValue().getAsJsonObject().has("Particles")) {
                particles = entry.getValue().getAsJsonObject().get("Particles").getAsBoolean();
            }

//            EffectsRule effectsRule = new EffectsRule(
//                    entry.getKey(),
//                    entry.getValue().getAsJsonObject().get("EffectID").getAsString(),
//                    duration,
//                    level
//            );
            CustomMobEffect effectsRule = new CustomMobEffect(
//                    entry.getKey(), // TODO нужно ли???
//                    entry.getValue().getAsJsonObject().get("EffectID").getAsString(),
                    effectID,
                    level,
                    duration,
                    particles
            );
            this.effectsRules.add(effectsRule);
        }

    }

    @Override
    public NBTTagCompound toNBT() {
        NBTTagCompound tag = new NBTTagCompound();
        tag.setByte("OverrideMode", OverrideMode.enumToByte(this.overrideMode));

        NBTTagCompound rules = new NBTTagCompound();
//        String defaultEffectsRuleName = "EffectsRule_n";
        String defaultEffectsRuleName = "n";
        int index = 0;
        for (CustomMobEffect rule : this.effectsRules) {
            index++;
            rules.setTag(defaultEffectsRuleName + index, rule.toNBT());
        }
        tag.setTag("Rules", rules);

        return tag;
    }
}
