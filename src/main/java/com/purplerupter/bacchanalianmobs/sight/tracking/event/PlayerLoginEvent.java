package com.purplerupter.bacchanalianmobs.sight.tracking.event;

import com.purplerupter.bacchanalianmobs.sight.main.SightTags;
import com.purplerupter.bacchanalianmobs.sight.tracking.EnumXRayTracking;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.WorldServer;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;

import static com.purplerupter.bacchanalianmobs.aaalib.util.nbt.PlayerTag.getPersistent;
import static com.purplerupter.bacchanalianmobs.sight.tracking.SightMessageSender.sendXRayNotificationMessage;

public class PlayerLoginEvent {
    // TODO перенести все подписки на это событие в один класс
    @SubscribeEvent(priority = EventPriority.LOW) // TODO priority?
    public void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.player == null) return;
        if (!(event.player instanceof EntityPlayerMP)) return;
        if (event.player.world.isRemote) return;

        handleEvent(event.player);
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public void onWorldLoad(WorldEvent.Load event) {
        if (event.getWorld().isRemote) return; // Проверяем, что это не клиентский мир
        if (!(event.getWorld() instanceof WorldServer)) return;

        for (EntityPlayer player : event.getWorld().playerEntities) {
            handleEvent(player);
        }
    }

    private static void handleEvent(EntityPlayer player) {
        NBTTagCompound persistentData = getPersistent(player);
        if (persistentData == null) return;

//        boolean showCached = getHUDVisibilityState(persistentData, EnumXRayMode.CACHED);
//        boolean showExact = getHUDVisibilityState(persistentData, EnumXRayMode.EXACT);
        boolean showCached = !persistentData.getCompoundTag(SightTags.X_RAY_MODE_CACHED_ATTACKERS_LIST_TAG).getKeySet().isEmpty();
        boolean showExact = !persistentData.getCompoundTag(SightTags.X_RAY_MODE_EXACT_ATTACKERS_LIST_TAG).getKeySet().isEmpty();

        sendXRayNotificationMessage(
                player,
                EnumXRayTracking.getFromBoolean(showCached),
                EnumXRayTracking.getFromBoolean(showExact)
        );

        persistentData.removeTag(SightTags.X_RAY_MODE_CACHED_ATTACKERS_LIST_TAG);
        persistentData.removeTag(SightTags.X_RAY_MODE_EXACT_ATTACKERS_LIST_TAG);
    }
}
