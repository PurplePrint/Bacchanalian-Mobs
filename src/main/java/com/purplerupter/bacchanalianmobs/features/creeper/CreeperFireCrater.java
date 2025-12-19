package com.purplerupter.bacchanalianmobs.features.creeper;

import com.purplerupter.bacchanalianmobs.etc.utils.entity.ValidEntityClass;
import com.purplerupter.bacchanalianmobs.features.FeaturesSpawnHandler;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraftforge.event.world.ExplosionEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.ReflectionHelper;

import java.lang.reflect.Field;

import static com.purplerupter.bacchanalianmobs.etc.utils.entity.ValidEntityClass.isEntityACreeper;

public class CreeperFireCrater {
    private static Field IS_FLAMING_FIELD;
    private static Field CAUSES_FIRE_FIELD;
    static {
        try {
            IS_FLAMING_FIELD = ReflectionHelper.findField(net.minecraft.world.Explosion.class, "isFlaming", "field_77286_a");
            CAUSES_FIRE_FIELD = ReflectionHelper.findField(net.minecraft.world.Explosion.class, "causesFire", "field_77286_a");

        } catch (Exception e1) {

            try {
                CAUSES_FIRE_FIELD = ReflectionHelper.findField(net.minecraft.world.Explosion.class, "causesFire", "field_77286_a");

            } catch (Exception e2) {
                System.err.println("Unable to setup 'isFlaming'/'causesFire' field for Reflection");

                System.err.println("Exception #1 (isFlaming):");
                e1.printStackTrace();

                System.err.println("Exception #2 (causesFire):");
                e2.printStackTrace();
            }
        }
    }

    @SubscribeEvent
    public void onExplosionDetonate(ExplosionEvent.Detonate event) {
//        if (event.getExplosion().getExplosivePlacedBy() instanceof EntityCreeper) {
        EntityLivingBase entity = event.getExplosion().getExplosivePlacedBy();
        if (entity == null) {
            return;
        }

        if (entity.getEntityData().hasKey(FeaturesSpawnHandler.FIRE_CRATER_ENABLED_NBT_TAG)) {
            try {
                IS_FLAMING_FIELD.setBoolean(event.getExplosion(), true);

            } catch (Exception e1) {

                try {
                    CAUSES_FIRE_FIELD.setBoolean(event.getExplosion(), true);

                } catch (Exception e2) {
                    System.err.println("Unable to set 'isFlaming'/'causesFire' field to this Explosion");

                    System.err.println("Exception #1 (isFlaming):");
                    e1.printStackTrace();

                    System.err.println("Exception #2 (causesFire):");
                    e2.printStackTrace();
                }
            }
        }
    }

}
