package com.purplerupter.bacchanalianmobs.content;

import com.purplerupter.bacchanalianmobs.content.effects.EffectApogee;
import com.purplerupter.bacchanalianmobs.content.effects.EffectBeacon;
import com.purplerupter.bacchanalianmobs.content.effects.EffectSacrifice;
import com.purplerupter.bacchanalianmobs.etc.CommonConfig;
import net.minecraft.potion.Potion;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class EffectsAll {
    public static Potion effectBeacon = null;
    public static Potion effectSacrifice = null;

    public static Potion effectApogee = null;

    public static final List<Potion> ALL_POTIONS = new ArrayList<>(Arrays.asList(

    ));

    public static void addPotionsToList() {
        if (CommonConfig.enableDifficultyModule) {
            System.out.println("Dynamic Difficulty module is enabled. New potions will be registered.");

//            effectApogee = new EffectApogee().setRegistryName(name);
            effectApogee = new EffectApogee();
//            effectApogee.setPotionName("potion." + effectApogee.getRegistryName());
            ALL_POTIONS.add(effectApogee);
        }

        if (CommonConfig.enableSightModule) {
            System.out.println("Sight module is enabled. New potions will be registered.");

            effectBeacon = new EffectBeacon();
            ALL_POTIONS.add(effectBeacon);
            effectSacrifice = new EffectSacrifice();
            ALL_POTIONS.add(effectSacrifice);
        }
    }

//    private static final List<Potion> SIGHT_MODULE_POTIONS = new ArrayList<>(Arrays.asList(
//            effectBeacon
//    ));
}
