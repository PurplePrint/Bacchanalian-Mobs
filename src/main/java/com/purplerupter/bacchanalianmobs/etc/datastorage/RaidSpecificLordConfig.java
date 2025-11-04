package com.purplerupter.bacchanalianmobs.etc.datastorage;

import com.purplerupter.bacchanalianmobs.raid.config.object.modifiers.utils.OverrideMode;
import net.minecraft.nbt.NBTTagCompound;

import java.util.ArrayList;
import java.util.List;

import static com.purplerupter.bacchanalianmobs.raid.RaidMain.RAID_STRING;

public class RaidSpecificLordConfig {
    public static final String RAID_SPECIFIC_LORD_CONFIG_TAG = RAID_STRING + "RaidSpecificLordConfig" ;
    public static final String OVERRIDE_MODE_TAG = "OverrideMode";
    public static final String FORCED_ABILITIES_OUT_OF_LIMIT_TAG = "ForcedAbilitiesOutOfLimit";
    public static final String HIDE_FORCED_ABILITIES_TAG = "HideForcedAbilities";
    public static final String FORCED_ABILITIES_LIST_TAG = "ForcedAbilitiesList";
    public static final String BANNED_ABILITIES_LIST_TAG = "BannedAbilitiesList";

    public static final String MULTIPLIERS_SPAWN_LIST_TAG = "MultipliersSpawn";
    public static final String MULTIPLIERS_LEVEL_LIST_TAG = "MultipliersLevel";

    public final OverrideMode overrideMode;
    public final List<String> forcedAbilities;
    public final List<String> bannedAbilities;
    public final boolean forcedAbilitiesOutOfLimit;
    public final boolean hideForcedAbilities;

    public RaidSpecificLordConfig(
            OverrideMode overrideMode, boolean forcedAbilitiesOutOfLimit, boolean hideForcedAbilities,
            List<String> forcedAbilities, List<String> bannedAbilities
    ) {
        this.overrideMode = overrideMode;
        this.forcedAbilitiesOutOfLimit = forcedAbilitiesOutOfLimit;
        this.hideForcedAbilities = hideForcedAbilities;
        this.forcedAbilities = forcedAbilities;
        this.bannedAbilities = bannedAbilities;
    }

    public void toNBT(NBTTagCompound storage) {
        NBTTagCompound tag = new NBTTagCompound();

        tag.setByte(OVERRIDE_MODE_TAG, OverrideMode.enumToByte(this.overrideMode));

        tag.setBoolean(FORCED_ABILITIES_OUT_OF_LIMIT_TAG, this.forcedAbilitiesOutOfLimit);
        tag.setBoolean(HIDE_FORCED_ABILITIES_TAG, this.hideForcedAbilities);

        int index = 1;
        String prefix = "n";

        if (!this.forcedAbilities.isEmpty()) {
            NBTTagCompound forcedAbilitiesList = new NBTTagCompound();
            for (String ability : this.forcedAbilities) {
                forcedAbilitiesList.setString(prefix + index, ability);
                index++;
            }
            tag.setTag(FORCED_ABILITIES_LIST_TAG, forcedAbilitiesList);
            index = 1;
        }

        if (!this.bannedAbilities.isEmpty()) {
            NBTTagCompound bannedAbilitiesList = new NBTTagCompound();
            for (String ability : this.bannedAbilities) {
                bannedAbilitiesList.setString(prefix + index, ability);
                index++;
            }
            tag.setTag(BANNED_ABILITIES_LIST_TAG, bannedAbilitiesList);
        }

        storage.setTag(RAID_SPECIFIC_LORD_CONFIG_TAG, tag);
    }

    public static RaidSpecificLordConfig getConfigFromNBT(NBTTagCompound storage) {
        if (!storage.hasKey(RAID_SPECIFIC_LORD_CONFIG_TAG)) {
            return null;
        }
        NBTTagCompound tag = storage.getCompoundTag(RAID_SPECIFIC_LORD_CONFIG_TAG);

        OverrideMode mode = OverrideMode.enumFromByte(tag.getByte(OVERRIDE_MODE_TAG));

        boolean forcedAbilities = tag.getBoolean(FORCED_ABILITIES_OUT_OF_LIMIT_TAG);
        boolean hideForcedAbilities = tag.getBoolean(HIDE_FORCED_ABILITIES_TAG);

        List<String> forcedAbilitiesTEMP = new ArrayList<>();
        if (tag.hasKey(FORCED_ABILITIES_LIST_TAG)) {
            for (String key : tag.getCompoundTag(FORCED_ABILITIES_LIST_TAG).getKeySet()) {
                forcedAbilitiesTEMP.add(tag.getCompoundTag(FORCED_ABILITIES_LIST_TAG).getString(key));
            }
        }

        List<String> bannedAbilitiesTEMP = new ArrayList<>();
        if (tag.hasKey(BANNED_ABILITIES_LIST_TAG)) {
            for (String key : tag.getCompoundTag(BANNED_ABILITIES_LIST_TAG).getKeySet()) {
                bannedAbilitiesTEMP.add(tag.getCompoundTag(BANNED_ABILITIES_LIST_TAG).getString(key));
            }
        }

        return new RaidSpecificLordConfig(mode, forcedAbilities, hideForcedAbilities, forcedAbilitiesTEMP, bannedAbilitiesTEMP);

    }

    @Override
    public String toString() {
        return "LordConfigForRaid. Override mode: " + this.overrideMode + ", forced abilities: "
                + this.forcedAbilities + ", banned abilities: "
                + this.bannedAbilities + ", forced abilities out of limit? " + this.forcedAbilitiesOutOfLimit
                + ", hide forced abilities? " + this.hideForcedAbilities;
    }
}
