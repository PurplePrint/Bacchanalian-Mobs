package com.purplerupter.bacchanalianmobs.aaalib.cache.data.entity;

import com.purplerupter.bacchanalianmobs.aaalib.provider.entity.EntityLivingBaseDataProvider;
import com.purplerupter.bacchanalianmobs.aaalib.provider.entity.EntityLivingDataProvider;
import com.purplerupter.bacchanalianmobs.aaalib.provider.entity.TargetEntityClass;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAITasks;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;

import java.util.HashSet;
import java.util.Set;

//public class CachedEntityLivingData extends CachedEntityData {
@TargetEntityClass(EntityLiving.class)
public class CachedEntityLivingData extends CachedEntityLivingBaseData implements EntityLivingDataProvider {
//    public final Class<? extends Entity> entityClass;

    protected final Set< Class<? extends EntityAIBase> > tasks;
    protected final Set< Class<? extends EntityAIBase> > targetTasks;

    private final EntityLiving actualEntityObject;

    private final NonNullList<ItemStack> inventoryHands = NonNullList.<ItemStack>withSize(2, ItemStack.EMPTY);
    private final NonNullList<ItemStack> inventoryArmor = NonNullList.<ItemStack>withSize(4, ItemStack.EMPTY);

    public CachedEntityLivingData(final EntityLiving entity) {
        super(entity);

        this.actualEntityObject = entity;

//        this.entityClass = entity.getClass();
        this.tasks = initAITasksCache(entity, (byte) 0);
        this.targetTasks = initAITasksCache(entity, (byte) 1);

        fillItemStorages(entity);
    }

    private void fillItemStorages(final EntityLiving origin) {
        for (int i = 0; i < origin.inventoryArmor.size(); ++i) {
            this.inventoryArmor.set(i, origin.inventoryArmor.get(i));
        }

        for (int j = 0; j < origin.inventoryHands.size(); ++j) {
            this.inventoryHands.set(j, origin.inventoryHands.get(j));
        }
    }

    @Override
    public ItemStack getItemStackFromSlot(EntityEquipmentSlot slotIn) {
        switch (slotIn.getSlotType())
        {
            case HAND:
                return this.inventoryHands.get(slotIn.getIndex());
            case ARMOR:
                return this.inventoryArmor.get(slotIn.getIndex());
            default:
                return ItemStack.EMPTY;
        }
    }

    private static Set<Class<? extends EntityAIBase>> initAITasksCache(final Entity entity, final byte mode) {
        if (entity instanceof EntityLiving) {
            final EntityLiving entityLiving = (EntityLiving) entity;
            final Set< Class<? extends EntityAIBase> > tasks = new HashSet<>();
//            for (final EntityAITasks.EntityAITaskEntry entry : entityLiving.tasks.taskEntries) {
            for (final EntityAITasks.EntityAITaskEntry entry : (mode == 0
                    ? entityLiving.tasks.taskEntries
                    : entityLiving.targetTasks.taskEntries)
            ) {
                tasks.add(entry.action.getClass());
            }
            return tasks;

        } else {
            return null;
        }
    }

    @Override
    public boolean hasATask(final Class<? extends EntityAIBase> aiClass) {
        if (hasTaskInCollection(this.tasks, aiClass)) {
            return true;
        }

        if (hasTaskInCollection(this.targetTasks, aiClass)) {
            return true;
        }

        return false;
    }

    @Override
    public EntityLiving getActualEntity() {
        synchronized (this.actualEntityObjectMonitor) {
            return this.actualEntityObject;
        }
    }

    private volatile EntityLivingBaseDataProvider attackTarget = null;

    @Override
    public EntityLivingBaseDataProvider getAttackTarget() {
        return this.attackTarget;
    }

    public void updateAttackTarget(final EntityLivingBase newTarget) {
        updateAttackTarget(EntityLivingBaseDataProvider.getProvider(newTarget));
    }

    public void updateAttackTarget(final EntityLivingBaseDataProvider newTarget) {
        this.attackTarget = newTarget;
    }

    private static boolean hasTaskInCollection(
            final Set<Class<? extends EntityAIBase>> collection, final Class<? extends EntityAIBase> requiredClass
    ) {
        for (final Class<? extends EntityAIBase> aClass : collection) {
            if (aClass == requiredClass) {
                return true;
            }
        }

        return false;
    }
}