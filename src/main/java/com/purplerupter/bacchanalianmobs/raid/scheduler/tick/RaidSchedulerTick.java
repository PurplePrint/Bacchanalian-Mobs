package com.purplerupter.bacchanalianmobs.raid.scheduler.tick;

import com.purplerupter.bacchanalianmobs.etc.tickshift.TickShiftManager;
import com.purplerupter.bacchanalianmobs.raid.config.object.RaidProfile;
import com.purplerupter.bacchanalianmobs.raid.scheduler.utils.RaidPlayerList;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;

import static com.purplerupter.bacchanalianmobs.etc.utils.world.TimeUtils.isNightPadded;
import static com.purplerupter.bacchanalianmobs.aaalib.util.nbt.PlayerTag.getPersistent;
import static com.purplerupter.bacchanalianmobs.raid.RaidMain.RAID_STRING;
import static com.purplerupter.bacchanalianmobs.raid.executing.RaidTick.raidTickForPlayerShifted;
import static com.purplerupter.bacchanalianmobs.raid.scheduler.RaidScheduler.*;
import static com.purplerupter.bacchanalianmobs.raid.scheduler.RaidSchedulerConfig.raidReadyDimensions;
import static com.purplerupter.bacchanalianmobs.raid.scheduler.utils.IsPlayerWithinSpawnArea.isPlayerWithinSpawnArea;
import static com.purplerupter.bacchanalianmobs.raid.scheduler.utils.IsRaidTonight.isRaidTonight;
import static com.purplerupter.bacchanalianmobs.raid.scheduler.utils.Notify.notifyPlayerAboutRaidTonight;
import static com.purplerupter.bacchanalianmobs.raid.scheduler.utils.RaidPlayerList.containsPlayer;

public class RaidSchedulerTick {

    public static TickShiftManager raidShiftManager = new TickShiftManager();

    public static final Map<String, RaidProfile> raidProfileForPlayer = new HashMap<>();
    public static final String TOTAL_RAID_COUNT_FOR_PLAYER = RAID_STRING + "TotalRaidCount";
    public static final String SELECTED_PROFILE = RAID_STRING + "SelectedProfile";

    public static final List<String> alreadyNotifiedPlayers_RaidTonight = new ArrayList<>();

    private static int delay1 = 0;
    private static int delay2 = 0;

    public static boolean isDay = true;
    public static boolean raidTonight = false;

    public static boolean globalActiveRaid = false;
    public static boolean anyActiveRaid = false;
    public static boolean tempBool = false;

    public static void raidSchedulerTickForWorld(World world, short dimension) {
        if (world.isRemote) {
            return;
        }

        if (raidReadyDimensions.contains(dimension)) {
            tickRaidReadyDimensions(world, dimension);
        } else {
            tickOtherDimensions(world, dimension);
        }
    }

