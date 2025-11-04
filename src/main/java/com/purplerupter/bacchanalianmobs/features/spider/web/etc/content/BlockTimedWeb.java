package com.purplerupter.bacchanalianmobs.features.spider.web.etc.content;

import com.purplerupter.bacchanalianmobs.BacchanalianMobs;
import com.purplerupter.bacchanalianmobs.Tags;
import com.purplerupter.bacchanalianmobs.content.tab.BacchanalianTab;
import net.minecraft.block.BlockWeb;
import net.minecraft.block.state.IBlockState;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

public class BlockTimedWeb extends BlockWeb {

    public static final String registryName = "timed_web";

    public static final int DEFAULT_LIFE_TIME = 400;

    public int lifeTime;

    public BlockTimedWeb() {
        super();
        setRegistryName(new ResourceLocation(Tags.MOD_ID, registryName));
        setTranslationKey(Tags.MOD_ID + ":" + registryName);
        setCreativeTab(BacchanalianMobs.TAB);

        this.lifeTime = DEFAULT_LIFE_TIME;
    }

    @Override
    public boolean hasTileEntity(IBlockState state) {
        return true;
    }

    @Override
    public TileEntity createTileEntity(World world, IBlockState state) {
        return new TileEntityTimedWeb();
    }

}
