package com.purplerupter.bacchanalianmobs.aaalib.provider.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.pathfinding.PathNodeType;

@TargetEntityClass(EntityLiving.class)
public interface EntityLivingDataProvider extends EntityLivingBaseDataProvider {

    static EntityLivingDataProvider getProvider(final EntityLiving entity) {
        if (entity == null) {
            throw new NullPointerException(Entity.class.getSimpleName() + " object is null");
        }

        // TODO целесообразность этой проверки? Неподходящий класс всё равно выкинет CCE при касте в return
//        final Class<? extends Entity> targetClass = EntityLiving.class;
////        if (!entity.getClass().isAssignableFrom(targetClass)) {
//        if (!targetClass.isAssignableFrom(entity.getClass())) {
//            throw new ClassCastException("Entity class: " + entity.getClass().getSimpleName()
//                    + " is not assignable from the target class for this DataProvider: " + targetClass);
//        }

        return (EntityLivingDataProvider) entity;
    }


    float getPathPriority(final PathNodeType nodeType);

    boolean hasATask(final Class<? extends EntityAIBase> aiClass);

    EntityLiving getActualEntity();

    EntityLivingBaseDataProvider getAttackTarget();
}