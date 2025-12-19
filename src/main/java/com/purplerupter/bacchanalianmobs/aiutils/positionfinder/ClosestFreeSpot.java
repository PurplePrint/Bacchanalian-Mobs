package com.purplerupter.bacchanalianmobs.aiutils.positionfinder;

import com.purplerupter.bacchanalianmobs.BacchanalianMobs;
import com.purplerupter.bacchanalianmobs.aiutils.passability.SimpleFreeSpaceChecker;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.Random;

/**
 * Ищет ближайшее свободное место.
 * Сценарий использования: Если целевой блок занят, найти ближайший свободный в непосредственной близости от него
 */
public class ClosestFreeSpot {

    public static final int defaultCheckX = 5;
    public static final int defaultCheckY = 5;
    public static final int defaultCheckZ = 5;

    @Nullable
    public static BlockPos get(IBlockAccess access, BlockPos origin) {
        return get(access, origin, getRandom(access), defaultCheckX, defaultCheckY, defaultCheckZ);
    }

    private static Random getRandom(IBlockAccess access) {
        if (access instanceof World) {
            return ((World) access).rand;
        } else {
            return BacchanalianMobs.random;
        }
    }

    @Nullable
    public static BlockPos get(IBlockAccess access, BlockPos origin, Random random, int checkX, int checkY, int checkZ) {
        if (condition(access, origin)) {
            return origin;
        }

        // TODO переделать код ниже
        if (true) {

            // Обход по спирали: сначала по расстоянию, потом все смещения по x/y/z
            int maxDistance = Math.max(
                    Math.max(checkX, checkY),
                    checkZ
            );
            for (int dist = 1; dist <= maxDistance; dist++) {
                for (int dx = -dist; dx <= dist; dx++) {
                    for (int dy = -dist; dy <= dist; dy++) {
                        for (int dz = -dist; dz <= dist; dz++) {

                            // проверяем только границу куба (спираль)
                            if (Math.abs(dx) != dist && Math.abs(dy) != dist && Math.abs(dz) != dist)
                                continue;

                            // ограничиваем по заданным checkX/Y/Z
                            if (Math.abs(dx) > checkX || Math.abs(dy) > checkY || Math.abs(dz) > checkZ)
                                continue;

                            BlockPos candidate = origin.add(dx, dy, dz);
                            if (condition(access, candidate)) {
                                return candidate;
                            }

                        }
                    }
                }
            }

        }

        return null; // ничего не найдено
    }

    private static boolean condition(IBlockAccess access, BlockPos candidate) {
//        return access.getBlockState(candidate).getMaterial().isReplaceable();
        return SimpleFreeSpaceChecker.isFreeSpace(access, candidate);
    }
}