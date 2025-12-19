package com.purplerupter.bacchanalianmobs.reaching;

import com.purplerupter.bacchanalianmobs.BacchanalianMobs;
import com.purplerupter.bacchanalianmobs.aaalib.debug.Crash;
import com.purplerupter.bacchanalianmobs.aiutils.target.LawfulTarget;
import com.purplerupter.bacchanalianmobs.etc.datastorage.CustomMobBreaking;
import com.purplerupter.bacchanalianmobs.etc.datastorage.CustomMobPillarBreaking;
import com.purplerupter.bacchanalianmobs.etc.datastorage.CustomMobPillaring;
import com.purplerupter.bacchanalianmobs.etc.datastorage.features.CustomJumpOverPit;
import com.purplerupter.bacchanalianmobs.etc.debug.DebugMessages;
import com.purplerupter.bacchanalianmobs.features.general.jumpoverpit.JumpOverPitAI;
import com.purplerupter.bacchanalianmobs.features.general.shortleap.ShortLeapAI;
import com.purplerupter.bacchanalianmobs.pathfinding.ICustomNavigator;
import com.purplerupter.bacchanalianmobs.pathfinding.newattempt.PurpleNavigateGround;
import com.purplerupter.bacchanalianmobs.pillaring.ai.Pillaring;
import com.purplerupter.bacchanalianmobs.reaching.ai.BreakPillarAI;
import com.purplerupter.bacchanalianmobs.reaching.check.PillaringCheck;
import com.purplerupter.bacchanalianmobs.reaching.check.ShortLeapCheck;
import com.purplerupter.bacchanalianmobs.reaching.main.AdvancedTargetReachingMain;
import com.purplerupter.bacchanalianmobs.reaching.main.EnumReachTargetAI;
import com.purplerupter.bacchanalianmobs.targetselection.ITargetAndReaching;
import com.purplerupter.bacchanalianmobs.transport.config.TransportConfig;
import com.purplerupter.bacchanalianmobs.transport.parrot.EntityAIRideParrot;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import net.minecraft.entity.EntityLiving;
import net.minecraft.util.math.BlockPos;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.Set;
import java.util.function.Consumer;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;
import static com.purplerupter.bacchanalianmobs.reaching.check.JumpOverPitCheck.jumpOverPitCheck;
import static com.purplerupter.bacchanalianmobs.reaching.check.PlayerPillarCheck.playerPillarCheck;
import static com.purplerupter.bacchanalianmobs.reaching.check.TransportFlightCheck.isTransportFlightSuitable;

