package com.purplerupter.bacchanalianmobs.etc.mixin.early;

import com.purplerupter.bacchanalianmobs.aaalib.provider.entity.EntityLivingBaseDataProvider;
import com.purplerupter.bacchanalianmobs.aaalib.provider.entity.EntityLivingDataProvider;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAITasks;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.pathfinding.PathNodeType;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value = EntityLiving.class, priority = 2000)
public class EntityLivingMixin$DataProvider extends EntityLivingBaseMixin$DataProvider implements EntityLivingDataProvider {

    private EntityLiving getEntityObj() {
        if (this == null) {
            throw new NullPointerException(EntityLivingMixin$DataProvider.class.getSimpleName() + " is null!");
        }
        if (!( getObj() instanceof EntityLiving )) {
            throw new ClassCastException(getObj().getClass().getSimpleName() + " is not instance of " + EntityLiving.class.getSimpleName() + "!");
        }
        return ((EntityLiving) getObj());
    }

    private Object getObj() {
        return ((Object) this);
    }


    @Override
    public ItemStack getItemStackFromSlot(EntityEquipmentSlot slotIn) {
        return getEntityObj().getItemStackFromSlot(slotIn);
    }


    @Override
    public float getPathPriority(final PathNodeType nodeType) {
        return getEntityObj().getPathPriority(nodeType);
    }

    @Override
    public boolean hasATask(final Class<? extends EntityAIBase> aiClass) {
        for (final EntityAITasks.EntityAITaskEntry entry : getEntityObj().tasks.taskEntries) {
            if (aiClass.isAssignableFrom(entry.action.getClass())) {
                return true;
            }
        }

        for (final EntityAITasks.EntityAITaskEntry entry : getEntityObj().targetTasks.taskEntries) {
            if (aiClass.isAssignableFrom(entry.action.getClass())) {
                return true;
            }
        }

        return false;
    }

    @Override
    public EntityLiving getActualEntity() {
        return getEntityObj();
    }

    @Override
    public EntityLivingBaseDataProvider getAttackTarget() {
        return EntityLivingBaseDataProvider.getProvider(getEntityObj().getAttackTarget());
    }
}