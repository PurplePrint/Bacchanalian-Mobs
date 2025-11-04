package com.purplerupter.bacchanalianmobs.content.tab;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

public class BacchanalianTab extends CreativeTabs {

    public static final String BACCHANALIAN_TAB_NAME = "bacchanaliantab";
    public static final ItemStack ICON_ITEM = new ItemStack(Items.SKULL, 1, 2);

    public BacchanalianTab() {
        super(BACCHANALIAN_TAB_NAME);
    }

    @Override
    public ItemStack createIcon() {
        return ICON_ITEM;
    }

    public ItemStack getTabIconItem() {
        return ICON_ITEM;
    }
}
