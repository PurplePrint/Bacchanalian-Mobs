package com.purplerupter.bacchanalianmobs.lords.ability.utils.overheat;

import com.purplerupter.bacchanalianmobs.Tags;
import net.minecraft.block.BlockLiquid;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.Random;

public class BlockTimedLava extends BlockLiquid {

    public static final String registryName = "timed_lava";

    public static final int LAVA_LIFE_TIME = 400;

    public BlockTimedLava() {
        super(Material.LAVA);
        setRegistryName(new ResourceLocation(Tags.MOD_ID, registryName));
        setTranslationKey(Tags.MOD_ID + ":" + registryName);

//        setTickRandomly(true);
        setLightLevel(1.0F);
    }

    @Override
    public boolean hasTileEntity(IBlockState state) {
        return true;
    }

    @Override
    public TileEntity createTileEntity(World world, IBlockState state) {
//        return new TileEntityTimedLava(LAVA_LIFE_TIME);
        return new TileEntityTimedLava();
    }

//    @Override
//    public void updateTick(World world, BlockPos pos, IBlockState state, Random rand) {
//        if (world.getTotalWorldTime() % 20 == 0) {
//
//            TileEntity tileEntity = world.getTileEntity(pos);
//            if (tileEntity instanceof TileEntityTimedLava) {
//                TileEntityTimedLava lavaTile = (TileEntityTimedLava) tileEntity;
//                if (lavaTile.tickAndCheckExpire(20)) {
//                    world.setBlockToAir(pos);
//                }
//            }
//
//        }
//    }
}