public class ReachingTaskSelectionLogic {
//    public static boolean selectReachingAI(
//            final EntityLiving mob, final Set<EnumReachTargetAI> availableAIs,
//            final @Nullable CustomMobBreaking breaking, final @Nullable CustomMobPillaring pillaring,
//            final @Nullable TransportConfig transport, final @Nullable CustomJumpOverPit jumpOverPit,
//            final @Nullable CustomMobPillarBreaking pillarBreaking
//    ) {
//
//        // TODO remove debug
//        System.out.println("Select reaching AI...");
//
//        if (mob == null || mob.getAttackTarget() == null) {
////            DebugMessages.mobOrTargetIsNull(mob); // TODO сработало по неведомой причине для моба Techguns
//            return false;
//        }
//
////        if (!(mob.getAttackTarget() instanceof EntityPlayer)) {
////            // TODO Логику этого класса нужно выполнять только для игрока, иначе нет смысла. Или всё же нет?
////            return false;
////        }
//        if (!LawfulTarget.lawfulTarget(mob.getAttackTarget(), true)) {
//            return false;
//        }
//
//        if (debug) { System.out.println("Select reaching method... Available AIs: " + availableAIs); }
//
//        // Перебирать возможные варианты, следуя приоритетам
////        final Set<Integer> priorities = new HashSet<>(AdvancedTargetReachingMain.REACH_AI_PRIORITIES.keySet());
//        final IntOpenHashSet priorities = new IntOpenHashSet(AdvancedTargetReachingMain.REACH_AI_PRIORITIES.keySet());
////        final int[] priorities = AdvancedTargetReachingMain.REACH_AI_PRIORITIES.keySet()
////                .stream().mapToInt(Integer::intValue)
////                .sorted().toArray();
//        boolean suitableAI = false;
////        int mobLastTick = Integer.MIN_VALUE;
////        int pauseInterval = 6;
//
////        int index = 0;
//        while (!priorities.isEmpty()) {
////        while (index < priorities.length) {
//            if (suitableAI) {
//                return true;
//            }
//
////            // Т.к. методы проверок для каждой ИИ задачи довольно тяжёлые, нужно делать небольшую паузу между их вызовами, чтобы не создавать "бутылочное горлышко" для TPS
////            boolean makePause = true;
////            if (mobLastTick == Integer.MIN_VALUE) {
////                mobLastTick = mob.ticksExisted;
////                makePause = false;
////            }
////            if (makePause) {
////                if (mob.ticksExisted - mobLastTick < pauseInterval) {
////                    continue;
////                } else {
////                    mobLastTick = Integer.MIN_VALUE;
////                }
////            }
//
//            final int highestPriority = Collections.min(priorities);
//            final EnumReachTargetAI reachTargetAI = AdvancedTargetReachingMain.REACH_AI_PRIORITIES.get(highestPriority);
//            priorities.remove(highestPriority);
////            final int highestPriority = priorities[index];
////            final EnumReachTargetAI reachTargetAI = AdvancedTargetReachingMain.REACH_AI_PRIORITIES.get(highestPriority);
////            index++;
//            if (debug) { System.out.println(reachTargetAI.getClass().getSimpleName() + " is: " + reachTargetAI); }
//
////            // TODO remove debug!!!
////            if (true) {
////                System.out.println("yes");
////                enableDigging(mob, breaking);
////                return true;
////            }
//
//            switch (reachTargetAI) {
//                case SHORT_LEAP:
//                    if (!availableAIs.contains(EnumReachTargetAI.SHORT_LEAP)) {
//                        continue;
//                    }
//                    suitableAI = ShortLeapCheck.shortLeapCheck(mob, mob.getAttackTarget());
//                    if (debug) { System.out.println(reachTargetAI.name() + " suitable? " + suitableAI); }
//                    if (suitableAI) {
//                        ShortLeapAI.startLeap(mob);
//                    } else {
//                        continue;
//                    }
//                    break;
//
//                case JUMP_OVER_PIT:
//                    if (!availableAIs.contains(EnumReachTargetAI.JUMP_OVER_PIT)) {
//                        continue;
//                    }
////                    // TODO здесь дальше по вызовам происходит построение Path
////                    suitableAI = jumpOverPitCheck(mob, jumpOverPit);
////                    if (debug) { System.out.println(reachTargetAI.name() + " suitable? " + suitableAI); }
////                    if (suitableAI) {
////                        enableReach_JumpOver(mob);
////                    } else {
////                        continue;
////                    }
//                    jumpOverPitCheck(mob, jumpOverPit, path -> enableReach_JumpOver(mob));
//                    break;
//
//                case PILLAR_BREAKER:
//                    if (!availableAIs.contains(EnumReachTargetAI.PILLAR_BREAKER)) {
//                        continue;
//                    }
//                    if (pillarBreaking == null) {
//                        continue;
//                    }
//                    // Сложный в реализации и накладный по производительности метод: получить конструкцию столба на котором стоит игрок, или null если столба нет
//                    final @Nullable Set<BlockPos> pillarStructure = playerPillarCheck(mob, pillarBreaking); // TODO Set<BlockPos> - не работает, нужна инкапсуляция! // TODO инкапсуляция чего и зачем?
//                    suitableAI = (pillarStructure != null && !pillarStructure.isEmpty());
//                    if (debug) { System.out.println(reachTargetAI.name() + " suitable? " + suitableAI); }
//                    if (suitableAI) {
//                        breakPillar(mob, pillarBreaking, pillarStructure);
//                    } else {
//                        continue;
//                    }
////                    continue;
//                    break;
//
//                case TRANSPORT_FLIGHT:
//                    if (!availableAIs.contains(EnumReachTargetAI.TRANSPORT_FLIGHT)) {
//                        continue;
//                    }
//                    suitableAI = isTransportFlightSuitable(mob, transport);
//                    if (debug) { System.out.println(reachTargetAI.name() + " suitable? " + suitableAI); }
//                    if (suitableAI) {
//                        EntityAIRideParrot.enableFlight(mob);
//                    } else {
//                        continue;
//                    }
//                    break;
//
//                case PILLARING:
//                    if (!availableAIs.contains(EnumReachTargetAI.PILLARING)) {
//                        continue;
//                    }
////                    suitableAI = PillaringCheck.isPillaringSuitable(mob, pillaring);
//                    suitableAI = false && PillaringCheck.isPillaringSuitable(mob, pillaring); // TODO временно
//                    if (debug) { System.out.println(reachTargetAI.name() + " suitable? " + suitableAI); }
//                    if (suitableAI) {
//                        Pillaring.enablePillaring(mob);
//                    } else {
//                        continue;
//                    }
//                    break;
//
//                case DIGGING:
//                    if (!availableAIs.contains(EnumReachTargetAI.DIGGING)) {
//                        continue;
//                    }
//                    // Заглушка. На самом деле, вся логика "стоит ли копать или нет?" выполняется в 'shouldExecute()' ИИ-задачи копания
//                    // [22.10.2025] А если не заглушка, то что? Все варианты выше не подошли,
//                    // а делать какую-то специфическую проверку - ума не приложу, что и зачем.
//                    suitableAI = true; // TODO дополнительные проверки именно здесь?
//                    if (debug) { System.out.println(reachTargetAI.name() + " suitable? " + suitableAI); }
//                    if (suitableAI) {
//                        enableDigging(mob, breaking);
//                    } else {
//                        continue;
//                    }
//                    break;
//
//                default:
//                    System.err.println("WARNING: invalid " + reachTargetAI.getClass().getSimpleName() + " value. It is: " + reachTargetAI.name());
//                    Crash.crashGameIfAllowed();
//                    break;
//            }
//        }
//
//        return true;
//    }

