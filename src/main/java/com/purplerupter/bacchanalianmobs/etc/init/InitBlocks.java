package com.purplerupter.bacchanalianmobs.etc.init;

import com.purplerupter.bacchanalianmobs.features.spider.web.etc.content.BlockTimedWeb;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static com.purplerupter.bacchanalianmobs.content.BlocksAll.ALL_BLOCKS;

public class InitBlocks {
    @SubscribeEvent
    public void registerBlocks(RegistryEvent.Register<Block> event) {
//        BlocksAll.addBlocksToList();

        for (Block block : ALL_BLOCKS) {
            event.getRegistry().register(block);
        }
    }

    @SubscribeEvent
    public void registerItemBlocks(RegistryEvent.Register<Item> event) {
        for (Block block : ALL_BLOCKS) {

            if (isBlackListedForBlockItem(block)) {
                continue;
            }

            ItemBlock itemBlock = new ItemBlock(block);
            itemBlock.setRegistryName(block.getRegistryName());
            event.getRegistry().register(itemBlock);
        }
    }

    private static boolean isBlackListedForBlockItem(Block block) {
        return (block instanceof BlockTimedWeb);
    }
}
