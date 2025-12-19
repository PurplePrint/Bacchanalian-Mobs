package com.purplerupter.bacchanalianmobs.breakblocks.util;

import com.purplerupter.bacchanalianmobs.aaalib.provider.entity.EntityLivingBaseDataProvider;
import com.purplerupter.bacchanalianmobs.etc.datastorage.CustomMobBreaking;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;

import javax.annotation.Nullable;

import static com.purplerupter.bacchanalianmobs.breakblocks.util.DiggingSpeed.getDiggingSpeed;

public class DiggingUtils {
    public static boolean isToolRequiredForBlock(final IBlockState blockState) {
        final String requiredTool = blockState.getBlock().getHarvestTool(blockState);
        return isToolRequiredForBlock(requiredTool);
    }

    public static boolean isToolRequiredForBlock(final @Nullable String requiredTool) {
        return requiredTool != null;
    }

//    public static boolean hasEffectiveTool(final @Nullable ItemStack heldItem, final @Nullable ItemStack offhand, final int harvestLevel, final Block block, final IBlockState state) {
//        final boolean useOffhandItem = heldItem == null || heldItem.isEmpty();
//
//        if (useOffhandItem) {
//            if (offhand == null || offhand.isEmpty()) {
//                // Ни одна рука не содержит предмета
//                return false;
//            }
//        }
//
//        final ItemStack itemStack = useOffhandItem ? offhand : heldItem;
//
//        boolean suitableTool = false;
//        String toolType = null;
//        for (final String type : itemStack.getItem().getToolClasses(itemStack)) {
//            if (block.isToolEffective(type, state)) {
//                suitableTool = true;
//                toolType = type;
//                break;
//            }
//        }
//
//        if (suitableTool) {
//            return itemStack.getItem().getHarvestLevel(itemStack, toolType, null, state) >= harvestLevel;
//
//        } else {
//            return false;
//        }
//    }

    public static boolean hasEffectiveTool(EntityLivingBaseDataProvider entity, final IBlockState state) {
        final Block block = state.getBlock();
        return hasEffectiveTool(
                entity.getMainHandStack(), entity.getOffHandStack(),
                block.getHarvestLevel(state),
                block, state
        );
    }

    public static boolean hasEffectiveTool(@Nullable ItemStack heldItem, @Nullable ItemStack offhand, int harvestLevel, final Block block, final IBlockState state) {
        final ItemStack itemStack = (heldItem == null || heldItem.isEmpty()) ? offhand : heldItem;
        if (itemStack == null || itemStack.isEmpty())
            return false;

        if (isUnbreakableBlock(state)) {
            return false;
        }

        for (final String toolType : itemStack.getItem().getToolClasses(itemStack)) {
            if (block.isToolEffective(toolType, state)) {
                final int toolLevel = itemStack.getItem().getHarvestLevel(itemStack, toolType, null, state);
                return toolLevel >= harvestLevel;
            }
        }

        return false;
    }

    private static boolean isUnbreakableBlock(IBlockState blockState) {
//        // TODO remove debug
//        if (blockState.getBlock().blockHardness < 0) {
//            System.out.println("Unbreakable block: " + blockState.getBlock().getRegistryName().toString());
//        }

        return blockState.getBlock().blockHardness < 0;
    }

    public static ItemStack chooseItemStack(final ItemStack mainhand, final ItemStack offhand) {
        if (mainhand == null || mainhand.isEmpty()) {
            if (offhand == null || offhand.isEmpty()) {
                return mainhand;

            } else {
                return offhand;
            }

        } else {
            return mainhand;
        }
    }

    public static float getTimeToDestroy(
            final CustomMobBreaking config, final IBlockState state, final boolean requiresTool, final boolean hasEfficientTool,
            final ItemStack mainhand, final ItemStack offhand
    ) {
        final boolean softBlock = !requiresTool;
        final ItemStack chosenStack = chooseItemStack(mainhand, offhand);

        final float origHardness = getOrigBlockHardness(state, chosenStack);

        if (softBlock) {
            return hasEfficientTool
                    ? origHardness * config.softDiggingSpeedMult
                    : origHardness * config.softDiggingSpeedMultNoTool;

        } else {
            return hasEfficientTool
                    ? origHardness * config.stoneDiggingSpeedMult
                    : origHardness * config.stoneDiggingSpeedMultNoTool;
        }
    }

    public static float getOrigBlockHardness(final IBlockState state, final ItemStack itemStack) {
        final float hardness = state.getBlock().blockHardness;
        if (hardness <= 0.0F) {
            return 0.0F;
        }

        return getDiggingSpeed(itemStack, state) / hardness;
    }

    public static boolean validBlockForDigging(final CustomMobBreaking config, final boolean hasEffectiveTool, final IBlockState blockState) {
        /*
        Разработчики Minecraft не предусмотрели установить требуемый инструмент для некоторых блоков (например - железная дверь).
        Поэтому я делаю fallback с использованием проверки, необходим ли инструмент, у материала, из которого сделан блок.
        Это работает, потому что система копания в Bacchanalian Mobs разделяет все блоки на "камень" и "не-камень"
        по принципу "кирка нужна" или "кирка не нужна".
         */
//        final boolean stoneBlock = blockState.getBlock().isToolEffective("pickaxe", blockState);
        final boolean stoneBlock;
        if (blockState.getBlock().getHarvestTool(blockState) == null) {
            // fallabck
            stoneBlock = !blockState.getMaterial().isToolNotRequired();
        } else {
            stoneBlock = blockState.getBlock().isToolEffective("pickaxe", blockState);
        }

        // TODO remove debug
        if (blockState.getBlock() == Blocks.IRON_DOOR) {
            System.out.println("It is iron door!" +
                    " Break stone blocks allowed? " + config.breakStoneBlocks +
                    " Tool for stone blocks? " + config.toolForStone +
                    " Is this block a stone? " + stoneBlock +
                    " Effective tool: " + blockState.getBlock().getHarvestTool(blockState)
                    + " Material: " + blockState.getMaterial()
            );

            if (!config.breakStoneBlocks && stoneBlock) {
                System.out.println("Stone block -> Stone blocks are forbidden -> false");
                return false;
            }

            if (!config.breakSoftBlocks && !stoneBlock) {
                System.out.println("Soft block -> Soft blocks are forbidden -> false");
                return false;
            }

            if (config.toolForStone && stoneBlock && !hasEffectiveTool) {
                System.out.println("Stone block and tool is required -> Has no tool -> false");
                return false;
            }

            if (config.toolForSoft && !stoneBlock && !hasEffectiveTool) {
                System.out.println("Soft block and tool is required -> Has no tool -> false");
                return false;
            }

            return true;
        }

        if (!config.breakStoneBlocks && stoneBlock) {
            return false;
        }

        if (!config.breakSoftBlocks && !stoneBlock) {
            return false;
        }

        if (config.toolForStone && stoneBlock && !hasEffectiveTool) {
            return false;
        }

        if (config.toolForSoft && !stoneBlock && !hasEffectiveTool) {
            return false;
        }

        return true;
    }

//    @Nullable
//    public static ItemStack getHeldItem(final Entity entity) {
//
//    }
//
//    public static ItemStack getHeldItem(final @Nullable ItemStack mainHand, final @Nullable ItemStack offHand) {
//
//    }
}