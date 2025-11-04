package com.purplerupter.bacchanalianmobs.etc.utils.server;

import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;

import java.util.HashMap;
import java.util.Map;

import static com.purplerupter.bacchanalianmobs.aaalib.systems.conditions.utils.GetRenderDistance.getRenderDistance;

public class RenderDistanceManager {
    private static final Map<Short, Short> dimensionalRenderDistance = new HashMap<>(); // В чанках

    public static void setRenderDistance(short dimension, short distance) {
        dimensionalRenderDistance.put(dimension, distance);
    }

    // TODO short to int
    public static short getRenderDistanceDimension(int dimension) {
        return dimensionalRenderDistance.get((short) dimension);
    }

    /**
     * Моб может присоединиться к миру раньше первого игрока.
     */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onEntityJoin(EntityJoinWorldEvent event) {
        if (event.getWorld().isRemote) {
            return;
        }
        if (event.getWorld().getMinecraftServer() == null) {
            return;
        }

        final short dimension = (short) event.getEntity().dimension;
        if (!dimensionalRenderDistance.containsKey(dimension)) {

            setRenderDistance(
                    dimension,
                    (short) getRenderDistance(event.getWorld().getMinecraftServer(), dimension)
            );
        }
    }

    @SubscribeEvent
    public void onPlayerJoinWorld(PlayerEvent.PlayerLoggedInEvent event) {
        setRenderDistance((short) event.player.dimension,
                (short) getRenderDistance(event.player.world.getMinecraftServer(), event.player.dimension)
        );
    }

    @SubscribeEvent
    public void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        setRenderDistance((short) event.player.dimension,
                (short) getRenderDistance(event.player.world.getMinecraftServer(), event.player.dimension)
        );
    }

    @SubscribeEvent
    public void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        setRenderDistance((short) event.player.dimension,
                (short) getRenderDistance(event.player.world.getMinecraftServer(), event.player.dimension)
        );
    }
}