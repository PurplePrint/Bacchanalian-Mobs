package com.purplerupter.bacchanalianmobs;

import com.purplerupter.bacchanalianmobs.aaalib.cache.update.EnumSnapshotRateMode;
import com.purplerupter.bacchanalianmobs.aaalib.event.WorldLoadEventHandler;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

public class ServerTick {

    private static long tickStartTime = 0L;
    private static long tickEndTime = 0L;
    public static int millisecondsForCurrentTick = 0;
    public static EnumSnapshotRateMode rateMode = EnumSnapshotRateMode.getDefaultMode();
    private static int counter = 0;

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;

        counter++;
        if (counter % WorldLoadEventHandler.TICKS_BETWEEN_RATE_CHANGE == 0) {
            counter = 0;
            rateMode = EnumSnapshotRateMode.getActualMode(ServerTick.millisecondsForCurrentTick);
        }

        // Обновление снимков мира
//        WorldLoadEventHandler.processWaitingChunks(rateMode); // перенести в WorldTick!

        // Entity modification
        // TODO хранилища данных
//        for (final EntityLiving waitingEntity : EntityModificationQueue.ENTITIES_TO_MODIFICATION_WAITING_PLAYER_READY) {
//
//        }
//        for (final EntityLiving minion : EntityModificationQueue.MINIONS_TO_MODIFICATION_WAITING_OWNER_READY) {
//
//        }
    }

    /**
     * Вычислить длительность текущего тика в миллисекундах.
     * Предполагается, что код, которому нужно знать длительность, будет выполняться в конце тика.
     * Иначе - это значение будет актуально для предыдущего тика.
     */

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onTickStart(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.START) {

            tickStartTime = System.currentTimeMillis();

        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onTickEnd(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {

            tickEndTime = System.currentTimeMillis();
            millisecondsForCurrentTick = (int) (tickEndTime - tickStartTime);

        }
    }
}