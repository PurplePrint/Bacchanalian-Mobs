package com.purplerupter.bacchanalianmobs.aiutils.positionfinder.utils;

import com.purplerupter.bacchanalianmobs.raid.config.object.RaidMobSpawn;
import net.minecraft.block.Block;
import net.minecraft.block.BlockLiquid;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

import java.util.Random;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;

// TODO переименовать и перенести в другой пакет (а надо ли?)
public class BlockPosFinderUtils {

    public static boolean isValidSpotForFire(World world, BlockPos pos) {
        IBlockState state = world.getBlockState(pos);
        Block block = state.getBlock();

        if (block == Blocks.AIR) {
            return true;
        }

        if (block == Blocks.FIRE) {
            return false;
        }

        if (block instanceof BlockLiquid) {
            return false;
        }

        if (state.getMaterial().isReplaceable()) {
            return true; // Снег, трава, цветы - проходимые, но замедляющие
        }

        return false;
    }

    public static boolean isValidSpotForLava(World world, BlockPos pos) {
        final IBlockState state = world.getBlockState(pos);
        final Block block = state.getBlock();

        if (block == Blocks.AIR) {
            return true;
        }

        if (block instanceof BlockLiquid) {
            return false;
        }

        final AxisAlignedBB collisionBox = state.getCollisionBoundingBox(world, pos);
//        if (collisionBox == null || collisionBox.maxY - collisionBox.minY < 1.0) {
        if (collisionBox == null || collisionBox.maxY - collisionBox.minY < 0.68) {
            return true; // Блок не занимает всю клетку и считается проходимым
        }

        if (state.getMaterial().isReplaceable()) {
            return true; // Снег, трава, цветы - проходимые, но замедляющие
        }

        return false;
    }

    public static int getNearbyPos(double startPos, RaidMobSpawn config, Random random) {
        return getNearbyPos(startPos, config, random, false);
    }

    public static int getNearbyPos(double startPos, RaidMobSpawn config, Random random, boolean yMode) {
        return getNearbyPos(startPos, config.maximumDistance, config.minimumDistance, random, yMode);
    }

    public static int getNearbyPos(double startPos, int maximumDistance, int minimumDistance, Random random, boolean yMode) {
        int pos = getRandomShift(startPos, maximumDistance, minimumDistance, random);

        if (yMode) {
            if (pos < 0 || pos > 255) { // TODO hardcoded = incompatible with Cubic Chunks. bruh, nvm...
                int triesLeft = 120;
                while ( (pos < 0 || pos > 255) && triesLeft > 0 ) {
                    triesLeft--;
                    pos = getRandomShift(startPos, maximumDistance, minimumDistance, random);
                }
                if (triesLeft <= 0 && (pos < 0 || pos > 255)) {
                    if (debug) { System.out.println("ERROR! The attempt limit has been reached" +
                            ", but it was still not possible to find a random position within the vertical boundary of the world!"); }
                }
            }
        }

        return pos;
    }

    public static int getRandomShift(double startPos, int max, int min, Random random) {
        return MathHelper.floor(startPos) + (min + 1)
                + ( random.nextInt(max - min) * (random.nextBoolean() ? 1 : -1) );
    }
}
