package com.purplerupter.bacchanalianmobs.content.items.constructor;

import com.purplerupter.bacchanalianmobs.BacchanalianMobs;
import net.minecraft.item.Item;

public class BacchanalianItemTemplate extends Item {
    public BacchanalianItemTemplate(String registryName) {
        this.setRegistryName(registryName);
//        this.setTranslationKey(this.getRegistryName().toString());
        this.setTranslationKey(registryName);
        this.setCreativeTab(BacchanalianMobs.CREATIVE_TAB);
    }
}
