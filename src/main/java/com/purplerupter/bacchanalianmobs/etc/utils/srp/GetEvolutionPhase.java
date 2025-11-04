package com.purplerupter.bacchanalianmobs.etc.utils.srp;

import com.dhanantry.scapeandrunparasites.world.SRPSaveData;
import com.purplerupter.bacchanalianmobs.BacchanalianMobs;
import com.purplerupter.bacchanalianmobs.Compat;
import com.purplerupter.bacchanalianmobs.BMobsConstants;
import com.purplerupter.bacchanalianmobs.aaalib.cache.data.entity.CachedEntityData;
import com.purplerupter.bacchanalianmobs.aaalib.provider.entity.EntityDataProvider;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.DimensionManager;
import net.minecraftforge.fml.common.FMLCommonHandler;

public class GetEvolutionPhase {

//    private static int HUY = 0; // TODO remove debug

    public static final byte INVALID_PHASE = Byte.MIN_VALUE;

    public static byte getCurrentPhase(final int dimensionId) {
        World world = FMLCommonHandler.instance().getMinecraftServerInstance().getServer().getWorld(dimensionId);
        return getCurrentPhase(world);
    }

    public static byte getCurrentPhase(final EntityDataProvider entity) {
        return getCurrentPhase(entity.getWorld_Actual());
    }

//    public static byte getCurrentPhase(final Entity entity) {
//        if (BacchanalianMobs.srParasitesIntegration) {
//            return getCurrentPhase(entity, true);
//
//        } else {
//            if (debug) { System.err.println("Unable to get current phase: SRParasites integration disabled!"); }
////            Crash.crashGameIfAllowed();
////            return 0;
//            return INVALID_PHASE;
//        }
//    }

    public static byte getCurrentPhase(EntityLiving entity) {
        return getCurrentPhase((Entity) entity);
    }

    public static byte getCurrentPhase(final CachedEntityData entity) {
        return getCurrentPhase(
                DimensionManager.getWorld(entity.dimensionID)
        );
    }

    public static byte getCurrentPhase(Entity entity) {
        final World world = entity.getEntityWorld();
//        MinecraftServer server = entity.getEntityWorld().getMinecraftServer();
        return getCurrentPhase(world);
    }

//    public static byte getCurrentPhase(final World world) {
////        if (server != null && !world.isRemote) {
//        if ((world instanceof WorldServer) && !world.isRemote) {
//            byte phase = (SRPSaveData.get(world).getEvolutionPhase(world.provider.getDimension()));
////            if (debug) { System.out.println("Current SRP phase in the " + world + " world is: " + phase); }
//            if (debug) { System.out.println("SRP evolution phase is: " + phase); }
//            return (phase); // the minimum phase is -2
//        } else {
////            if (debug) { System.out.println("Error! The entity world is client! Can't get SRP phase for this entity!"); }
//            return 0;
//        }
//    }

    // TODO проверить совместимость с фичей из мода SRPMixins,
    //  которая делает отдельные фазы эволюции для каждого игрока, без привязки к миру!!!
    public static byte getCurrentPhase(final World world) {
        if (!BacchanalianMobs.srParasitesIntegration) {
            return Compat.fallbackSrpEvoPhase();
        }

        if ((world instanceof WorldServer) && !world.isRemote) {
//            if (debug) { System.out.println("SRP evolution phase is: " + phase); } // TODO debug spam
            return (getCurrentPhase_Actual(world));
            
        } else {
            return BMobsConstants.SRP_DEFAULT_EVOLUTION_PHASE;
        }
    }

    private static byte getCurrentPhase_Actual(final World world) {
        return SRPSaveData.get(world).getEvolutionPhase(world.provider.getDimension());
    }
}