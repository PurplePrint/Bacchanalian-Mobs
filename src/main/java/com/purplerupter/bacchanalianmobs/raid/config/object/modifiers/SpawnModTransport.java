package com.purplerupter.bacchanalianmobs.raid.config.object.modifiers;

import com.google.gson.JsonObject;
import com.purplerupter.bacchanalianmobs.raid.config.object.modifiers.utils.ModifierBase;
import com.purplerupter.bacchanalianmobs.raid.config.object.modifiers.utils.OverrideMode;
import com.purplerupter.bacchanalianmobs.raid.config.object.modifiers.utils.SaveToNBT;
import com.purplerupter.bacchanalianmobs.transport.config.TransportConfig;
import net.minecraft.nbt.NBTTagCompound;

import static com.purplerupter.bacchanalianmobs.raid.RaidMain.RAID_CONFIG_STRING;
import static com.purplerupter.bacchanalianmobs.transport.config.ProcessTransportConfig.processTransportConfig;

public class SpawnModTransport extends ModifierBase implements SaveToNBT {

    public static final String RAID_CONFIG_TRANSPORT = RAID_CONFIG_STRING + "Transport";

    public TransportConfig transportConfig;
    public SpawnModTransport(JsonObject config) {
        super(config.get("Override mode").getAsString());
        this.transportConfig = new TransportConfig();
        this.transportConfig = processTransportConfig(config);
    }

    @Override
    public NBTTagCompound toNBT() {
        NBTTagCompound tag = new NBTTagCompound();
        tag.setByte("OverrideMode", OverrideMode.enumToByte(this.overrideMode));

        tag.setBoolean("AllowFlight", transportConfig.allowFlight);
        tag.setBoolean("ForceToFlight", transportConfig.forceToFlight);
        tag.setFloat("FlightSpeed", transportConfig.flightSpeed);
        tag.setBoolean("AllowBoat", transportConfig.allowBoat);
        tag.setFloat("BoatSpeed", transportConfig.boatSpeed);

        return tag;
    }
}
