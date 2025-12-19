package com.purplerupter.bacchanalianmobs.etc.datastorage;

import net.minecraft.nbt.NBTTagCompound;

public class CustomMobBreaking {
    public final boolean breakSoftBlocks;
    public final boolean toolForSoft;
    public final float softDiggingSpeedMult;
    public final float softDiggingSpeedMultNoTool;

    public final boolean breakStoneBlocks;
    public final boolean toolForStone;
    public final float stoneDiggingSpeedMult;
    public final float stoneDiggingSpeedMultNoTool;

    public final boolean breakTileEntities;

    public final boolean turretDestroying;
    public final boolean toolForTurret;
    public final float turretBreakingSpeed;
    public final boolean useTurretHardness;

    public CustomMobBreaking(
            boolean breakSoftBlocks, boolean toolForSoft, float softDiggingSpeedMult, float softDiggingSpeedMultNoTool,
            boolean breakStoneBlocks, boolean toolForStone, float stoneDiggingSpeedMult, float stoneDiggingSpeedMultNoTool,
            boolean turretDestroying, boolean toolForTurret, float turretBreakingSpeed, boolean useTurretHardness,
            boolean breakTileEntities
    ) {
        this.breakSoftBlocks = breakSoftBlocks;
        this.toolForSoft = toolForSoft;
        this.softDiggingSpeedMult = softDiggingSpeedMult;
        this.softDiggingSpeedMultNoTool = softDiggingSpeedMultNoTool;

        this.breakStoneBlocks = breakStoneBlocks;
        this.toolForStone = toolForStone;
        this.stoneDiggingSpeedMult = stoneDiggingSpeedMult;
        this.stoneDiggingSpeedMultNoTool = stoneDiggingSpeedMultNoTool;

        this.turretDestroying = turretDestroying;
        this.toolForTurret = toolForTurret;
        this.turretBreakingSpeed = turretBreakingSpeed;
        this.useTurretHardness = useTurretHardness;

        this.breakTileEntities = breakTileEntities;
    }

    public static CustomMobBreaking readFromNBT(NBTTagCompound tag) {
        CustomMobBreaking breaking = null;

        try {
            final boolean breakSoftBlocks = tag.getBoolean("breakSoftBlocks");
            final boolean toolForSoft = tag.getBoolean("toolForSoftBlocks");
            final float softDiggingSpeedMult = tag.getFloat("softBlocksBreakSpeedMult");
            final float softDiggingSpeedMultNoTool = tag.getFloat("softBlocksBreakSpeedMultNoTool");

            final boolean breakStoneBlocks = tag.getBoolean("breakStoneBlocks");
            final boolean toolForStone = tag.getBoolean("toolForStoneBlocks");
            final float stoneDiggingSpeedMult = tag.getInteger("stoneBlocksBreakSpeedMult");
            final float stoneDiggingSpeedMultNoTool = tag.getInteger("stoneBlocksBreakSpeedMultNoTool");

            final boolean turretDestroying = tag.getBoolean("turretDestroying");
            final boolean toolForTurret = tag.getBoolean("toolForTurretDestroying");
            final float turretBreakingSpeed = tag.getFloat("turretDestroyingSpeed");
            final boolean useTurretHardness = tag.getBoolean("useTurretBlockHardness");

            final boolean breakTileEntities = tag.getBoolean("breakTileEntities");

            breaking = new CustomMobBreaking(
                    breakSoftBlocks, toolForSoft, softDiggingSpeedMult, softDiggingSpeedMultNoTool,
                    breakStoneBlocks, toolForStone, stoneDiggingSpeedMult, stoneDiggingSpeedMultNoTool,
                    turretDestroying, toolForTurret, turretBreakingSpeed, useTurretHardness,
                    breakTileEntities
            );

        } catch (Exception e) {
            e.printStackTrace();
        }

        return breaking;
    }

    public static CustomMobBreaking processPrefer(CustomMobBreaking alpha, CustomMobBreaking beta) {
        CustomMobBreaking finalBreaking;

        boolean breakSoftBlocks = alpha.breakSoftBlocks;
        boolean toolForSoft = alpha.toolForSoft;
        float softDiggingSpeedMult = alpha.softDiggingSpeedMult;
        float softDiggingSpeedMultNoTool = alpha.softDiggingSpeedMultNoTool;

        boolean breakStoneBlocks = alpha.breakStoneBlocks;
        boolean toolForStone = alpha.toolForStone;
        float stoneDiggingSpeedMult = alpha.stoneDiggingSpeedMult;
        float stoneDiggingSpeedMultNoTool = alpha.stoneDiggingSpeedMultNoTool;

        boolean turretDestroying = alpha.turretDestroying;
        boolean toolForTurret = alpha.toolForTurret;
        float turretBreakingSpeed = alpha.turretBreakingSpeed;
        boolean useTurretHardness = alpha.useTurretHardness;

        boolean breakTileEntities = alpha.breakTileEntities;

        // TODO стоит ли переопределять разрешения???
        if (!alpha.breakSoftBlocks && beta.breakSoftBlocks) {
            breakSoftBlocks = true;
        }
        if (beta.softDiggingSpeedMult > alpha.softDiggingSpeedMult) {
            softDiggingSpeedMult = beta.softDiggingSpeedMult;
        }
        if (beta.softDiggingSpeedMultNoTool > alpha.softDiggingSpeedMultNoTool) {
            softDiggingSpeedMultNoTool = beta.softDiggingSpeedMultNoTool;
        }

        if (!alpha.breakStoneBlocks && beta.breakStoneBlocks) {
            breakStoneBlocks = true;
        }
        if (beta.stoneDiggingSpeedMult > alpha.stoneDiggingSpeedMult) {
            stoneDiggingSpeedMult = beta.stoneDiggingSpeedMult;
        }
        if (beta.stoneDiggingSpeedMultNoTool > alpha.stoneDiggingSpeedMultNoTool) {
            stoneDiggingSpeedMultNoTool = beta.stoneDiggingSpeedMultNoTool;
        }

        if (!alpha.turretDestroying && beta.turretDestroying) {
            turretDestroying = true;
        }
        if (beta.turretBreakingSpeed > alpha.turretBreakingSpeed) {
            turretBreakingSpeed = beta.turretBreakingSpeed;
        }

        if (!alpha.breakTileEntities && beta.breakTileEntities) {
            breakTileEntities = true;
        }

        finalBreaking = new CustomMobBreaking(
                breakSoftBlocks, toolForSoft, softDiggingSpeedMult, softDiggingSpeedMultNoTool,
                breakStoneBlocks, toolForStone, stoneDiggingSpeedMult, stoneDiggingSpeedMultNoTool,
                turretDestroying, toolForTurret, turretBreakingSpeed, useTurretHardness,
                breakTileEntities
        );
        return finalBreaking;
    }

    @Override
    public String toString() {
        return this.breakSoftBlocks + ", " + this.breakStoneBlocks + ", " + this.toolForSoft + ", " + this.toolForStone;
    }
}
