package com.purplerupter.bacchanalianmobs.pathfinding;

import com.purplerupter.bacchanalianmobs.BacchanalianMobs;
import com.purplerupter.bacchanalianmobs.aaalib.provider.entity.EntityLivingDataProvider;
import net.minecraft.entity.EntityLiving;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.pathfinding.PathNodeType;

public class EntityPathPriority {
    public static final String PATH_PRIORITIES_TAG = BacchanalianMobs.NBT_PREFIX + "PathPriorities";

    public static void processPrioritiesForEntity(final EntityLiving entity) {
        if (entity.getEntityData().hasKey(PATH_PRIORITIES_TAG)) {
            return;
        }

        final NBTTagCompound priorityList = new NBTTagCompound();

        for (final ExtendedPathNodeType nodeType : ExtendedPathNodeType.values()) {
            final PathNodeType vanillaNode = ExtendedPathNodeType.getVanilla(nodeType);

            if (vanillaNode != null) {
                priorityList.setFloat(
                        String.valueOf(nodeType.ordinal()),
                        entity.getPathPriority(vanillaNode)
                );

            } else {
                // TODO кастомные приоритеты для разных нод для разных мобов!
                priorityList.setFloat(
                        String.valueOf(nodeType.ordinal()),
                        nodeType.getPriority()
                );
            }
        }

        entity.getEntityData().setTag(PATH_PRIORITIES_TAG, priorityList);
    }

    public static float getPathPriority(final EntityLivingDataProvider entityIn, final ExtendedPathNodeType nodeType) {
//        if (entityIn.getEntityData().hasKey(PATH_PRIORITIES_TAG)) {
        if (entityIn.getEntityData_Actual().hasKey(PATH_PRIORITIES_TAG)) {
            // Entity-specific priority
            return entityIn.getEntityData_Actual()
                    .getCompoundTag(PATH_PRIORITIES_TAG).getFloat(
                            String.valueOf(nodeType.ordinal())
                    );

        } else {
            // Default priority
            return nodeType.getPriority();
        }
    }

    public static void setPathPriority(final EntityLivingDataProvider entityIn, final ExtendedPathNodeType nodeType, final float newPriority) {
        entityIn.getEntityData_Actual()
                .getCompoundTag(PATH_PRIORITIES_TAG)
                .setFloat(
                        String.valueOf(nodeType.ordinal()),
                        newPriority
                );
    }
}