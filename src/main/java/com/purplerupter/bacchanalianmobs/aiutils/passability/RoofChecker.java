package com.purplerupter.bacchanalianmobs.aiutils.passability;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLiving;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;

public class RoofChecker {

//    public static final double RADIUS_MULTIPLIER_DEFAULT = 1.6F;
    public static final double RADIUS_MULTIPLIER_DEFAULT = 4;

    public enum HeightSelectionMode {
        DEFAULT,
        MINIMUM_HEIGHT,
        MOB_HEIGHT_TWICE
        ;
    }

    public static boolean isRoofTooClose(EntityLiving mob) {
//        return isRoofTooClose(mob, 1, 0);
//        return isRoofTooClose(mob, 1, getDefaultRadius(mob));
        return isRoofTooClose(mob, HeightSelectionMode.MINIMUM_HEIGHT);
    }

    public static boolean isRoofTooClose(EntityLiving mob, HeightSelectionMode heightMode) {
        int blocksAbove;
        switch (heightMode) {
            case MINIMUM_HEIGHT:
                blocksAbove = 1;
                break;
            case MOB_HEIGHT_TWICE:
                blocksAbove = (int) (Math.floor(mob.height));
                break;
            default:
                blocksAbove = 1;
                break;
        }
        return isRoofTooClose(mob, blocksAbove, getDefaultRadius(mob));
    }

    public static boolean isRoofTooClose(EntityLiving mob, int blocksAbove) {
        return isRoofTooClose(mob, blocksAbove, getDefaultRadius(mob));
    }

    private static int getDefaultRadius(EntityLiving mob) {
        return (int) (Math.floor(mob.width * RADIUS_MULTIPLIER_DEFAULT));
    }

    public static boolean isRoofTooClose(EntityLiving mob, int blocksAbove, int radius) {
        if (blocksAbove <= 0) {
            blocksAbove = 1;
        }
        if (radius < 0) {
            radius = 0;
        }

        BlockPos topPosOfTheMob = new BlockPos(mob.posX, mob.posY + mob.height, mob.posZ);
        World world = mob.world;

        if (!isBlockPassable(world, topPosOfTheMob)) {
            printDebug();
            return true;
        }

        for (int i = 1; i <= blocksAbove; i++) {
            int y = topPosOfTheMob.getY() + i;

            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    BlockPos checkPos = new BlockPos(
                            topPosOfTheMob.getX() + dx,
                            y,
                            topPosOfTheMob.getZ() + dz
                    );

                    if (!isBlockPassable(world, checkPos)) {
                        printDebug();
                        return true;
                    }
                }
            }
        }

        return false;
    }

    private static boolean isBlockPassable(World world, BlockPos pos) {
        IBlockState state = world.getBlockState(pos);
//        Block block = state.getBlock();
//        return block.isAir(state, world, pos) || block.isPassable(world, pos);
        return FreeSpaceChecker.isAbyssBlock(world, pos, state, false, false, false);
    }

    private static void printDebug() {
        if (debug) {
            System.out.println("A roof layer is too close to the mob! Cannot trigger parrot riding.");
        }
    }
}

