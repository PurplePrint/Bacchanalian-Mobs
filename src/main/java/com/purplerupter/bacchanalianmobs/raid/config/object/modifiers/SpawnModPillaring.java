package com.purplerupter.bacchanalianmobs.raid.config.object.modifiers;

import com.google.gson.JsonObject;
import com.purplerupter.bacchanalianmobs.raid.config.object.modifiers.utils.ModifierBase;
import com.purplerupter.bacchanalianmobs.raid.config.object.modifiers.utils.SaveToNBT;
import net.minecraft.nbt.NBTTagCompound;

import static com.purplerupter.bacchanalianmobs.raid.RaidMain.RAID_CONFIG_STRING;

public class SpawnModPillaring extends ModifierBase implements SaveToNBT {

    public static final String RAID_CONFIG_PILLARING = RAID_CONFIG_STRING + "Pillaring";

    public final boolean enabled;
    public final String pillaringBlock;

    public SpawnModPillaring(JsonObject config) {
        super(config.get("Override mode").getAsString());
        this.enabled = config.get("Pillaring").getAsBoolean();
        this.pillaringBlock = config.get("Pillaring block").getAsString();
    }

    @Override
    public NBTTagCompound toNBT() {
        NBTTagCompound pillaringTag = new NBTTagCompound();
        pillaringTag.setBoolean("PillaringEnabled", this.enabled);
        pillaringTag.setString("PillaringBlock", this.pillaringBlock);
        return pillaringTag;
    }
}
