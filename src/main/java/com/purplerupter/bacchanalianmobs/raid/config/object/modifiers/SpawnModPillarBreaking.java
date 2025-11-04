package com.purplerupter.bacchanalianmobs.raid.config.object.modifiers;

import com.google.gson.JsonObject;
import com.purplerupter.bacchanalianmobs.etc.datastorage.CustomMobPillarBreaking;
import com.purplerupter.bacchanalianmobs.aaalib.util.enumutils.SerializableEnum;
import com.purplerupter.bacchanalianmobs.raid.config.object.modifiers.utils.ModifierBase;
import com.purplerupter.bacchanalianmobs.raid.config.object.modifiers.utils.SaveToNBT;
import net.minecraft.nbt.NBTTagCompound;

import static com.purplerupter.bacchanalianmobs.raid.RaidMain.RAID_CONFIG_STRING;

public class SpawnModPillarBreaking extends ModifierBase implements SaveToNBT {
    public static final String RAID_CONFIG_PILLAR_BREAKING = RAID_CONFIG_STRING + "PillarBreaking";

    public final float minimumHeightDifference;
    public final CustomMobPillarBreaking.HeightDifferenceMode heightDifferenceMode;
    public final float heightOfFirstBlock;
    public final CustomMobPillarBreaking.FirstBlockSelectionMode firstBlockSelectionMode;
    public final boolean breakLevitatedConstructions;

    public final int maximumBlocksInPillarConstruction;

    public final byte chanceToConstructionGoingLower;

    public final float fallingBlocksAtATime;
    public final CustomMobPillarBreaking.FallingBlocksMode fallingBlocksMode;

    public SpawnModPillarBreaking(JsonObject config) {
        super(config.get("Override mode").getAsString());

        this.minimumHeightDifference = config.get("Minimum height difference").getAsFloat();
        this.heightDifferenceMode = SerializableEnum.fromJsonString(
                CustomMobPillarBreaking.HeightDifferenceMode.class, config.get("Height difference Mode").getAsString()
        );
        this.heightOfFirstBlock = config.get("Height of first block").getAsFloat();
        this.firstBlockSelectionMode = SerializableEnum.fromJsonString(
                CustomMobPillarBreaking.FirstBlockSelectionMode.class, config.get("First block selection Mode").getAsString()
        );
        this.breakLevitatedConstructions = config.get("Break levitated constructions").getAsBoolean();
        this.maximumBlocksInPillarConstruction = config.get("Maximum blocks in pillar construction").getAsInt();
        this.chanceToConstructionGoingLower = config.get("Chance to construction Going Lower").getAsByte();
        this.fallingBlocksAtATime = config.get("Falling blocks at a time").getAsFloat();
        this.fallingBlocksMode = SerializableEnum.fromJsonString(
                CustomMobPillarBreaking.FallingBlocksMode.class, config.get("Falling blocks Mode").getAsString()
        );
    }

    @Override
    public NBTTagCompound toNBT() {
        NBTTagCompound pillaringTag = new NBTTagCompound();

        pillaringTag.setFloat("minimumHeightDifference", this.minimumHeightDifference);
        pillaringTag.setByte("heightDifferenceMode", this.heightDifferenceMode.getByteValue());
        pillaringTag.setFloat("heightOfFirstBlock", this.heightOfFirstBlock);
        pillaringTag.setByte("firstBlockSelectionMode", this.firstBlockSelectionMode.getByteValue());
        pillaringTag.setBoolean("breakLevitatedConstructions", this.breakLevitatedConstructions);
        pillaringTag.setInteger("maximumBlocksInPillarConstruction", this.maximumBlocksInPillarConstruction);
        pillaringTag.setByte("chanceToConstructionGoingLower", this.chanceToConstructionGoingLower);
        pillaringTag.setFloat("fallingBlocksAtATime", this.fallingBlocksAtATime);
        pillaringTag.setByte("fallingBlocksMode", this.fallingBlocksMode.getByteValue());

        return pillaringTag;
    }
}
