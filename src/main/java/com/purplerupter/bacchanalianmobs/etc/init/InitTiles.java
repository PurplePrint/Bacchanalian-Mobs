package com.purplerupter.bacchanalianmobs.etc.init;

import com.purplerupter.bacchanalianmobs.Tags;
import com.purplerupter.bacchanalianmobs.etc.CommonConfig;
import com.purplerupter.bacchanalianmobs.features.spider.web.etc.content.TileEntityTimedWeb;
import com.purplerupter.bacchanalianmobs.lords.ability.utils.overheat.TileEntityTimedLava;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.GameRegistry;

public class InitTiles {
    public static void initTileEntities() {
        if (CommonConfig.enableLordsModule) {
            GameRegistry.registerTileEntity(
                    TileEntityTimedLava.class,
                    new ResourceLocation(Tags.MOD_ID, TileEntityTimedLava.registryName)
            );
        }

        if (CommonConfig.enableFeaturesModule) {
            GameRegistry.registerTileEntity(
                    TileEntityTimedWeb.class,
                    new ResourceLocation(Tags.MOD_ID, TileEntityTimedWeb.registryName)
            );
        }
    }
}