    public static void selectReachingAI(
            final EntityLiving mob, final Set<EnumReachTargetAI> availableAIs,
            final @Nullable CustomMobBreaking breaking, final @Nullable CustomMobPillaring pillaring,
            final @Nullable TransportConfig transport, final @Nullable CustomJumpOverPit jumpOverPit,
            final @Nullable CustomMobPillarBreaking pillarBreaking,
//            final Runnable callbackSuccess, final Runnable callbackFail
            final Consumer<EnumReachTargetAI> callbackSuccess, final Runnable callbackFail
    ) {

//        // TODO remove debug
//        System.out.println("selectReachingAI");

        if (mob == null || mob.getAttackTarget() == null) {
            if (callbackFail != null)
                callbackFail.run();
//            // TODO remove debug
//            System.out.println("err01");
            return;
        }

        if (!LawfulTarget.lawfulTarget(mob.getAttackTarget(), true)) {
            if (callbackFail != null)
                callbackFail.run();
//            // TODO remove debug
//            System.out.println("err02");
            return;
        }

        if (debug) { System.out.println("Select reaching method... Available AIs: " + availableAIs); }

        try {
//            // TODO remove debug
//            System.out.println("try...");
            BacchanalianMobs.getExecutor().submitBatch(() ->
                    selectReachingAI_Async(
                            mob, availableAIs,
                            breaking, pillaring, transport, jumpOverPit, pillarBreaking,
                            callbackSuccess, callbackFail
                    )
            );

        } catch (Throwable t) {
            System.err.println("Unable to select an Advanced Reaching method:");
            t.printStackTrace();
        }

//        // TODO раньше здесь было 'return true', но, по логике - это за пределами цикла, значит, должно быть false,
//        //  т.к. попытка включить ИИ не удалась
//        if (callbackFail != null)
//            callbackFail.run();
        return;
    }

