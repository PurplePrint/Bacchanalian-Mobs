package com.purplerupter.bacchanalianmobs.etc.utils.entity;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.monster.EntityHusk;
import net.minecraft.entity.monster.EntityPigZombie;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.monster.EntityZombieVillager;

public class ChildEntities {
    public static void isEntityChild(EntityLiving entity) {

    }

    public static void makeEntityNormal(EntityLiving entity) {
        changeState(entity, false);
    }

    public static void makeEntityChild(EntityLiving entity) {
        changeState(entity, true);
    }

    private static void changeState(EntityLiving entity, boolean isChild) {
        // BRUH
        if (entity instanceof EntityZombie) {
            ((EntityZombie) entity).setChild(isChild);
        } else if (entity instanceof EntityZombieVillager) {
            ((EntityZombieVillager) entity).setChild(isChild);
        } else if (entity instanceof EntityHusk) {
            ((EntityHusk) entity).setChild(isChild);
        } else if (entity instanceof EntityPigZombie) {
            ((EntityPigZombie) entity).setChild(isChild);
        }
    }
}
