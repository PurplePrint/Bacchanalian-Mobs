package com.purplerupter.bacchanalianmobs.etc.events.player;

import com.purplerupter.bacchanalianmobs.content.items.constructor.HealthItem;
import com.purplerupter.bacchanalianmobs.etc.CommonConfig;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;
import static com.purplerupter.bacchanalianmobs.content.items.utils.HealthBoostUtils.onDeathHealthLostMessage;
import static com.purplerupter.bacchanalianmobs.raid.scheduler.RaidScheduler.isDelayedRaidForPlayer;
import static com.purplerupter.bacchanalianmobs.raid.scheduler.RaidScheduler.startRaidNextNight;
import static com.purplerupter.bacchanalianmobs.raid.scheduler.utils.IsPlayerWithinSpawnArea.isPlayerWithinSpawnArea;

public class HandlePlayerRespawn {
    @SubscribeEvent(priority = EventPriority.LOW)
    public void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (!event.isEndConquered() && !event.player.world.isRemote) {

            if (CommonConfig.enableRaidsModule) {
                if (event.player instanceof EntityPlayerMP) {

                    if (isDelayedRaidForPlayer(event.player)) {
                        if (isPlayerWithinSpawnArea(event.player)) { // Несмотря на то, что использование returnMode=true будет логичным, это не даст результата: при респавне точка респавна это самый центр области
                            trigger((EntityPlayerMP) event.player);
                        }
                    }

                }
            }

            if (CommonConfig.enableHealthBoostModule) {
                if (event.player instanceof EntityPlayerMP) {

                    // Отнять у игрока те ХП от бафов, которые он должен потерять за одну смерть
                    if (event.player.getEntityData().hasKey(HealthItem.TAG_DEATH_TEMP_HP_BOOSTS)) {

                        short count = event.player.getEntityData().getShort(HealthItem.TAG_DEATH_TEMP_HP_BOOSTS);
                        if (count > 0) {
                            event.player.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(
                                    event.player.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).getBaseValue() - HealthItem.HP_BOOST
                            );
                            count -= 1;
                            event.player.getEntityData().setShort(HealthItem.TAG_DEATH_TEMP_HP_BOOSTS, count);
                            onDeathHealthLostMessage(event.player);
                        }

                    }

                }
            }

        }
    }

    private static void trigger(EntityPlayerMP player) {
        if (debug) { System.out.println("Trigger due to player: " + player.getName() + " being in area"); }
        startRaidNextNight(player);
    }
}
