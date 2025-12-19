package com.purplerupter.bacchanalianmobs.content;

import com.purplerupter.bacchanalianmobs.content.items.*;
import com.purplerupter.bacchanalianmobs.content.items.hp.LivingHeart;
import com.purplerupter.bacchanalianmobs.content.items.hp.RoughLivingHeart;
import com.purplerupter.bacchanalianmobs.etc.CommonConfig;
import com.purplerupter.bacchanalianmobs.innovationai.pathfinding.navdata.debug.ItemDebugFeather;
import com.purplerupter.bacchanalianmobs.lords.debug.DebugItemLord;
import net.minecraft.item.Item;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ItemsAll {
    public static final LivingShard LIVING_SHARD = new LivingShard();
    public static final LivingHeart LIVING_HEART = new LivingHeart();
    public static final RoughLivingHeart ROUGH_LIVING_HEART = new RoughLivingHeart();
    public static final CrystalTemplateRaw CRYSTAL_TEMPLATE_RAW = new CrystalTemplateRaw();
    public static final CrystalTemplateCharged CRYSTAL_TEMPLATE_CHARGED = new CrystalTemplateCharged();
    public static final DenseRedstonePlate DENSE_REDSTONE_PLATE = new DenseRedstonePlate();
    public static final ActiveIngot ACTIVE_INGOT = new ActiveIngot();

    public static final DebugItemLord DEBUG_ITEM_LORD = new DebugItemLord();

    public static final ItemDebugFeather DEBUG_FEATHER = new ItemDebugFeather();

    public static final List<Item> ALL_ITEMS = new ArrayList<>(Arrays.asList(
            CRYSTAL_TEMPLATE_RAW,
            CRYSTAL_TEMPLATE_CHARGED,
            DENSE_REDSTONE_PLATE,
            ACTIVE_INGOT
    ));

    public static void addItemsToList() {
        if (CommonConfig.enableHealthBoostModule) {
            System.out.println("Health Boost module is enabled. New items will be registered.");
            ALL_ITEMS.addAll(HEALTH_BOOST_ITEMS);
        }

        if (CommonConfig.ingameDebug && CommonConfig.enableLordsModule) {
//            ALL_ITEMS.add(new DebugItemLord());
            ALL_ITEMS.add(DEBUG_ITEM_LORD);
        }

        if (CommonConfig.ingameDebug) {
            ALL_ITEMS.add(DEBUG_FEATHER);
        }
    }

    private static final List<Item> HEALTH_BOOST_ITEMS = new ArrayList<>(Arrays.asList(
            LIVING_SHARD,
            LIVING_HEART,
            ROUGH_LIVING_HEART
    ));
}
