package com.purplerupter.bacchanalianmobs.aiutils.passability;

import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;

/**
 * Универсальная утилита. Проверяет, свободно ли место на координатах XYZ.
 * Простой аналог сложного класса "ComplexFreeSpaceChecker"
 */
public class SimpleFreeSpaceChecker {
    public static boolean isFreeSpace(IBlockAccess access, BlockPos pos) {
        return access.getBlockState(pos).getMaterial().isReplaceable();
    }
}