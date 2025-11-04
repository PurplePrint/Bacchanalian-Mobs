package com.purplerupter.bacchanalianmobs.raid.config.object.modifiers;

import com.google.gson.JsonObject;
import com.purplerupter.bacchanalianmobs.raid.config.object.modifiers.utils.ModifierBase;
import com.purplerupter.bacchanalianmobs.raid.config.object.modifiers.utils.OverrideMode;
import com.purplerupter.bacchanalianmobs.raid.config.object.modifiers.utils.SaveToNBT;
import net.minecraft.nbt.NBTTagCompound;

import static com.purplerupter.bacchanalianmobs.raid.RaidMain.RAID_CONFIG_STRING;

public class SpawnModFeatures extends ModifierBase implements SaveToNBT {

    public static final String RAID_CONFIG_FEATURES = RAID_CONFIG_STRING + "Features";

    public JsonObject allFeatures;

    public SpawnModFeatures(JsonObject featuresConfig) {
        super(featuresConfig.get("Override mode").getAsString());
        this.allFeatures = featuresConfig; // TODO
    }

    @Override
    public NBTTagCompound toNBT() {
        NBTTagCompound tag = new NBTTagCompound();
        tag.setByte("OverrideMode", OverrideMode.enumToByte(this.overrideMode));
        tag.setString("AllFeaturesJsonString", this.allFeatures.toString());
        return tag;
    }
}
