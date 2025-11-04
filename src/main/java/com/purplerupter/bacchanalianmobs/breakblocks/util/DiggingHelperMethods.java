package com.purplerupter.bacchanalianmobs.breakblocks.util;

import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EntityLiving;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class DiggingHelperMethods {
    public static boolean canHarvest(IBlockState block, ItemStack item) {
        return block.getMaterial().isToolNotRequired()
                || (item != null && (item.getItem().canHarvestBlock(block, item)));
    }

    public static float getBlockStrength(EntityLiving entityLiving, IBlockState state, World world, BlockPos pos) {
        float hardness = world.getBlockState(pos).getBlockHardness(world, pos);
        if (hardness < 0.0F) {
            return 0.0F;
        }

        ItemStack mainHand = entityLiving.getHeldItemMainhand();
        ItemStack offhand = entityLiving.getHeldItemOffhand();
        if (canHarvest(state, mainHand)) {
            return getBreakSpeed(entityLiving, mainHand, state) / hardness / 30F;

        } else if (canHarvest(state, offhand)) {
            return getBreakSpeed(entityLiving, offhand, state) / hardness / 30F;

        } else {
            return getBreakSpeed(entityLiving, mainHand, state) / hardness / 100F;
        }
    }

    public static float getBreakSpeed(EntityLiving entityLiving, ItemStack stack, IBlockState state) {
        float destroySpeed = (stack == null ? 1.0F : stack.getItem().getDestroySpeed(stack, state));

        if (destroySpeed > 1.0F) {
            int efficiency = EnchantmentHelper.getEfficiencyModifier(entityLiving);

            if (efficiency > 0 && stack != null) {
                float f1 = (float) (efficiency * efficiency + 1);
                boolean canHarvest = stack.canHarvestBlock(state);

                if (!canHarvest && destroySpeed <= 1.0F) {
                    destroySpeed += f1 * 0.08F;
                } else {
                    destroySpeed += f1;
                }
            }
        }

        if (entityLiving.isPotionActive(Potion.getPotionFromResourceLocation("minecraft:haste"))) {
            destroySpeed *= 1.0F + (float) (entityLiving.getActivePotionEffect(Potion.getPotionFromResourceLocation("minecraft:haste")).getAmplifier() + 1) * 0.2F;
        }

        if (entityLiving.isPotionActive(Potion.getPotionFromResourceLocation("minecraft:mining_fatigue"))) {
            destroySpeed *= 1.0F - (float) (entityLiving.getActivePotionEffect(Potion.getPotionFromResourceLocation("minecraft:mining_fatigue")).getAmplifier() + 1) * 0.2F;
        }

        if (entityLiving.isInsideOfMaterial(Material.WATER) && !EnchantmentHelper.getAquaAffinityModifier(entityLiving)) {
            destroySpeed /= 5.0F;
        }

        if (!entityLiving.onGround) {
            destroySpeed /= 5.0F;
        }

        return (destroySpeed < 0 ? 0 : destroySpeed);
    }
}