package com.purplerupter.bacchanalianmobs.features.general.avoidexplosions;

import com.purplerupter.bacchanalianmobs.lords.ability.AbilitySapper;
import com.purplerupter.bacchanalianmobs.lords.ability.utils.sapper.EntityTNTNonDestructive;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.entity.monster.IMob;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.world.World;

import static com.purplerupter.bacchanalianmobs.features.general.avoidexplosions.HandleTNT.AVOID_RADIUS;

public class MobsInArea {
    public static void callMobsInArea(Entity explosive, World world, int fuse) {

        AxisAlignedBB area = new AxisAlignedBB(
                explosive.posX - AVOID_RADIUS, explosive.posY - AVOID_RADIUS, explosive.posZ - AVOID_RADIUS,
                explosive.posX + AVOID_RADIUS, explosive.posY + AVOID_RADIUS, explosive.posZ + AVOID_RADIUS
        );

        // Находим всех мобов вокруг и назначаем задачу убегать
        world.getEntitiesWithinAABB(EntityLiving.class, area).forEach(entity -> {
//            if (entity instanceof EntityLiving
            if ((entity.getEntityData().getBoolean("AvoidExplosions"))
                    && !(entity.getEntityData().hasKey("kamikazeCreeper"))
                    && !isExplosiveSafeFor(entity, explosive) ) {
//                System.out.println("Activate " + EntityAIRunAway.class.getSimpleName() + " for entity " + entity); // TODO remove debug
//                entity.tasks.addTask(1, new EntityAIRunAway(entity, explosive, fuse));
                EntityAIRunAway.activateRunAwayForMob(entity, explosive, fuse);
            }
        });
    }

    private static boolean isExplosiveSafeFor(EntityLiving mob, Entity explosive) {
//        if (AbilitySapper.isOwnerOf(explosive, mob)) {
//            return true;
//        }
//
//        return false;

        if (mob instanceof EntityCreeper && explosive instanceof EntityCreeper) {
            return true;
        }

        if (!(explosive instanceof EntityTNTNonDestructive)) {
            return false;
        }
        EntityTNTNonDestructive tnt = (EntityTNTNonDestructive) explosive;

        if (!tnt.noDamageToMonsters) {
            return false;
        }

        return ( (mob instanceof IMob) || (AbilitySapper.isOwnerOf(tnt, mob)) ); // В текущем коде, к существам IMob не применяется урон от этого взрыва
    }
}
