package com.purplerupter.bacchanalianmobs.reaching.check;

import com.purplerupter.bacchanalianmobs.aiutils.target.LawfulTarget;
import com.purplerupter.bacchanalianmobs.etc.CommonConfig;
import com.purplerupter.bacchanalianmobs.aaalib.debug.Crash;
import com.purplerupter.bacchanalianmobs.transport.config.TransportConfig;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;
import static com.purplerupter.bacchanalianmobs.aiutils.passability.RoofChecker.isRoofTooClose;
import static com.purplerupter.bacchanalianmobs.transport.parrot.CheckIfAbyss.checkIfAbyss;

public class TransportFlightCheck {
    public static boolean isTransportFlightSuitable(final EntityLiving mob, final TransportConfig transportConfig) {
        if (transportConfig == null) {
            if (debug) { System.err.println(transportConfig.getClass().getSimpleName() + " is null!"); }
            if (CommonConfig.debugCrashGame) {
                Crash.crashGame();
            }
        }

        if (!transportConfig.allowFlight) {
            if (debug) { System.err.println("Invalid permission from config!"); }
            if (CommonConfig.debugCrashGame) {
                Crash.crashGame();
            }
            return false;
        }

        if (
                mob.isRiding() || !mob.isEntityAlive()
                || !mob.onGround
                || mob.isInWater() || mob.isInLava()
                || mob.isOnLadder()
        ) {
            if (debug) { System.out.println("Mob state is invalid"); }
            return false;
        }

        EntityLivingBase target = mob.getAttackTarget();
        if (!LawfulTarget.lawfulTarget(target)) {
            if (debug) { System.out.println("Target is invalid"); }
            return false;
        }
        if (
                !target.isEntityAlive()
                || target.isAirBorne
                || target.isInWater() || target.isInLava()
//                || target.isElytraFlying() // TODO а что если игрок летает?
        ) {
            if (debug) { System.out.println("Target's state is invalid"); }
            return false;
        }

        if (isRoofTooClose(mob)) {
            return false;
        }

        return checkIfAbyss(mob, target);
    }
}