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
    private static final Field IS_FLAMING_FIELD = ReflectionHelper.findField(net.minecraft.world.Explosion.class, "isFlaming", "field_77286_a");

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

            } catch (IllegalAccessException e) {
                e.printStackTrace();
            }
        }
    }

}
