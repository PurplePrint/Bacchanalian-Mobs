package com.purplerupter.bacchanalianmobs.aiutils;

import com.purplerupter.bacchanalianmobs.aiutils.passability.ComplexFreeSpaceChecker;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class BlockAboveAbyss {

    public static final float thresholdDefault = 0.7F;

    public static boolean isBlockAboveAbyss(final World world, final BlockPos blockPos, final short abyssSize) {
        return isBlockAboveAbyss(world, blockPos, abyssSize, thresholdDefault);
    }

    public static boolean isBlockAboveAbyss(final World world, final BlockPos blockPos, final short abyssSize, float threshold) {
        short abyssCounter = 0;
        for (short i = 1; i <= abyssSize; i++) {
            BlockPos newPos = blockPos.down(i);
            if (ComplexFreeSpaceChecker.isEmptyBlock(world, newPos, world.getBlockState(newPos), false, true, true)) {
                abyssCounter += 1;
            }

            // Оптимизация
            if (abyssCounter >= 2 && abyssCounter >= Math.ceil(abyssSize * threshold)) {
                return true;
            }
        }

        return abyssCounter >= 2 && abyssCounter >= Math.ceil(abyssSize * threshold);
    }
}