    private static void selectReachingAI_Async(
            final EntityLiving mob, final Set<EnumReachTargetAI> availableAIs,
            final @Nullable CustomMobBreaking breaking, final @Nullable CustomMobPillaring pillaring,
            final @Nullable TransportConfig transport, final @Nullable CustomJumpOverPit jumpOverPit,
            final @Nullable CustomMobPillarBreaking pillarBreaking,
//            final Runnable callbackSuccess, final Runnable callbackFail
            final Consumer<EnumReachTargetAI> callbackSuccess, final Runnable callbackFail
    ) {
//        // TODO remove debug
//        System.out.println("selectReachingAI_Async");
        // Перебирать возможные варианты, следуя приоритетам
//        final IntOpenHashSet priorities = new IntOpenHashSet(AdvancedTargetReachingMain.REACH_AI_PRIORITIES.keySet());
        final IntOpenHashSet priorities = new IntOpenHashSet(AdvancedTargetReachingMain.getPrioritiesKeySet()); // под замком synchronized
        boolean suitableAI = false;
        EnumReachTargetAI selectedAI = null;

        while (!priorities.isEmpty()) {
            if (suitableAI) {
                if (callbackSuccess != null)
//                    callbackSuccess.run();
                    callbackSuccess.accept(selectedAI);
                return;
            }

            final int highestPriority = Collections.min(priorities);
            final EnumReachTargetAI reachTargetAI = AdvancedTargetReachingMain.REACH_AI_PRIORITIES.get(highestPriority);
            priorities.remove(highestPriority);
            if (debug) { System.out.println(reachTargetAI.getClass().getSimpleName() + " is: " + reachTargetAI); }

            switch (reachTargetAI) {

                case SHORT_LEAP:
                    if (!availableAIs.contains(EnumReachTargetAI.SHORT_LEAP)) {
                        continue;
                    }
                    suitableAI = ShortLeapCheck.shortLeapCheck(mob, mob.getAttackTarget());
                    if (debug) { System.out.println(reachTargetAI.name() + " suitable? " + suitableAI); }
                    if (suitableAI) {
                        ShortLeapAI.startLeap(mob);
                    } else {
                        continue;
                    }
                    selectedAI = EnumReachTargetAI.SHORT_LEAP;
                    break;

                case JUMP_OVER_PIT:
                    if (!availableAIs.contains(EnumReachTargetAI.JUMP_OVER_PIT)) {
                        continue;
                    }
////                    // TODO здесь дальше по вызовам происходит построение Path
////                    suitableAI = jumpOverPitCheck(mob, jumpOverPit);
////                    if (debug) { System.out.println(reachTargetAI.name() + " suitable? " + suitableAI); }
////                    if (suitableAI) {
////                        enableReach_JumpOver(mob);
////                    } else {
////                        continue;
////                    }
//                    jumpOverPitCheck(mob, jumpOverPit, path -> enableReach_JumpOver(mob));
                    suitableAI = jumpOverPitCheck(mob, jumpOverPit, path -> enableReach_JumpOver(mob));
                    if (suitableAI) {

                    } else {
                        continue;
                    }
                    selectedAI = EnumReachTargetAI.JUMP_OVER_PIT;
                    break;

                case PILLAR_BREAKER:
                    if (!availableAIs.contains(EnumReachTargetAI.PILLAR_BREAKER)) {
                        continue;
                    }
                    if (pillarBreaking == null) {
                        continue;
                    }
                    // Сложный в реализации и накладный по производительности метод: получить конструкцию столба на котором стоит игрок, или null если столба нет
                    final @Nullable Set<BlockPos> pillarStructure = playerPillarCheck(mob, pillarBreaking); // TODO Set<BlockPos> - не работает, нужна инкапсуляция (ради 'int hash')!
                    suitableAI = (pillarStructure != null && !pillarStructure.isEmpty());
                    if (debug) { System.out.println(reachTargetAI.name() + " suitable? " + suitableAI); }
                    if (suitableAI) {
                        breakPillar(mob, pillarBreaking, pillarStructure);
                    } else {
                        continue;
                    }
                    selectedAI = EnumReachTargetAI.PILLAR_BREAKER;
                    break;

                case TRANSPORT_FLIGHT:
                    if (!availableAIs.contains(EnumReachTargetAI.TRANSPORT_FLIGHT)) {
                        continue;
                    }
                    suitableAI = isTransportFlightSuitable(mob, transport);
                    if (debug) { System.out.println(reachTargetAI.name() + " suitable? " + suitableAI); }
                    if (suitableAI) {
                        EntityAIRideParrot.enableFlight(mob);
                    } else {
                        continue;
                    }
                    selectedAI = EnumReachTargetAI.TRANSPORT_FLIGHT;
                    break;

                case PILLARING:
                    if (!availableAIs.contains(EnumReachTargetAI.PILLARING)) {
                        continue;
                    }
//                    suitableAI = PillaringCheck.isPillaringSuitable(mob, pillaring);
                    suitableAI = false && PillaringCheck.isPillaringSuitable(mob, pillaring); // TODO сейчас код Pillaring не готов
                    if (debug) { System.out.println(reachTargetAI.name() + " suitable? " + suitableAI); }
                    if (suitableAI) {
                        Pillaring.enablePillaring(mob);
                    } else {
                        continue;
                    }
                    selectedAI = EnumReachTargetAI.PILLARING;
                    break;

                case DIGGING:
                    if (!availableAIs.contains(EnumReachTargetAI.DIGGING)) {
                        continue;
                    }
                    // Заглушка. На самом деле, вся логика "стоит ли копать или нет?" выполняется в 'shouldExecute()' ИИ-задачи копания
                    // [22.10.2025] А если не заглушка, то что? Все варианты выше не подошли,
                    // а делать какую-то специфическую проверку - ума не приложу, что и зачем.
                    suitableAI = true; // TODO дополнительные проверки именно здесь?
                    if (debug) { System.out.println(reachTargetAI.name() + " suitable? " + suitableAI); }
//                    // TODO remove debug
//                    System.out.println(reachTargetAI.name() + " suitable? " + suitableAI);
                    if (suitableAI) {
                        enableDigging(mob, breaking);
                    } else {
                        continue;
                    }
                    selectedAI = EnumReachTargetAI.DIGGING;
                    break;

                default:
                    System.err.println("WARNING: invalid " + reachTargetAI.getClass().getSimpleName() + " value. It is: " + reachTargetAI.name());
                    Crash.crashGameIfAllowed();
                    break;
            }
        }

        if (suitableAI) {
            if (callbackSuccess != null)
//                    callbackSuccess.run();
                callbackSuccess.accept(selectedAI);
            return;
        }
    }

