package com.purplerupter.bacchanalianmobs.reaching.check;

import com.purplerupter.bacchanalianmobs.aaalib.debug.Crash;
import com.purplerupter.bacchanalianmobs.aiutils.MobState;
import com.purplerupter.bacchanalianmobs.etc.CommonConfig;
import com.purplerupter.bacchanalianmobs.etc.datastorage.CustomMobPillaring;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;

import javax.annotation.Nullable;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;

public class PillaringCheck {
    public static boolean isPillaringSuitable(final EntityLiving mob, final CustomMobPillaring config) {
        if (config == null) {
            if (debug) { System.err.println(config.getClass().getSimpleName() + " is null!"); }
            if (CommonConfig.debugCrashGame) {
                Crash.crashGame();
            }
            return false;
        }

//        if (!LawfulTarget.lawfulTarget(mob)) {
//            // TODO add debug
//            return false;
//        }
        final @Nullable EntityLivingBase target = mob.getAttackTarget();
        if (!validTarget(target)) {
            if (debug) { System.out.println("Target is invalid"); }
            return false;
        }

        if (!MobState.isValidState(mob)) {
            if (debug) { System.out.println("Mob state is invalid"); }
            return false;
        }

        if (target.posY - mob.posY < mob.height * 0.8F) {
            // Самая очевидная проверка - если игрок стоит недостаточно высоко относительно моба, столб явно не требуется
            if (debug) { System.out.println("Mob is too close to the target by the Y axis"); }
            return false;
        }

        if (mob.getDistanceSq(target.posX, mob.posY, target.posZ) >= 7F * 7F) {
            // Если моб слишком далеко от цели по X- и Z-осям - не выполнять.
            // TODO На определенном рельефе местности (например - путь по нижнему ярусу перекрыт стеной, а по верхнему свободен) это может мешать.
            //  Но на этот случай есть другие ИИ достижения (полёт например)

            if (pillarInTheoryPathfinding(mob, config)) {
                // Теоретический расчёт: если построить столб и подняться на уровень игрока, будет ли прямой путь между мобом и игроком?
                return true;
            }

            if (debug) { System.out.println("Mob is too far from the target by X/Z axis"); }
            return false;
        }

        if (!mob.getNavigator().noPath()) {
            // У моба есть какой-то путь, и скорее всего - это путь к цели. Постройка столба не требуется.
            // TODO проверить состоятельность этой логики
            if (debug) { System.out.println("Mob has a path, so pillaring is not available option"); }
            return false;
        }

        return true;
    }

    private static boolean validTarget(final @Nullable EntityLivingBase target) {
        if (target == null || !target.isEntityAlive()) {
            return false;
        }

        if (target.isAirBorne) {
            // Не нужно пытаться строить столб к летающему мобу/игроку
            return false;
        }

        if (target instanceof EntityPlayer) {
            final EntityPlayer player = (EntityPlayer) target;
            if (player.isCreative() || player.isSpectator()) {
                return false;
            }
        }

        return true;
    }

    private static boolean pillarInTheoryPathfinding(final EntityLiving mob, final CustomMobPillaring config) {
        // TODO добавить продвинутый алгоритм
        return false;
    }
}