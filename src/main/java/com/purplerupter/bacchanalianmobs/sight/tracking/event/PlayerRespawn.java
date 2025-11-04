package com.purplerupter.bacchanalianmobs.sight.tracking.event;

import com.purplerupter.bacchanalianmobs.sight.tracking.EnumXRayTracking;
import com.purplerupter.bacchanalianmobs.sight.tracking.SightMessageSender;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;

public class PlayerRespawn {
    @SubscribeEvent
    public void handlePlayerRespawn(final PlayerEvent.PlayerRespawnEvent event) {
        if (event.player == null) return;
        if (event.player.world.isRemote) return;

        /*
        После возрождения, у игрока должны быть скрыты значки, потому что за ним никто не следит.
        Если за игроком следят, то соответствующие значки появятся позже, когда ИИ задачи монстра перенастроятся на новую Entity цели.
         */
        SightMessageSender.sendXRayNotificationMessage(event.player, EnumXRayTracking.HIDE, EnumXRayTracking.HIDE);
    }
}