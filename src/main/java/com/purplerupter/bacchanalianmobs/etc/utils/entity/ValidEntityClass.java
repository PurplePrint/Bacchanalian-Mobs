package com.purplerupter.bacchanalianmobs.etc.utils.entity;

import chumbanotz.mutantbeasts.entity.mutant.MutantCreeperEntity;
import chumbanotz.mutantbeasts.entity.mutant.MutantEndermanEntity;
import chumbanotz.mutantbeasts.entity.mutant.SpiderPigEntity;
import com.dhanantry.scapeandrunparasites.entity.monster.feral.EntityFerEnderman;
import com.dhanantry.scapeandrunparasites.entity.monster.infected.EntityInfEnderman;
import com.purplerupter.bacchanalianmobs.BacchanalianMobs;
import com.purplerupter.bacchanalianmobs.Compat;
import com.purplerupter.bacchanalianmobs.etc.CommonConfig;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.monster.EntityCaveSpider;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.entity.monster.EntityEnderman;
import net.minecraft.entity.monster.EntitySpider;
import tcb.spiderstpo.common.entity.mob.BetterCaveSpiderEntity;
import tcb.spiderstpo.common.entity.mob.BetterSpiderEntity;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ValidEntityClass {

    public static final Set<String> FLYING_ENTITIES = new HashSet<>();

    public static void initFlyingEntities(@Nullable final List<String> additional) {
        for (final String entity : Arrays.asList(
                "vex", "bat",
                "parrot"
        )) {
            FLYING_ENTITIES.add("minecraft:" + entity);
        }

        if (BacchanalianMobs.srParasitesIntegration) {
            for (final String entity : Arrays.asList(
                    "pri_vermin", "pri_yelloweye", "ada_yelloweye",
                    "bomber_light", "bomber_heavy",
                    "bogle", "wraith", "succor",
                    "overseer",
                    "anc_dreadnaut"
            )) {
                FLYING_ENTITIES.add(Compat.srparasitesId + ":" + entity);
            }
        }

        if (BacchanalianMobs.techgunsIntegration) {
            for (final String entity : Arrays.asList(
                    "attackhelicopter"
            )) {
                FLYING_ENTITIES.add(Compat.techgunsId + ":" + entity);
            }
        }

        if (additional != null && !additional.isEmpty()) {
            FLYING_ENTITIES.addAll(additional);
        }
    }

    public static boolean isEntityASpider(EntityLiving mob) {
        if (mob instanceof EntitySpider)
            return true;
        if (mob instanceof EntityCaveSpider)
            return true;

        // Spiders 2.0 compat
        if (BacchanalianMobs.spiders2Integration) {
            if (mob instanceof BetterSpiderEntity || mob instanceof BetterCaveSpiderEntity) {
                return true;
            }
        }

        // Mutant Beasts compat
        if (BacchanalianMobs.mutantBeastsIntegration) {
            if (mob instanceof SpiderPigEntity) { // TODO ???
                return true;
            }
        }

        return false;
    }

    public static boolean isEntityACreeper(EntityLiving mob) {
        if (mob instanceof EntityCreeper)
            return true;

        // TODO primitive mobs and other

        if (BacchanalianMobs.mutantBeastsIntegration) {
            if (mob instanceof MutantCreeperEntity) {
                return true;
            }
        }

        return false;
    }

//    public static boolean isEntityAEnderman(EntityLiving mob) {
    public static EndermanType isEntityAEnderman(EntityLiving mob) {
        if (mob instanceof EntityEnderman)
            return EndermanType.VANILLA;

        if (BacchanalianMobs.srParasitesIntegration) {
            if (mob instanceof EntityInfEnderman)
                return EndermanType.SRP_ASSIM;
            if (mob instanceof EntityFerEnderman)
                return EndermanType.SRP_FER;
        }

        if (BacchanalianMobs.mutantBeastsIntegration) {
            if (mob instanceof MutantEndermanEntity)
                return EndermanType.MUTANT_BEASTS;
        }

        return EndermanType.INVALID;
    }


    public static boolean isEntityFlying(@Nonnull final EntityLiving entity) {
        return isEntityFlying(EntityList.getKey(entity).toString());
    }


    public static boolean isEntityFlying(@Nonnull final String registryName) {
        return FLYING_ENTITIES.contains(registryName);
    }


    public enum EndermanType {
        DEFAULT,
        INVALID,
        VANILLA,
        SRP_ASSIM,
        SRP_FER,
        MUTANT_BEASTS
        ;

        public boolean isEnderman() {
            return this != DEFAULT && this != INVALID;
        }
    }
}
