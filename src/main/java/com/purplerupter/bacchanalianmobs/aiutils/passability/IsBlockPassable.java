//package com.purplerupter.bacchanalianmobs.aiutils.passability;
//
//import net.minecraft.block.Block;
//import net.minecraft.block.material.Material;
//import net.minecraft.block.state.IBlockState;
//import net.minecraft.util.EnumFacing;
//
//public class IsBlockPassable {
//    public static boolean isBlockPassable(IBlockState blockState, final EnumFacing walkFacing) {
//        final Material material = blockState.getMaterial();
//        final Block block = blockState.getBlock();
//
//        if (material.isReplaceable()) {
//            if (material == Material.SNOW) {
//                // TODO сделать проверку хитбокса
//                return false;
//            }
//
//            return true;
//        }
//    }
//}