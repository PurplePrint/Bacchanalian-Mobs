package com.purplerupter.bacchanalianmobs.breakblocks.util;

import com.purplerupter.bacchanalianmobs.aaalib.provider.entity.EntityLivingBaseDataProvider;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.MobEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class DiggingSpeed {
    public static float getDiggingSpeed(final EntityLivingBase entity, final World world, final BlockPos pos) {
        final ItemStack heldItem = entity.getHeldItem(EnumHand.MAIN_HAND);
        float f = heldItem.isEmpty() ? 1.0f : heldItem.getDestroySpeed(world.getBlockState(pos));

        if (f > 1.0f) {
            final short i = (short) EnchantmentHelper.getEfficiencyModifier(entity);
            if (i > 0 && !heldItem.isEmpty()) { f += i * i + 1; }
        }

        if (entity.isPotionActive(MobEffects.HASTE)) {
            f *= 1.0f + (entity.getActivePotionEffect(MobEffects.HASTE).getAmplifier() + 1) * 0.2f;
        }

        if (entity.isPotionActive(MobEffects.MINING_FATIGUE)) {
            float f2;
            switch (entity.getActivePotionEffect(MobEffects.MINING_FATIGUE).getAmplifier()) {
                case 0: { f2 = 0.3f; break; }
                case 1: { f2 = 0.09f; break; }
                case 2: { f2 = 0.0027f; break; }
                default: { f2 = 0.00002f; break; }
            }
            f *= f2;
        }

        if (entity.isInsideOfMaterial(Material.WATER) && !EnchantmentHelper.getAquaAffinityModifier(entity)) { f /= 5.0f; }
        if (!entity.onGround) { f /= 5.0f; }
//        if (debug) { System.out.println("The digging speed is: " + f); }
        return Math.max(f, 0.0f);
    }

    // TODO это правильный метод, а остальное - как прослойка совместимости, но потом под рефрактор
    // TODO предоставить доступ к данным моба, используя либо Entity напрямую, либо снимок для асинхронной работы
    public static float getDiggingSpeed(final ItemStack itemStack, final IBlockState blockState) {
        float toolDestroySpeed = (itemStack == null || itemStack.isEmpty()) ? 1.0f : itemStack.getDestroySpeed(blockState);

        if (toolDestroySpeed > 1.0f) {
            // TODO
//            final short i = (short) EnchantmentHelper.getEfficiencyModifier(entity);
            final short i = (short) 0;
            if (i > 0 && !itemStack.isEmpty()) {
                toolDestroySpeed += i * i + 1;
            }
        }

        // TODO
//        if (entity.isPotionActive(MobEffects.HASTE)) {
        if (false) {
//            toolDestroySpeed *= 1.0f + (entity.getActivePotionEffect(MobEffects.HASTE).getAmplifier() + 1) * 0.2f;
            toolDestroySpeed *= 1.0f + (0 + 1) * 0.2f;
        }

        // TODO
//        if (entity.isPotionActive(MobEffects.MINING_FATIGUE)) {
        if (false) {
            float f2;
//            switch (entity.getActivePotionEffect(MobEffects.MINING_FATIGUE).getAmplifier()) {
            switch (0) {
                case 0: { f2 = 0.3f; break; }
                case 1: { f2 = 0.09f; break; }
                case 2: { f2 = 0.0027f; break; }
                default: { f2 = 0.00002f; break; }
            }
            toolDestroySpeed *= f2;
        }

        // TODO
//        if (entity.isInsideOfMaterial(Material.WATER) && !EnchantmentHelper.getAquaAffinityModifier(entity)) {
        if (false) {
            toolDestroySpeed /= 5.0f;
        }
        // TODO
//        if (!entity.onGround) {
        if (false) {
            toolDestroySpeed /= 5.0f;
        }
//        if (debug) { System.out.println("The digging speed is: " + toolDestroySpeed); }
        return Math.max(toolDestroySpeed, 0.0F);
    }

    public static float getDiggingSpeed(final EntityLivingBaseDataProvider entity, final IBlockState blockState) {
        final ItemStack itemStack = (entity.getMainHandStack() == null || entity.getMainHandStack().isEmpty())
                ? entity.getOffHandStack()
                : entity.getMainHandStack();

        float toolDestroySpeed = (itemStack == null || itemStack.isEmpty())
                ? 1.0f
                : itemStack.getDestroySpeed(blockState);

        if (toolDestroySpeed > 1.0f) {
//            final short i = (short) EnchantmentHelper.getEfficiencyModifier(entity);
//            final short i = (short) 0;
            final short i = (short) entity.getEfficiencyModifier();
            if (i > 0 && !itemStack.isEmpty()) {
                toolDestroySpeed += i * i + 1;
            }
        }

        // TODO
//        if (entity.isPotionActive(MobEffects.HASTE)) {
        if (false) {
//            toolDestroySpeed *= 1.0f + (entity.getActivePotionEffect(MobEffects.HASTE).getAmplifier() + 1) * 0.2f;
            toolDestroySpeed *= 1.0f + (0 + 1) * 0.2f;
        }

        // TODO
//        if (entity.isPotionActive(MobEffects.MINING_FATIGUE)) {
        if (false) {
            float f2;
//            switch (entity.getActivePotionEffect(MobEffects.MINING_FATIGUE).getAmplifier()) {
            switch (0) {
                case 0: { f2 = 0.3f; break; }
                case 1: { f2 = 0.09f; break; }
                case 2: { f2 = 0.0027f; break; }
                default: { f2 = 0.00002f; break; }
            }
            toolDestroySpeed *= f2;
        }

        // TODO
//        if (entity.isInsideOfMaterial(Material.WATER) && !EnchantmentHelper.getAquaAffinityModifier(entity)) {
        if (false) {
            toolDestroySpeed /= 5.0f;
        }
        // TODO
//        if (!entity.onGround) {
        if (false) {
            toolDestroySpeed /= 5.0f;
        }
//        if (debug) { System.out.println("The digging speed is: " + toolDestroySpeed); }
        return Math.max(toolDestroySpeed, 0.0F);
    }
}
