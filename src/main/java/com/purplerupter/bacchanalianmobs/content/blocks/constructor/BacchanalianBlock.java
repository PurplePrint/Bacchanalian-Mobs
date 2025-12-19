package com.purplerupter.bacchanalianmobs.content.blocks.constructor;

import com.purplerupter.bacchanalianmobs.BacchanalianMobs;
import com.purplerupter.bacchanalianmobs.Tags;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.util.ResourceLocation;

public class BacchanalianBlock extends Block {
    public BacchanalianBlock(String registryName, Material material, float hardness, float resistance) {
        super(material);
        setCreativeTab(BacchanalianMobs.CREATIVE_TAB);
        setRegistryName(new ResourceLocation(Tags.MOD_ID, registryName));
        setTranslationKey(registryName);
        setHardness(hardness);
        setResistance(resistance);
    }
}
