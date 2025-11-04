package com.purplerupter.bacchanalianmobs.raid.config.object.modifiers;

import com.google.gson.JsonObject;
import com.purplerupter.bacchanalianmobs.raid.config.object.modifiers.utils.ModifierBase;
import com.purplerupter.bacchanalianmobs.raid.config.object.modifiers.utils.SaveToNBT;
import net.minecraft.nbt.NBTTagCompound;

import static com.purplerupter.bacchanalianmobs.raid.RaidMain.RAID_CONFIG_STRING;

public class SpawnModBreakBlocks extends ModifierBase implements SaveToNBT {

    public static final String RAID_CONFIG_BREAK_BLOCKS = RAID_CONFIG_STRING + "BreakBlocks";

    public final boolean breakSoftBlocks;
    public final boolean toolForSoftBlocks;
    public final int softBlocksBreakSpeedMult;
    public final int softBlocksBreakSpeedMultNoTool;

    public final boolean breakStoneBlocks;
    public final boolean toolForStoneBlocks;
    public final int stoneBlocksBreakSpeedMult;
    public final int stoneBlocksBreakSpeedMultNoTool;

    public final boolean turretDestroying;
    public final boolean toolForTurretDestroying;
    public final int turretDestroyingSpeed;
    public final boolean useTurretBlockHardness;

    public SpawnModBreakBlocks(JsonObject config) {
        super(config.get("Override mode").getAsString());

        this.breakSoftBlocks = config.get("Break soft blocks").getAsBoolean();
        this.toolForSoftBlocks = config.get("Required tool for soft blocks").getAsBoolean();
        this.softBlocksBreakSpeedMult = config.get("Soft blocks break speed multiplier").getAsInt();
        this.softBlocksBreakSpeedMultNoTool = config.get("Soft blocks break speed multiplier (without tool)").getAsInt();

        this.breakStoneBlocks = config.get("Break stone blocks").getAsBoolean();
        this.toolForStoneBlocks = config.get("Required tool for stone blocks").getAsBoolean();
        this.stoneBlocksBreakSpeedMult = config.get("Stone blocks break speed multiplier").getAsInt();
        this.stoneBlocksBreakSpeedMultNoTool = config.get("Stone blocks break speed multiplier (without tool)").getAsInt();

        this.turretDestroying = config.get("Allow turret blocks destroying").getAsBoolean();
        this.toolForTurretDestroying = config.get("Required tool for turret destroying").getAsBoolean();
        this.turretDestroyingSpeed = config.get("Turret blocks break speed").getAsInt();
        this.useTurretBlockHardness = config.get("Use turret block hardness").getAsBoolean();
    }

    @Override
    public NBTTagCompound toNBT() {
        NBTTagCompound tag = new NBTTagCompound();

        tag.setBoolean("breakSoftBlocks", this.breakSoftBlocks);
        tag.setBoolean("toolForSoftBlocks", this.toolForSoftBlocks);
        tag.setInteger("softBlocksBreakSpeedMult", this.softBlocksBreakSpeedMult);
        tag.setInteger("softBlocksBreakSpeedMultNoTool", this.softBlocksBreakSpeedMultNoTool);

        tag.setBoolean("breakStoneBlocks", this.breakStoneBlocks);
        tag.setBoolean("toolForStoneBlocks", this.toolForStoneBlocks);
        tag.setInteger("stoneBlocksBreakSpeedMult", this.stoneBlocksBreakSpeedMult);
        tag.setInteger("stoneBlocksBreakSpeedMultNoTool", this.stoneBlocksBreakSpeedMultNoTool);

        tag.setBoolean("turretDestroying", this.turretDestroying);
        tag.setBoolean("toolForTurretDestroying", this.toolForTurretDestroying);
        tag.setInteger("turretDestroyingSpeed", this.turretDestroyingSpeed);
        tag.setBoolean("useTurretBlockHardness", this.useTurretBlockHardness);

        return tag;
    }
}
