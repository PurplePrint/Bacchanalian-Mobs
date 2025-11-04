package com.purplerupter.bacchanalianmobs.etc.satellite;

import com.purplerupter.bacchanalianmobs.BacchanalianMobs;
import com.purplerupter.bacchanalianmobs.aaalib.util.enumutils.SerializableEnum;
import com.purplerupter.bacchanalianmobs.etc.utils.object.EntityKeyLong;
import com.purplerupter.bacchanalianmobs.features.general.riding.StartRiding;
import com.purplerupter.bacchanalianmobs.lords.ability.AbilityHydra;
import com.purplerupter.bacchanalianmobs.lords.ability.AbilityMinions;
import com.purplerupter.bacchanalianmobs.lords.ability.AbilityOverheat;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;

import java.util.Arrays;
import java.util.List;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;

/**
 * Мобы-спутники - это мобы, привязанные к другому мобу, который их породил:
 * - Лошади для наездников,
 * - Клоны Гидры для лорда (AbilityHydra)
 * - Миньоны для лорда (AbilityMinion)
 * - Огненные слаймы при попадании пуль в лорда (AbilityOverheat)
 */
public class SatelliteMob {
    public static final String SATELLITE_MOB_NBT_TAG = BacchanalianMobs.NBT_PREFIX + "SatelliteMob";
    public static final String SATELLITE_ENUM_TYPE_NBT_TAG = BacchanalianMobs.NBT_PREFIX + "SatelliteEnumType";

    public static final List<String> SATELLITE_TAGS = Arrays.asList(
            SATELLITE_MOB_NBT_TAG,
            AbilityMinions.MINION_NBT_TAG,
            AbilityHydra.HYDRA_HOST_NBT_TAG,
            AbilityOverheat.MAGMA_CUBE_SATELLITE_NBT_TAG,
            StartRiding.HORSE_SATELLITE_NBT_TAG
    );

    public static SatelliteType getSatelliteStatus(final EntityLiving mob) {
        if (mob.getEntityData().hasKey(StartRiding.HORSE_SATELLITE_NBT_TAG)) {
            return SatelliteType.RIDING_HORSE;
        } else if (mob.getEntityData().hasKey(AbilityMinions.MINION_NBT_TAG)) {
            return SatelliteType.MINIONS_MINION;
        } else if (mob.getEntityData().hasKey(AbilityHydra.HYDRA_HOST_NBT_TAG)) {
            return SatelliteType.HYDRA_CLONE;
        }
        // Код ниже не работает, т.к. в AbilityOverheat я использую другую запись тега
//        else if (mob.getEntityData().hasKey(AbilityOverheat.MAGMA_CUBE_SATELLITE_NBT_TAG)) {
//            return SatelliteType.OVERHEAT_CONVERTED_MAGMACUBE;
//        }

        if (mob.getEntityData().hasKey(SatelliteMob.SATELLITE_ENUM_TYPE_NBT_TAG)) {
            final byte type = mob.getEntityData().getByte(SatelliteMob.SATELLITE_ENUM_TYPE_NBT_TAG);
            if (type == SatelliteType.OVERHEAT_CONVERTED_MAGMACUBE.getByteValue()) {
                return SatelliteType.OVERHEAT_CONVERTED_MAGMACUBE;
            }
        }

        return SatelliteType.NOT_SATELLITE;
    }

    public static Entity getParentForSatellite(Entity satellite) {
        if (satellite.world.isRemote) return null;

        EntityKeyLong parentKey = null;

//        List<String> tags = Arrays.asList(
//                SATELLITE_MOB_NBT_TAG,
//                AbilityMinions.MINION_NBT_TAG,
//                AbilityHydra.HYDRA_HOST_NBT_TAG,
//                AbilityOverheat.MAGMA_CUBE_SATELLITE_NBT_TAG,
//                StartRiding.HORSE_SATELLITE_NBT_TAG
//        );

        for (int i = 0; i < SATELLITE_TAGS.size(); i++) {
            parentKey = EntityKeyLong.getKeyFromString(satellite.getEntityData().getString( SATELLITE_TAGS.get(i) ));
            if (parentKey != null) {
                break;
            }
        }
        if (parentKey != null) {
            if (satellite.getServer().getWorld(parentKey.dimensionId) == null) {
                return null;
            }
            for (Entity entity : satellite.getServer().getWorld(parentKey.dimensionId).loadedEntityList) {
                // TODO optimization or broke?
//                if ( !(entity instanceof EntityLivingBase) ) {
//                    continue;
//                }
                if (entity.getUniqueID().equals(parentKey.uuid)) {
                    if (debug) { System.out.println("Bingo!"); }
                    return entity;
                }
            }
        }

        return null;
    }

    public static boolean isSatelliteHorse(Entity entity) {
        if (entity.getEntityData().hasKey(StartRiding.HORSE_SATELLITE_NBT_TAG)) {
            return entity.getEntityData().getBoolean(StartRiding.HORSE_SATELLITE_NBT_TAG);
        }

        return false;
    }

    @Deprecated
    public enum SatelliteTypeHUYHUYHUY implements SerializableEnum {
        DEFAULT,
        NOT_SATELLITE,
        MINIONS_MINION,
        HYDRA_CLONE,
        OVERHEAT_CONVERTED_MAGMACUBE,
        RIDING_HORSE
        ;

        public static SatelliteTypeHUYHUYHUY enumFromByte(byte index) {
            if (index >= 0 && index < SatelliteTypeHUYHUYHUY.values().length) {
                return SatelliteTypeHUYHUYHUY.values()[index];
            } else {
                throw new IllegalArgumentException("Invalid byte value for " + SatelliteTypeHUYHUYHUY.class.getSimpleName() + ": " + index);
            }
        }

        public static SatelliteTypeHUYHUYHUY getFromString(String string) {
            for (SatelliteTypeHUYHUYHUY type : SatelliteTypeHUYHUYHUY.values()) {
                if (type.name().equals(string)) {
                    return type;
                }
            }
            throw new IllegalArgumentException("Unexpected value: " + string);
        }
    }

}
