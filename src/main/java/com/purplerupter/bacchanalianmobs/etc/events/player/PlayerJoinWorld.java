package com.purplerupter.bacchanalianmobs.etc.events.player;

import com.purplerupter.bacchanalianmobs.content.effects.EffectBeacon;
import com.purplerupter.bacchanalianmobs.etc.CommonConfig;
import com.purplerupter.bacchanalianmobs.aaalib.cache.data.entity.CachedPlayerData;
import com.purplerupter.bacchanalianmobs.aaalib.util.nbt.PlayerTag;
import com.purplerupter.bacchanalianmobs.raid.scheduler.utils.RaidPlayerList;
import com.purplerupter.bacchanalianmobs.sight.XRayFromPlayer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;

import java.util.Set;

import static com.purplerupter.bacchanalianmobs.aaalib.util.nbt.PlayerTag.getPersistent;
import static com.purplerupter.bacchanalianmobs.raid.config.RaidConfig.getRaidProfileFromConfig;
import static com.purplerupter.bacchanalianmobs.raid.config.RaidConfig.raidConfigHandler;
import static com.purplerupter.bacchanalianmobs.raid.scheduler.RaidScheduler.*;
import static com.purplerupter.bacchanalianmobs.raid.scheduler.tick.RaidSchedulerTick.*;

public class PlayerJoinWorld {
    @SubscribeEvent
    public void playerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        handlePlayerEvent(event);
    }

    @SubscribeEvent
    public void playerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        handlePlayerEvent(event);
    }

    @SubscribeEvent
    public void playerLeaveEvent(PlayerEvent.PlayerLoggedOutEvent event) {
        handlePlayerEvent(event);
    }

    @SubscribeEvent
    public void playerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        handlePlayerEvent(event);
    }

//    @SubscribeEvent
//    public void playerDeathEvent(LivingDeathEvent event) {
//        if (event.getEntity().world.isRemote) return;
//
//        if (event.getEntity() instanceof EntityPlayer) {
////            updatePlayerRelatedData((EntityPlayer) event.getEntity()); // TODO под вопросом
//            updatePlayersList(
//                    (EntityPlayer) event.getEntity(),
//                    (short) event.getEntity().world.provider.getDimension()
//            );
//        }
//    }

    private static void handlePlayerEvent(PlayerEvent event) {
        if (event.player.world.isRemote) return;

//        short dimensionId = Short.MIN_VALUE;
//        try {
//            dimensionId = (short) event.player.world.provider.getDimension();
//        } catch (Exception e) {}

        updatePlayerRelatedData(event.player);
//        if (dimensionId != Short.MIN_VALUE) {
////            updatePlayersList(event.player, dimensionId);
//        }

        processWaitingEntities(event.player);

        syncNBTWithCache(event.player);
    }

    private static void updatePlayerRelatedData(EntityPlayer player) {
//        // TODO remove
//        player.sendMessage(new TextComponentString("Your persistent NBT: " + getPersistent(player)));

        // (восстановление данных с диска в память)
        NBTTagCompound persistentTag = getPersistent(player);

        // Добавить игрока в список игроков с активным рейдом
//        if (getPersistent(player).getInteger(RAID_TIME_PASSED_FOR_PLAYER_NBT_TAG) > 0) {
        if (persistentTag.hasKey(ACTIVE_RAID_TAG)) {
            if (persistentTag.getBoolean(ACTIVE_RAID_TAG)) {
                playersWithRaid.add(new RaidPlayerList(player.getName(), (short) player.dimension));
                if (!anyActiveRaid)
                    anyActiveRaid = true;
            }
        }

        if (persistentTag.hasKey(RAID_NEXT_NIGHT)) {
            if (persistentTag.getBoolean(RAID_NEXT_NIGHT)) {
                playersWithRaidNextNight.add(player.getName());
            }
        }

        if (persistentTag.hasKey(RAID_IS_FINISHED)) {
            if (persistentTag.getBoolean(RAID_IS_FINISHED)) {
                playersWithFinishedRaid.add(player.getName());
            }
        }

        if (persistentTag.hasKey(SELECTED_PROFILE)) {
            raidProfileForPlayer.put(player.getName(), getRaidProfileFromConfig(
                    raidConfigHandler.getProfileConfigByName(persistentTag.getString(SELECTED_PROFILE)),
                    persistentTag.getString(SELECTED_PROFILE),
                    player,
                    player.world
            ));
        }

        if (CommonConfig.enableSightModule) {
            for (PotionEffect effect : player.getActivePotionEffects()) {
                if (effect.getPotion() instanceof EffectBeacon) {
//                    player.sendMessage(new TextComponentString("Yes"));
                    XRayFromPlayer.addPlayerToBeacons(player, (short) ((effect.getAmplifier() + 1) * 2));
                }
            }
        }
    }

//    private static void updatePlayersList(EntityPlayer player, short dimensionId) {
//        List<EntityPlayer> previousList = playersInAllWorlds.get(dimensionId);
//        List<EntityPlayer> currentList = player.world.playerEntities;
//        playersInAllWorlds.put(dimensionId, currentList);
//
//        if ( (previousList == null || previousList.isEmpty()) && (!currentList.isEmpty()) ) {
//            playersRosterHasChanged.put(dimensionId, true);
//            return;
//        }
//
//        if (previousList.size() < currentList.size()) {
//            playersRosterHasChanged.put(dimensionId, true);
//            return;
//        }
//
//        if (!new HashSet<>(previousList).containsAll(currentList)) {
//            playersRosterHasChanged.put(dimensionId, true);
//        }
//    }

    private static void processWaitingEntities(final EntityPlayer player) {
        // TODO ??? Что это? Нужно ли?
    }

    public static void syncNBTWithCache(final EntityPlayer player) {
        if (player == null) {
            return;
        }

        final Set<String> tagsToSync = CachedPlayerData.getWaitingTags(player.getUniqueID());
        if (tagsToSync == null || tagsToSync.isEmpty()) {
            return;
        }

        final NBTTagCompound actualPersistentTag = PlayerTag.getPersistent(player);
        final NBTTagCompound cachedPersistentTag = CachedPlayerData.getCachedPersistentTag(player.getUniqueID());

        for (final String tagName : tagsToSync) {
            actualPersistentTag.setTag(
                    tagName,
                    cachedPersistentTag.getTag(tagName).copy() // ВАЖНО: copy() — чтобы не было общих ссылок
            );
        }
    }
}