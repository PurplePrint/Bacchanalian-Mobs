package com.purplerupter.bacchanalianmobs.raid.config.object.modifiers;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.purplerupter.bacchanalianmobs.raid.config.object.modifiers.utils.ModifierBase;
import com.purplerupter.bacchanalianmobs.raid.config.object.modifiers.utils.OverrideMode;
import com.purplerupter.bacchanalianmobs.raid.config.object.modifiers.utils.SaveToNBT;
import net.minecraft.nbt.NBTTagCompound;
import org.apache.commons.lang3.tuple.Pair;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static com.purplerupter.bacchanalianmobs.raid.RaidMain.RAID_CONFIG_STRING;

public class SpawnModEquipment extends ModifierBase implements SaveToNBT {

    public static final String RAID_CONFIG_EQUIPMENT = RAID_CONFIG_STRING + "Equipment";

    public List< Pair<String, String> > appointments = new ArrayList<>();

    public SpawnModEquipment(JsonObject config) {
        super(config.get("Override mode").getAsString());

        for (Map.Entry<String, JsonElement> entry : config.get("Appointments").getAsJsonObject().entrySet()) {
            try {
                Pair<String, String> pair = Pair.of(
                        entry.getKey(),
                        entry.getValue().getAsString()
                );
                appointments.add(pair);
            } catch (Exception e) {
                System.out.println("Unable to parse appointment from 'equipment' modifier! Appointment is: " + entry.toString());
            }
        }
    }

    @Override
    public NBTTagCompound toNBT() {
        NBTTagCompound tag = new NBTTagCompound();
        tag.setByte("OverrideMode", OverrideMode.enumToByte(this.overrideMode));

        NBTTagCompound appointments = new NBTTagCompound();
        for (Pair<String, String> appointment : this.appointments) {
            appointments.setString(appointment.getLeft(), appointment.getRight());
        }
        tag.setTag("Appointments", appointments);

        return tag;
    }
}
