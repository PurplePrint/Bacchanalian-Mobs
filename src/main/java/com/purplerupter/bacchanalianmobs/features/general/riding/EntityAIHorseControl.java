package com.purplerupter.bacchanalianmobs.features.general.riding;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.ai.EntityAIBase;

import static com.purplerupter.bacchanalianmobs.features.general.riding.StartRiding.HORSE_SPEED;

public class EntityAIHorseControl extends EntityAIBase {
    private final EntityLiving horse;
    private final EntityLiving rider;

    private boolean enabled;

    public EntityAIHorseControl(final EntityLiving horse, final EntityLiving rider) {
        this.horse = horse;
        this.rider = rider;
        enable();
        setMutexBits(1);
    }

    @Override
    public boolean shouldExecute() {
        return this.rider != null && this.rider.isRiding();
    }

    @Override
    public void startExecuting() {
        enable();
    }

    private void enable() {
        this.enabled = true;
    }

    @Override
    public boolean shouldContinueExecuting() {
        return this.enabled;
    }

    @Override
    public void updateTask() {
        // TODO Сократить частоту вызовов перестроения пути
        // TODO подсмотреть код, который позволит строить новый путь редко, но чтобы не было проблемы когда моб не идёт по пути вообще
        // Синхронизируем движение лошади с движением наездника
        this.horse.getNavigator().tryMoveToEntityLiving(this.rider, HORSE_SPEED);
//            horse.rotationYaw = rider.rotationYaw; // Синхронизируем поворот // TODO
    }

    @Override
    public void resetTask() {
        this.enabled = false;
    }
}