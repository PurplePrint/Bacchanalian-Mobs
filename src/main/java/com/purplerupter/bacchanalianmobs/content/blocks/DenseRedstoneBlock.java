package com.purplerupter.bacchanalianmobs.content.blocks;

import com.purplerupter.bacchanalianmobs.content.blocks.constructor.BacchanalianBlock;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;

public class DenseRedstoneBlock extends BacchanalianBlock {
    public DenseRedstoneBlock() {
        super("dense_redstone_block", Material.ROCK, 3.0F, 20.0F);
    }
}
