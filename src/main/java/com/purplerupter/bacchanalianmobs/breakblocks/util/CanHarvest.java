package com.purplerupter.bacchanalianmobs.breakblocks.util;

import com.purplerupter.bacchanalianmobs.aaalib.cache.data.entity.CachedEntityData;
import com.purplerupter.bacchanalianmobs.aaalib.cache.data.world.WorldImitation;
import com.purplerupter.bacchanalianmobs.aaalib.debug.Crash;
import com.purplerupter.bacchanalianmobs.etc.datastorage.CustomMobBreaking;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLiving;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;

import javax.annotation.Nullable;

import static com.purplerupter.bacchanalianmobs.breakblocks.util.MultipliedBlockHardness.isEffectiveToolForBlock;

public class CanHarvest {
    // TODO remove debug

//    public static boolean canHarvest(final EntityLiving entity, final BlockPos pos, @Nullable final CustomMobBreaking config) {
//        return canHarvest(entity, pos, config, false);
//    }

    public static boolean canHarvest(final EntityLiving entity, final BlockPos pos, @Nullable final CustomMobBreaking config) {
        return canHarvest(null, null, entity, pos, config);
    }

    @Deprecated // TODO "deprecated" т.к. единственное использование - в старом классе WalkNodeProcessor
    public static boolean canHarvest(
            final CachedEntityData cachedEntity, final WorldImitation worldImitation,
            final BlockPos pos, @Nullable final CustomMobBreaking config
    ) {
        return canHarvest(cachedEntity, worldImitation, null, pos, config);
    }

    public static boolean canHarvest(
            final @Nullable CachedEntityData cachedEntity, final @Nullable WorldImitation worldImitation,
            final @Nullable EntityLiving entity, final BlockPos pos, final @Nullable CustomMobBreaking config
    ) {
//        if (debug) { System.out.println("The canHarvest method called. The config object is: " + config); }
        if (config == null) {
            // TODO remove debug
            System.err.println("=========================================");
            System.err.println("The BreakBlocks (Digging) config is null!");
            System.err.println("=========================================");
            StackTraceElement[] stack = Thread.currentThread().getStackTrace();
            for (int i = 2; i < stack.length; i++) {
                System.out.println(stack[i]);
            }
            Crash.crashGameIfAllowed();
            return false;
        }

        final boolean async;
        if (cachedEntity != null && worldImitation != null) {
            async = true;
        } else if (entity != null) {
            async = false;
        } else {
            throw new RuntimeException("Invalid argument set for 'canHarvest' method: an important object is null");
//            Crash.crashGame();
        }

//        final IBlockState state = entity.world.getBlockState(pos);
        final IBlockState state;
        if (async) {
            state = worldImitation.getBlockState(pos);
        } else {
            state = entity.world.getBlockState(pos);
        }

        // В getBlockHardness() не нужен World. В исходниках видно, параметр не используется. Однако - другие моды могут переопределять метод, и использовать World.
        final float hardness = state.getBlockHardness((async ? null : entity.world), pos);

//        if (!state.getMaterial().isSolid() || state.getBlockHardness(entity.world, pos) < 0.0f) {
        if (!state.getMaterial().isSolid() || hardness < 0.0f) {
//            if (debug) { System.out.println("The material is not solid or block hardness is less than 0. Return false!"); }
            return false;
        }

        final Block block = state.getBlock();

        // Получаем уровень добычи для блока
        int harvestLevel = block.getHarvestLevel(state);
        String requiredTool = block.getHarvestTool(state);
        boolean isSoftBlock = requiredTool == null;
        final ItemStack heldItem;
        if (async) {
//            heldItem = !cachedEntity.mainHandStack.isEmpty() ? cachedEntity.mainHandStack : cachedEntity.offHandStack; // TODO offhand item use
            heldItem = null; // TODO offhand item use
        } else {
            heldItem = entity.getHeldItemMainhand();
        }
//        boolean hasEffectiveTool = isEffectiveToolForBlock(entity.getHeldItemMainhand(), block, state);
        boolean hasEffectiveTool = isEffectiveToolForBlock(heldItem, block, state);

//        if (debug) { System.out.println("The requiredTool is " + requiredTool + " // The harvestLevel is: " + harvestLevel +
//                " // The isSoftBlock is: " + isSoftBlock + " // The hasEffectiveTool is: " + hasEffectiveTool); }

        // Логика для мягких блоков
        if (isSoftBlock) {
//            if (debug) { System.out.println("This is a soft block"); }
            if (!config.breakSoftBlocks) {
//                if (debug) { System.out.println("The 'Break soft blocks' from config is false, so return false"); }
                return false; // Запрещено ломать мягкие блоки
            }

            // Если для мягких блоков требуется инструмент, проверяем наличие инструмента у моба
            if (config.toolForSoft && !hasEffectiveTool) {
//                if (debug) { System.out.println("The 'Tool for soft' from config is false, so return false"); }
                return false; // Инструмент обязателен, но его нет
            }

//            if (debug) { System.out.println("Return true"); }
            return true; // Мягкий блок можно ломать
        }

//        if (debug) { System.out.println("This is not a soft block (i.e. - stone block)"); }

        // Логика для каменных блоков
//        if (!config.has("Break stone blocks") // Если в конфиге не указаны каменные блоки - значит их запрещено копать
//                || !config.get("Break stone blocks").getAsBoolean()) {
        if (!config.breakStoneBlocks) {
//            if (debug) { System.out.println("The 'Break stone blocks' from config is false, so return false"); }
            return false; // Запрещено ломать каменные блоки
        }

        // Если для каменных блоков требуется инструмент, проверяем наличие подходящего инструмента
        if (config.toolForStone && !hasEffectiveTool) {
//            if (debug) { System.out.println("The 'Tool for stone' from config is false, so return false"); }
            return false; // Инструмент обязателен, но его нет
        }

//        if (debug) { System.out.println("Return true"); }
        return true; // Каменный блок можно ломать
    }
}
