package com.purplerupter.bacchanalianmobs.raid.config.object.modifiers;

import com.purplerupter.bacchanalianmobs.raid.config.object.modifiers.utils.ModifierBase;
import com.purplerupter.bacchanalianmobs.raid.config.object.modifiers.utils.OverrideMode;
import com.purplerupter.bacchanalianmobs.raid.config.object.modifiers.utils.SaveToNBT;
import net.minecraft.nbt.NBTTagCompound;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;
import static com.purplerupter.bacchanalianmobs.raid.RaidMain.RAID_CONFIG_STRING;

public class SpawnModHealthBoost extends ModifierBase implements SaveToNBT {

    public static final String RAID_CONFIG_HEALTH_BOOST = RAID_CONFIG_STRING + "HealthBoost";

//    public float defaultHealth;
//    // Вместо того чтобы установить итоговое количество ХП, установить множитель,
//    // который будет перемножаться с "натуральным" значением ХП если выбран один из "MIX" режимов override
//    public float modifiedMult;
    public double healthMult;

//    public float modifiedHealth = 0F;

//    public SpawnModHealthBoost(String overrideModeString, float defaultAmount, float modifiedMult) {
    public SpawnModHealthBoost(String overrideModeString, double healthMult) {
        super(overrideModeString);

//        this.defaultHealth = defaultAmount;

        if (healthMult == 0F) {
            if (debug) { System.out.println("No modified health multiplier for this SpawnModHealthBoost."); }
        }
        this.healthMult = healthMult;
    }

    @Override
    public NBTTagCompound toNBT() {
        NBTTagCompound tag = new NBTTagCompound();
        tag.setByte("OverrideMode", OverrideMode.enumToByte(this.overrideMode));
//        tag.setFloat("DefaultHealth", this.defaultHealth); // бесполезно, т.к. нигде не используется
//        tag.setFloat("ModifiedHealthMult", this.healthMult);
        tag.setDouble("ModifiedHealthMult", this.healthMult);
        return tag;
    }

}