    private static void tickRaidReadyDimensions(World world, short dimension) {
//        if (globalActiveRaid || anyActiveRaid) {
        if (tempBool || anyActiveRaid) {
            updateShifts();
            // Выполнить тики рейда для игроков
            final List<RaidPlayerList> playersWithRaid_Copy = new ArrayList<>(playersWithRaid);
            for (EntityPlayer player : world.playerEntities) {
                if (containsPlayer(playersWithRaid_Copy, player.getName())) {
                    raidTickForPlayerShifted(player, world,
                            raidProfileForPlayer.get(player.getName()),
                            raidShiftManager.getShiftForPlayer(player.getName())
                    );
                }
            }
        }

        // С задержкой:
        // Активировать отложенный рейд для игроков, подошедших близко к своей точке спавна
        if (delay1 > 0) {
            delay1--;
        }
        if (delay1 <= 0) {
            for (EntityPlayer player : world.playerEntities) {
                String name = player.getName();
                if ( playersWithDelayedRaid.contains(name)
                        && !playersWithRaidNextNight.contains(name)
//                        && !playersWithRaid.containsKey(name)
                        && !containsPlayer(playersWithRaid, name)
                        && !skippedPlayersByMissingProfile.contains(name)
                        && !playersWithFinishedRaid.contains(name) ) {
                    if (isPlayerWithinSpawnArea(player, true)) {
                        startRaidNextNight(player);
                    }
                }
            }
        }

        // С задержкой:
        // Начать отложенный рейд для игроков у которых он активирован (должен произойти ближайшей ночью)
        if (delay2 > 0) {
            delay2--;
        }
        if (delay2 <= 0) {
            boolean isNight = isNightPadded(world);
            for (EntityPlayer player : world.playerEntities) {
                if (playersWithRaidNextNight.contains(player.getName())) {

                    if (isNight && getPersistent(player).getByte(RAID_NEXT_NIGHT_STATE) == 2) {
                        continue;
                    }
                    if (!isNight && getPersistent(player).getByte(RAID_NEXT_NIGHT_STATE) == 2) {
                        getPersistent(player).setByte(RAID_NEXT_NIGHT_STATE, (byte) 1);
                        continue;
                    }
                    if (isNight && getPersistent(player).getByte(RAID_NEXT_NIGHT_STATE) == 1) {
                        startActivatedDelayedRaid(player, world);
                    }

                }
            }
        }

        // Выполнять постоянно, но реже чем каждый тик (например, каждые 40 тиков)
        if (world.getTotalWorldTime() % 40 == 0) {

            // TODO remove
//            System.out.println("playersWithFinishedRaid: " + playersWithFinishedRaid);
//            for (EntityPlayer player : world.playerEntities) {
//                System.out.println("Persistent tag: " + getPersistent(player));
//            }

            isDay = !isNightPadded(world);
            raidTonight = isRaidTonight(world);

            // Добавить задержку чтобы:
            // Активировать отложенный рейд для игроков, подошедших близко к своей точке спавна
            delay1 = 10;

            // День, ночью которого начнётся рейд
            if (isDay && raidTonight) {
                // Оповестить игроков
                for (EntityPlayer player : world.playerEntities) {
                    if (!alreadyNotifiedPlayers_RaidTonight.contains(player.getName())
                            && !playersWithFinishedRaid.contains(player.getName())) {
                        notifyPlayerAboutRaidTonight(player);
                        // Храню в памяти, запись на диск здесь не нужна
                        alreadyNotifiedPlayers_RaidTonight.add(player.getName());
                    }
                }
                return;
            }

//            // Ночь наступила
//            if (!isDay) {
            // Задержка чтобы:
            // Начать отложенный рейд для игроков у которых он активирован (должен произойти ближайшей ночью)
            // Требуется дополнительная логика - начать рейд следующей ночью если в момент срабатывания уже была ночь
            // Поэтому проверка времени суток будет внутри кода, а триггер для выполнения будет всегда
            delay2 = 20;
//            }

            // Ночь наступила, рейд начинается
            if (!isDay && raidTonight) {

                if (!globalActiveRaid)
                    globalActiveRaid = true;
                if (!tempBool && !anyActiveRaid)
                    // Условие для выполнения кода в первый раз, до того как 'anyActiveRaid' будет истиной.
                    tempBool = true;

                for (EntityPlayer player : world.playerEntities) {
                    String name = player.getName();

                    if (playersWithFinishedRaid.contains(name)) {
                        continue;
                    }

                    // Не выполнять этот код для игроков у которых уже есть рейд в любом виде
                    if (playersWithDelayedRaid.contains(name)
                            || playersWithRaidNextNight.contains(name)
                            || containsPlayer(playersWithRaid, name)
                            || skippedPlayersByMissingProfile.contains(name)) {
                        continue;
                    }

                    NBTTagCompound persistentTag = getPersistent(player);
                    RaidProfile profile = null;

                    boolean perform = false;
                    if (!persistentTag.hasKey(ONE_TIME_RAID_ACTIONS_FINISHED)) {
                        perform = true;
                    }
                    if (!perform) {
                        if (!persistentTag.getBoolean(ONE_TIME_RAID_ACTIONS_FINISHED)) {
                            perform = true;
                        }
                    }

                    // Выполнить эти действия только один раз в начале рейда для игрока
                    if (perform) {
                        profile = oneTimeActionsForProfile(player, name, persistentTag, world, false);
                    }

                    if (profile == null) {
                        return;
                    }

                    // Начать рейд для игрока
                    if (isPlayerWithinSpawnArea(player)) {
                        startRaidForPlayer(player, profile, false, false);
                    }
                    // Игрок далеко от своей точки спавна - отложить рейд
                    else {
                        addDelayedRaidForPlayer(player);
                    }
                }
            }

            // Определить задержки для каждого игрока в многопользовательской игре.
            // С задержками выполнение кода будет более равномерным для процессора, без бутылочного горлышка.
            updateShifts();

            // Ночь рейдового дня закончилась, наступил следующий день
            if (isDay && globalActiveRaid) {
                globalActiveRaid = false;
                resetRaidCycle_Global(world);
            }

        }

    }

    private static void tickOtherDimensions(World world, short dimension) {

        if ( (world.getTotalWorldTime() + world.rand.nextInt(15)) % 40 == 0) {
            // Создать отложенный рейд для игроков, которые после начала рейда в обычном мире находились в неподходящем измерении
            // TODO реализовать этот код, или эти функции уже выполняет другой код?
            if (globalActiveRaid) {
                for (EntityPlayer player : world.playerEntities) {

                }
            }
        }

    }

    private static void updateShifts() {
        if (!playersWithRaid.isEmpty()
                && (raidShiftManager.shiftMapping == null || raidShiftManager.shiftMapping.isEmpty()) ) {
            final List<String> playersToAdd = new ArrayList<>();
            for (RaidPlayerList entry : playersWithRaid) {
                String playerName = entry.playerName;

                if (!playersToAdd.contains(playerName)) {
                    playersToAdd.add(playerName);
                }

            }
            raidShiftManager.updateShiftMapping(playersToAdd, null);
            if (debug) { System.out.println("Shift amount for per-player ticks: " + raidShiftManager.shiftMapping); }
        }
    }

}