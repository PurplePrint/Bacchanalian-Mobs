package com.purplerupter.bacchanalianmobs.transport;

import com.purplerupter.bacchanalianmobs.targetselection.ITargetAndReaching;
import com.purplerupter.bacchanalianmobs.transport.config.TransportConfig;
import com.purplerupter.bacchanalianmobs.transport.guardian.EntityAIRideBoat;
import com.purplerupter.bacchanalianmobs.transport.parrot.EntityAIRideParrot;
import net.minecraft.entity.EntityLiving;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;
import static com.purplerupter.bacchanalianmobs.transport.config.TransportConfigHandler.getTransportConfig;

public class TransportSpawnHandler {
    public static void processTransport(EntityLiving livingEntity, String entityID) {
        TransportConfig transportConfig = getTransportConfig(livingEntity, entityID);
        if (transportConfig.allowFlight) {
            if (debug) { System.out.println("Add ParrotRidingTrigger AI to the entity"); }
//                        livingEntity.tasks.addTask(1, new ParrotRidingTrigger(livingEntity, transportConfig.forceToFlight));
            livingEntity.tasks.addTask(1, new EntityAIRideParrot(livingEntity, transportConfig.forceToFlight, transportConfig.flightSpeed)); // TODO priority
//            livingEntity.tasks.addTask(5, new EntityAIRideParrot(livingEntity, transportConfig.forceToFlight, transportConfig.flightSpeed));
        }
        if (transportConfig.allowBoat) {
            if (debug) { System.out.println("Add EntityAIRideBoat AI to the entity"); }
            livingEntity.tasks.addTask(1, new EntityAIRideBoat(livingEntity, transportConfig.boatSpeed)); // TODO priority
//            livingEntity.tasks.addTask(5, new EntityAIRideBoat(livingEntity, transportConfig.boatSpeed));
        }
    }

    public static void processTransport(EntityLiving mob, TransportConfig config) {
        if (config.allowFlight) {
//            mob.tasks.addTask(1, new EntityAIRideParrot( // TODO priority
//                    mob, config.forceToFlight, config.flightSpeed
//            ));
            final EntityAIRideParrot aiRideParrot = new EntityAIRideParrot( // TODO priority
                    mob, config.forceToFlight, config.flightSpeed
            );
            mob.tasks.addTask(1, aiRideParrot);
            ((ITargetAndReaching) mob).linkReachingMethodToLauncher(aiRideParrot);
        }

        if (config.allowBoat) {
            mob.tasks.addTask(1, new EntityAIRideBoat( // TODO priority
                    mob, config.boatSpeed
            ));
        }
    }
}
