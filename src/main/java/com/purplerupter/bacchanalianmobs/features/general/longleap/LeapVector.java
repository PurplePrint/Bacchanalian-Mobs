package com.purplerupter.bacchanalianmobs.features.general.longleap;

import com.purplerupter.bacchanalianmobs.aiutils.main.AIConstants;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.math.Vec3d;

public class LeapVector {
    public static Vec3d getLeapVector(final EntityLiving mob, final EntityLivingBase target, final double flightTime, final short normalDistance) {
//                double bonus = 1.3;
        double bonus = 1.45;
        double breakAheadBonus = 1.2;
        double factor = 1;
        double factorRaw = 1;

        Vec3d start = mob.getPositionVector();
        Vec3d predicted = target.getPositionVector()
//                        .add(target.motionX * t, 0, target.motionZ * t);
//                        .add(target.motionX * (t * 20) * 10, 0, target.motionZ * (t * 20) * 10);
                .add(target.motionX * flightTime * breakAheadBonus, 0, target.motionZ * flightTime * breakAheadBonus);

        double dx = predicted.x - start.x;
        double dz = predicted.z - start.z;

        double distance = Math.sqrt(dx * dx + dz * dz);

        double dy = target.posY - mob.posY;
        // Y-компонент — не из физики, а вручную
        double vy = 0.3 + Math.max(0.3, distance * 0.004);

        if (distance > normalDistance) {
//                    double bonusForDistance = distance / NORMAL_RANGE;
            factorRaw = distance / normalDistance;
//                    bonusForDistance /= 10;
//                    factor = factorRaw / 12;
            factor = factorRaw / 15;
            vy += factor;
        }

        if (dy >= 0.7) {
            double oneBlockUp = 1D / 20D;
            oneBlockUp *= 1.5;
            vy += dy * oneBlockUp;
            double gravityAffect = AIConstants.MINECRAFT_GRAVITY_DOUBLE * (flightTime / 20);
//                    double gravityAffect = g * 1.2 * (t / 20);
//                    gravityAffect *= 5;
            gravityAffect *= 10;
            vy += gravityAffect;
        }

        double speedFactor = 2.0;
        double vx = dx / (flightTime * speedFactor);
        double vz = dz / (flightTime * speedFactor);

        double penalty = 0.935;
        if (factorRaw > 2.1) {
            for (int i = 0; i < (int) factorRaw; i++) {
                bonus *= penalty;
            }
        }

        if (bonus > 1) {
            vx *= bonus;
            vz *= bonus;
        }

        // TODO remove debug
//        Vec3d vec3d = new Vec3d(vx, vy, vz);
//        for (EntityPlayer player : mob.world.playerEntities) {
//            player.sendMessage(new TextComponentString("Leap vector: " + vec3d));
//        }

        return new Vec3d(vx, vy, vz);
//        return vec3d;
    }
}