package com.purplerupter.bacchanalianmobs.aiutils.positionfinder;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.Random;

@Deprecated
public class GetFreeRandomPosNearby {
    public static BlockPos getFreeRandomPosNearby(World world, BlockPos center,
                                                  int minDistanceXZ, int maxDistanceXZ, int minDistanceY, int maxDistanceY
    ) {
        return getFreeRandomPosNearby(
                world, center, minDistanceXZ, maxDistanceXZ, minDistanceY, maxDistanceY,
                false, true, true, true
        );
    }

    public static BlockPos getFreeRandomPosNearby(
            World world, BlockPos center,
            int minDistanceXZ, int maxDistanceXZ, int minDistanceY, int maxDistanceY,
            boolean avoidNoCollisionObjects, boolean avoidWater, boolean avoidLava, boolean avoidOtherLiquids
    ) {
        // TODO а что делать с кодом поиска места спавна для рейда?
        return null;
    }

    public static double randomPosInsideTheBlock(EntityLiving entity) {
        return randomPosInsideTheBlock(entity.getRNG());
    }

    public static double randomPosInsideTheBlock(Random random) {
        return random.nextDouble() - 0.5D;
    }
}
