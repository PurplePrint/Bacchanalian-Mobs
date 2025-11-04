package com.purplerupter.bacchanalianmobs.etc.datastorage;

import com.purplerupter.bacchanalianmobs.aaalib.util.enumutils.SerializableEnum;
import net.minecraft.nbt.NBTTagCompound;

public class CustomMobPillarBreaking {
    public final float minimumHeightDifference;
    public final HeightDifferenceMode heightDifferenceMode;
    public final float heightOfFirstBlock;
    public final FirstBlockSelectionMode firstBlockSelectionMode;
    public final boolean breakLevitatedConstructions;

    public final int maximumBlocksInPillarConstruction;

    public final byte chanceToConstructionGoingLower;

    public final float fallingBlocksAtATime;
    public final FallingBlocksMode fallingBlocksMode;

    public CustomMobPillarBreaking(
            float minimumHeightDifference, HeightDifferenceMode heightDifferenceMode,
            float heightOfFirstBlock, FirstBlockSelectionMode firstBlockSelectionMode, boolean breakLevitatedConstructions,
            int maximumBlocksInPillarConstruction,
            byte chanceToConstructionGoingLower,
            float fallingBlocksAtATime, FallingBlocksMode fallingBlocksMode
    ) {
        this.minimumHeightDifference = minimumHeightDifference;
        this.heightDifferenceMode = heightDifferenceMode;
        this.heightOfFirstBlock = heightOfFirstBlock;
        this.firstBlockSelectionMode = firstBlockSelectionMode;
        this.breakLevitatedConstructions = breakLevitatedConstructions;
        this.maximumBlocksInPillarConstruction = maximumBlocksInPillarConstruction;
        this.chanceToConstructionGoingLower = chanceToConstructionGoingLower;
        this.fallingBlocksAtATime = fallingBlocksAtATime;
        this.fallingBlocksMode = fallingBlocksMode;
    }

    public static boolean isInvalidEnum(CustomMobPillarBreaking pillarBreaking) {
        if (pillarBreaking.heightDifferenceMode == HeightDifferenceMode.DEFAULT
                || pillarBreaking.firstBlockSelectionMode == FirstBlockSelectionMode.DEFAULT
                || pillarBreaking.fallingBlocksMode == FallingBlocksMode.DEFAULT
        ) {
            return true;
        }

        return false;
    }

    public static boolean isInvalidNumbers(CustomMobPillarBreaking pillarBreaking) {
        if (pillarBreaking.minimumHeightDifference <= 0) {
            return true;
        }
        if (pillarBreaking.chanceToConstructionGoingLower <= 0) {
            return true;
        }
        if (pillarBreaking.maximumBlocksInPillarConstruction <= 4) {
            return true;
        }

        return false;
    }

    public static CustomMobPillarBreaking readFromNBT(NBTTagCompound tag) {
        CustomMobPillarBreaking pillarBreaking = null;

        try {
            final float minimumHeightDifference = tag.getFloat("minimumHeightDifference");
            final HeightDifferenceMode heightDifferenceMode = SerializableEnum.fromByte(HeightDifferenceMode.class, tag.getByte("heightDifferenceMode"));
            final float heightOfFirstBlock = tag.getFloat("heightOfFirstBlock");
            final FirstBlockSelectionMode firstBlockSelectionMode = SerializableEnum.fromByte(FirstBlockSelectionMode.class, tag.getByte("firstBlockSelectionMode"));
            final boolean breakLevitatedConstructions = tag.getBoolean("breakLevitatedConstructions");
            final int maximumBlocksInPillarConstruction = tag.getInteger("maximumBlocksInPillarConstruction");
            final byte chanceToConstructionGoingLower = tag.getByte("chanceToConstructionGoingLower");
            final float fallingBlocksAtATime = tag.getFloat("fallingBlocksAtATime");
            final FallingBlocksMode fallingBlocksMode = SerializableEnum.fromByte(FallingBlocksMode.class, tag.getByte("fallingBlocksMode"));

            pillarBreaking = new CustomMobPillarBreaking(
                    minimumHeightDifference, heightDifferenceMode,
                    heightOfFirstBlock, firstBlockSelectionMode, breakLevitatedConstructions,
                    maximumBlocksInPillarConstruction,
                    chanceToConstructionGoingLower,
                    fallingBlocksAtATime, fallingBlocksMode
            );

        } catch (Exception e) {
            e.printStackTrace();
        }

        return pillarBreaking;
    }

    public static CustomMobPillarBreaking processPrefer(CustomMobPillarBreaking alpha, CustomMobPillarBreaking beta) {
        CustomMobPillarBreaking finalPillarBreaking;

        float minimumHeightDifference = alpha.minimumHeightDifference;
        HeightDifferenceMode heightDifferenceMode = alpha.heightDifferenceMode;
        float heightOfFirstBlock = alpha.heightOfFirstBlock;
        FirstBlockSelectionMode firstBlockSelectionMode = alpha.firstBlockSelectionMode;
        boolean breakLevitatedConstructions = alpha.breakLevitatedConstructions;
        int maximumBlocksInPillarConstruction = alpha.maximumBlocksInPillarConstruction;
        byte chanceToConstructionGoingLower = alpha.chanceToConstructionGoingLower;
        float fallingBlocksAtATime = alpha.fallingBlocksAtATime;
        FallingBlocksMode fallingBlocksMode = alpha.fallingBlocksMode;

        if (alpha.heightDifferenceMode == beta.heightDifferenceMode) {
            if (beta.minimumHeightDifference > alpha.minimumHeightDifference) {
                minimumHeightDifference = beta.minimumHeightDifference;
            }
        }
        if (alpha.firstBlockSelectionMode == beta.firstBlockSelectionMode) {
            if (beta.heightOfFirstBlock > alpha.heightOfFirstBlock) {
                heightOfFirstBlock = beta.heightOfFirstBlock;
            }
        }
        if (beta.breakLevitatedConstructions && !alpha.breakLevitatedConstructions) {
            breakLevitatedConstructions = true;
        }
        if (beta.maximumBlocksInPillarConstruction > alpha.maximumBlocksInPillarConstruction) {
            maximumBlocksInPillarConstruction = beta.maximumBlocksInPillarConstruction;
        }
        if (beta.chanceToConstructionGoingLower > alpha.chanceToConstructionGoingLower) {
            chanceToConstructionGoingLower = beta.chanceToConstructionGoingLower;
        }
        if (alpha.fallingBlocksMode == beta.fallingBlocksMode) {
            if (beta.fallingBlocksAtATime > alpha.fallingBlocksAtATime) {
                fallingBlocksAtATime = beta.fallingBlocksAtATime;
            }
        }

        finalPillarBreaking = new CustomMobPillarBreaking(
                minimumHeightDifference, heightDifferenceMode,
                heightOfFirstBlock, firstBlockSelectionMode, breakLevitatedConstructions,
                maximumBlocksInPillarConstruction,
                chanceToConstructionGoingLower,
                fallingBlocksAtATime, fallingBlocksMode
        );

        return finalPillarBreaking;
    }

    public enum HeightDifferenceMode implements SerializableEnum {
        DEFAULT,
        NORMAL,
        RELATIVE
        ;
    }

    public enum FirstBlockSelectionMode implements SerializableEnum {
        DEFAULT,
        NORMAL,
        RELATIVE
        ;
    }

    public enum FallingBlocksMode implements SerializableEnum {
        DEFAULT,
        NORMAL,
        RELATIVE
        ;
    }
}