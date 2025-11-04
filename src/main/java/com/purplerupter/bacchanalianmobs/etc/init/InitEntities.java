package com.purplerupter.bacchanalianmobs.etc.init;

import com.purplerupter.bacchanalianmobs.BacchanalianMobs;
import com.purplerupter.bacchanalianmobs.Tags;
import com.purplerupter.bacchanalianmobs.etc.CommonConfig;
import com.purplerupter.bacchanalianmobs.lords.ability.utils.sapper.EntityTNTNonDestructive;
import com.purplerupter.bacchanalianmobs.lords.ability.utils.shoot.EntityBlazeSpark;
import com.purplerupter.bacchanalianmobs.lords.ability.utils.shoot.EntityFrozenSpark;
import com.purplerupter.bacchanalianmobs.reaching.entity.EntityControlledFalling;
import com.purplerupter.bacchanalianmobs.transport.guardian.EntityGuardianBoat;
import com.purplerupter.bacchanalianmobs.transport.parrot.EntityTransportParrot;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.EntityRegistry;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;

public class InitEntities {

    public static int DEFAULT_TRACKING_RANGE = 64;
    public static int DEFAULT_UPDATE_FREQUENCY = 3;

    public static void initDefaultEntitySettings(final int newTrackingRange, final int newUpdateFrequency) {
        DEFAULT_TRACKING_RANGE = newTrackingRange;
        DEFAULT_UPDATE_FREQUENCY = newUpdateFrequency;
    }

    public static void initEntities() {
        int entityID = 0;

        if (CommonConfig.enableTransportModule) {
            if (debug) { System.out.println("Init entities for the 'Transport' module"); }
            EntityRegistry.registerModEntity(new ResourceLocation(Tags.MOD_ID, "guardianBoat"), EntityGuardianBoat.class, "mobBoat",
                    ++entityID, BacchanalianMobs.instance, DEFAULT_TRACKING_RANGE, DEFAULT_UPDATE_FREQUENCY, true);
            EntityRegistry.registerModEntity(new ResourceLocation(Tags.MOD_ID, "transportParrot"), EntityTransportParrot.class, "transportParrot",
                    ++entityID, BacchanalianMobs.instance, DEFAULT_TRACKING_RANGE, DEFAULT_UPDATE_FREQUENCY, true);
        }

        if (CommonConfig.enableLordsModule) {
            if (debug) { System.out.println("Init entities for the 'Lords' module"); }
            EntityRegistry.registerModEntity(new ResourceLocation(Tags.MOD_ID, "non_destructive_tnt"), EntityTNTNonDestructive.class, "non_destructive_tnt",
//                ++entityID, BacchanalianMobs.instance, DEFAULT_TRACKING_RANGE, 3, true); // TODO updateFrequency!
                    ++entityID, BacchanalianMobs.instance, DEFAULT_TRACKING_RANGE, 9, true); // TODO updateFrequency!

            EntityRegistry.registerModEntity(new ResourceLocation(Tags.MOD_ID, "blaze_spark"), EntityBlazeSpark.class, "blaze_spark",
                    ++entityID, BacchanalianMobs.instance, DEFAULT_TRACKING_RANGE, DEFAULT_UPDATE_FREQUENCY, true);
            EntityRegistry.registerModEntity(new ResourceLocation(Tags.MOD_ID, "frozen_spark"), EntityFrozenSpark.class, "frozen_spark",
                    ++entityID, BacchanalianMobs.instance, DEFAULT_TRACKING_RANGE, DEFAULT_UPDATE_FREQUENCY, true);
        }

        if (CommonConfig.enablePillarBreakingModule) {
            if (debug) { System.out.println("Init entities for the 'Pillar Breaking' module"); }
            EntityRegistry.registerModEntity(new ResourceLocation(Tags.MOD_ID, EntityControlledFalling.name),
                    EntityControlledFalling.class, EntityControlledFalling.name,
                    ++entityID, BacchanalianMobs.instance, DEFAULT_TRACKING_RANGE, DEFAULT_UPDATE_FREQUENCY, true
            );
        }
    }

}