package com.purplerupter.bacchanalianmobs.lords.debug;

import com.purplerupter.bacchanalianmobs.BacchanalianMobs;
import net.minecraft.item.ItemBook;

public class DebugItemLord extends ItemBook {
    public DebugItemLord() {
        this.setRegistryName("debug_item_lord");
        this.setTranslationKey(this.getRegistryName().toString());
        this.setMaxStackSize(1);
        this.setCreativeTab(BacchanalianMobs.CREATIVE_TAB);
    }
}
