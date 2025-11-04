package com.purplerupter.bacchanalianmobs.content;

import com.purplerupter.bacchanalianmobs.content.blocks.DenseRedstoneBlock;
import com.purplerupter.bacchanalianmobs.etc.CommonConfig;
import com.purplerupter.bacchanalianmobs.features.spider.web.etc.content.BlockTimedWeb;
import com.purplerupter.bacchanalianmobs.lords.ability.utils.overheat.BlockTimedLava;
import net.minecraft.block.Block;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class BlocksAll {
    public static final DenseRedstoneBlock DENSE_REDSTONE_BLOCK = new DenseRedstoneBlock();
//    public static final BlockHeatSource HEAT_SOURCE = new BlockHeatSource();
    public static final BlockTimedLava TIMED_LAVA = new BlockTimedLava();

    public static final BlockTimedWeb TIMED_WEB = new BlockTimedWeb();

    public static final List<Block> ALL_BLOCKS = new ArrayList<>(Arrays.asList(
            DENSE_REDSTONE_BLOCK
    ));

    // TODO modules system
    public static void addBlocksToList() {
        if (CommonConfig.enableLordsModule) {
//            ALL_BLOCKS.add(HEAT_SOURCE);
            ALL_BLOCKS.add(TIMED_LAVA);
        }

        if (CommonConfig.enableFeaturesModule) {
            ALL_BLOCKS.add(TIMED_WEB);
        }
    }
}
