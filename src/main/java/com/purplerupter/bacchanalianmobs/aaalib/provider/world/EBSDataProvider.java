package com.purplerupter.bacchanalianmobs.aaalib.provider.world;

import net.minecraft.block.state.IBlockState;
import net.minecraft.world.chunk.BlockStateContainer;

public interface EBSDataProvider {
    BlockStateContainer getData_Actual();

    IBlockState get_Actual(int x, int y, int z);
}