package com.purplerupter.bacchanalianmobs.features.general.riding;

import com.purplerupter.bacchanalianmobs.BacchanalianMobs;
import com.purplerupter.bacchanalianmobs.etc.satellite.SatelliteMob;
import com.purplerupter.bacchanalianmobs.etc.satellite.SatelliteType;
import com.purplerupter.bacchanalianmobs.etc.utils.object.EntityKey;
import com.purplerupter.bacchanalianmobs.etc.utils.object.EntityKeyLong;
import com.purplerupter.bacchanalianmobs.lords.LordsMain;
import com.purplerupter.bacchanalianmobs.lords.ability.AbilityOverheat;
import com.purplerupter.bacchanalianmobs.lords.ability.main.AbilityBase;
import com.purplerupter.bacchanalianmobs.lords.event.LordEvents;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.passive.AbstractHorse;

import java.util.List;

public class StartRiding {
//    private static final Random random = new Random();

    public static final String HORSE_SATELLITE_NBT_TAG = BacchanalianMobs.NBT_PREFIX + "HorseSatellite";

    public static final float HORSE_SPEED = 1.5F;

    public static void spawnRider(final EntityLiving mob, final AbstractHorse horse) {
        // Устанавливаем нестандартную ИИ задачу, которая будет управлять лошадью
        horse.tasks.addTask(0, new EntityAIHorseControl(horse, mob)); // java.util.ConcurrentModificationException

        horse.setPosition(mob.posX, mob.posY, mob.posZ);
        horse.setGrowingAge(0); // Делаем лошадь взрослой
        horse.setHorseTamed(true); // Делаем лошадь приручённой

        // Добавляю тег моба-спутника
        horse.getEntityData().setString(
                HORSE_SATELLITE_NBT_TAG,
                EntityKeyLong.getKeyFromEntity(mob).toString()
        );
        horse.getEntityData().setByte(
                SatelliteMob.SATELLITE_ENUM_TYPE_NBT_TAG,
//                SatelliteMob.SatelliteTypeHUYHUYHUY.RIDING_HORSE.getByteValue()
                SatelliteType.RIDING_HORSE.getByteValue()
        );

        // ИИ задача, чтобы лошадь не жила слишком долго, когда её наездник умер
        final AICleanHorses aiClean = new AICleanHorses(horse);
        aiClean.linkRider(mob);
        horse.tasks.addTask(aiClean.getTaskPriority(), aiClean);

        // Если наездник - лорд, то лошадь должна иметь защиту от некоторых его способностей
        if (LordsMain.isLord(mob)) {
            final List<AbilityBase> abilities = LordEvents.abilitiesForLord.get(EntityKey.getKey(mob));
            if (abilities != null) {
                for (final AbilityBase ability : abilities) {

                    if (ability instanceof AbilityOverheat) {
                        horse.isImmuneToFire = true;
                        break;
                    }

                }
            }
        }

        // Добавляем лошадь в мир и сажаем моба на неё
        mob.world.spawnEntity(horse);
        mob.startRiding(horse, true);
    }
}