    private static void enableReach_JumpOver(final EntityLiving mob) {
//        for (final EntityAITasks.EntityAITaskEntry entry : mob.tasks.taskEntries) {
//            if (entry.action instanceof JumpOverPitAI) { // Если этот метод вызван - значит, моб уже имеет эту ИИ задачу (назначено в конфиге, применено методом из 'Features')
//                ((JumpOverPitAI) entry.action).enableJumpOver();
//                break;
//            }
//        }
        JumpOverPitAI.enableJumpOverPitForMob(mob);
    }

    private static void breakPillar(
            final EntityLiving mob,
            final CustomMobPillarBreaking pillarBreaking, final Set<BlockPos> pillarBlocks
    ) {
        if (mob == null || pillarBreaking == null) {
            DebugMessages.dataObjectIsNull(mob, pillarBreaking, CustomMobPillarBreaking.class.getSimpleName());
            Crash.crashGameIfAllowed();
            return;
        }

        // Подойти к наиболее удобному блоку, и начать ломать структуру столба
        BreakPillarAI.startPillarBreaking(mob, pillarBlocks);
    }

    private static void enableDigging(
            final EntityLiving mob,
            final CustomMobBreaking breaking
    ) {
//        // TODO remove debug
//        System.out.println("enableDigging...");
        if (mob == null || breaking == null) {
            DebugMessages.dataObjectIsNull(mob, breaking, CustomMobBreaking.class.getSimpleName());
            Crash.crashGameIfAllowed();
            return;
        }

        mob.getServer().addScheduledTask(() -> {

            if (!((ITargetAndReaching) mob).getReachingLauncher().isReachingAllowed()) {
//                // TODO remove debug
//                System.out.println("Not allowed");
                return;
            }

            if (mob.getNavigator() instanceof ICustomNavigator) {
                try {
                    final ICustomNavigator navigator = (ICustomNavigator) mob.getNavigator();
                    navigator.enableDiggingMode();
                    navigator.updatePathAfterDiggingPermission();

                } catch (Exception e) {
                    if (debug || true) {
                        System.err.println("Unable to enable digging mode for mob " + mob);
                        e.printStackTrace();
                    }
                    Crash.crashGameIfAllowed();
                }

            } else {
                if (debug || true) { System.err.println("Unable to enable digging mode because navigator for entity " + mob
                        + " is not " + PurpleNavigateGround.class.getSimpleName()
                        + " - it is " + mob.getNavigator().getClass().getSimpleName()); }
                Crash.crashGameIfAllowed();
            }

        });
    }
}