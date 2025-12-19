package com.purplerupter.bacchanalianmobs.aiutils.passability;

import net.minecraft.block.Block;
import net.minecraft.block.BlockLiquid;
import net.minecraft.block.BlockSnow;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Универсальный метод, который проверяет - пустой ли блок на этих координатах XYZ, или занят.
 * Доступны опции, так как определение "занят/не за нят" может подразумевать разные свойства в разных условиях.
 * Метод комплексный (сложный). У него есть простой аналог.
 */
public class ComplexFreeSpaceChecker {
    public static final Set<Block> PSEUDO_NOT_FULL_BLOCKS = new HashSet<>();
    public static final float defaultCollisionMaxSize = 0.68F;

    public static void initPseudoNotFullBlocks(@Nullable List<Block> additionalBlocks) {
        PSEUDO_NOT_FULL_BLOCKS.addAll(Arrays.asList(
                Blocks.GLASS,
                Blocks.ICE, Blocks.PACKED_ICE, Blocks.FROSTED_ICE
        ));
        if (additionalBlocks != null && !additionalBlocks.isEmpty()) {
            PSEUDO_NOT_FULL_BLOCKS.addAll(additionalBlocks); // задел на будущее
        }
    }

    private static final float SNOW_LAYER_HEIGHT = 0.125F;


    public static boolean isEmptyBlock(World world, BlockPos pos, IBlockState state) {
        return isEmptyBlock(world, pos, state, true, true, true);
    }

    public static boolean isEmptyBlock(World world, BlockPos pos, IBlockState state, boolean liquidsStandsForEmpty, boolean collisionAllowed, boolean fullBlockCheck) {
        return isEmptyBlock(world, pos, state, liquidsStandsForEmpty, collisionAllowed ? defaultCollisionMaxSize : Float.MIN_VALUE, fullBlockCheck);
    }

    public static boolean isEmptyBlock(World world, BlockPos pos, IBlockState state, boolean liquidsStandsForEmpty, float collisionMaxSize, boolean fullBlockCheck) {
        Block block = state.getBlock();
        Material material = state.getMaterial();

        if (block == Blocks.AIR) {
//            if (debug) { System.out.println("It's air"); } // TODO debug spam
            return true;
        }
//        if (block.isPassable(world, pos)) {
//            if (debug) { System.err.println("Passable block"); }
//            return true;
//        }

        if (block instanceof BlockLiquid) {
//            if (debug) { System.out.println("It's liquid, so: " + liquidsStandsForEmpty); }  // TODO debug spam
            return liquidsStandsForEmpty;
        }

        /*
        Снег по этой проверке считается проходимым.
        Однако - у снега есть слои, и если слоёв много - это может мешать движению
         */
        if (block == Blocks.SNOW_LAYER) {
            int layers = state.getValue(BlockSnow.LAYERS);
            // TODO сделать проверку хитбокса
//            return false;
            if (collisionMaxSize != Float.MIN_VALUE) {
                return layers * SNOW_LAYER_HEIGHT < collisionMaxSize;
            } else {
                return false;
            }
        }

        if (material.isReplaceable()) {
            // Этот блок можно заменить, просто установив новый на его месте, или смыть водой
//            if (debug) { System.out.println("Its material is replaceable"); }  // TODO debug spam
            return true;
        }
        if (!material.blocksMovement()) {
//            if (debug) { System.out.println("Its material does not block movement"); }  // TODO debug spam
            return true;
        }

        // 3. Проверка, является ли блок "проходимым" (неполным)
        // TODO Эта проверка иногда будет иметь противоположные результаты:
        // Её СТОИТ проводить, когда нужно удостовериться, что блок - надёжный, то есть полноценный,
        // И НЕ СТОИТ проводить, когда нужно удостовериться, что пространство в этом BlockPos полностью пустое.
        if (fullBlockCheck) {
            if (!state.isFullBlock() || !state.isOpaqueCube()) {
                if (isPseudoNotFullBlock(block)) {
//                    if (debug) { System.out.println("'(!state.isFullBlock() || !state.isOpaqueCube())', " +
//                            "but this is a real block (for example - ice blocks or glass), so - false"); }  // TODO debug spam
                    return false;
                }
//                if (debug) { System.out.println("'(!state.isFullBlock() || !state.isOpaqueCube())', so - true"); }  // TODO debug spam
                return true;
            }
        }

        // Если луч проходит сквозь блок (например - блок огня), то этот блок пустой
        // Излишняя проверка, дублирующаяся другими проверками здесь, но, возможно, будет иметь смысл со сторонними модами
        if (!block.canCollideCheck(state, false)) {
//            if (debug) { System.out.println("'block.canCollideCheck()' is false, so - true"); }  // TODO debug spam
            return true;
        }

        if (collisionMaxSize != Float.MIN_VALUE) {
            AxisAlignedBB collisionBox = state.getCollisionBoundingBox(world, pos);
            if (collisionBox == null || collisionBox.maxY - collisionBox.minY < collisionMaxSize) {
//                if (debug) { System.out.println("Collision box is null or too small, so - true"); }  // TODO debug spam
                return true; // Блок не занимает всю клетку и считается проходимым
            }
        }

        // Если блок не попал под предыдущие условия, он считается непрозрачным препятствием
//        if (debug) { System.out.println("This is a normal block (not passable). Return false"); }  // TODO debug spam
        return false;
    }

    private static boolean isPseudoNotFullBlock(Block block) {
        return PSEUDO_NOT_FULL_BLOCKS.contains(block);
    }
}