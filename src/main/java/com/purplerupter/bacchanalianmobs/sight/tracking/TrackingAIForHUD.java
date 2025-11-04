package com.purplerupter.bacchanalianmobs.sight.tracking;

import com.purplerupter.bacchanalianmobs.sight.XRayEntityAI;
import com.purplerupter.bacchanalianmobs.sight.XRayExactEntityAI;
import com.purplerupter.bacchanalianmobs.sight.main.EnumXRayMode;
import com.purplerupter.bacchanalianmobs.sight.main.SightTags;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAITasks;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.common.util.FakePlayer;

import java.util.Set;

import static com.purplerupter.bacchanalianmobs.aaalib.util.nbt.PlayerTag.getPersistent;
import static com.purplerupter.bacchanalianmobs.sight.tracking.SetTargetAndProcessIconsNBT.setTargetAndProcessNBT;
import static com.purplerupter.bacchanalianmobs.sight.tracking.SightMessageSender.sendXRayNotificationMessage;
import static com.purplerupter.bacchanalianmobs.sight.tracking.TrackXRayAttackers.checkAttackersForPlayer;

public class TrackingAIForHUD extends EntityAIBase {

    private final EntityLiving mob;
    private EntityPlayer oldTarget = null;

    public boolean xRayCachedTracking;
    public boolean xRayExactTracking;

    public int trackInterval = 20;

    public TrackingAIForHUD(EntityLiving mob, boolean xRayCachedTracking, boolean xRayExactTracking) {
        this.mob = mob;

        this.xRayCachedTracking = xRayCachedTracking;
        this.xRayExactTracking = xRayExactTracking;
//        processInvalidBoolean();
    }

    public TrackingAIForHUD(EntityLiving mob, boolean xRayCachedTracking, boolean xRayExactTracking, int trackInterval) {
        this.mob = mob;

        this.xRayCachedTracking = xRayCachedTracking;
        this.xRayExactTracking = xRayExactTracking;
//        processInvalidBoolean();

        this.trackInterval = trackInterval;
    }

//    private void processInvalidBoolean() {
//        // Если запрещены оба - задача не должна быть назначена вовсе. Исправить ошибку.
//        if (!this.xRayExactTracking && !this.xRayCachedTracking) {
//            this.xRayExactTracking = true;
//            this.xRayCachedTracking = true;
//        }
//    }

    @Override
    public boolean shouldExecute() {
        return true;
    }

    @Override
    public void updateTask() {
        if (this.mob.ticksExisted % this.trackInterval == 0) {

            EntityLivingBase attackTarget = this.mob.getAttackTarget();
            if (attackTarget != null && attackTarget instanceof EntityPlayer && attackTarget.isEntityAlive()) {

                // Первый успешный вызов
                if (this.oldTarget == null) {
                    this.oldTarget = (EntityPlayer) attackTarget;
                    // Эта трекинговая ИИ задача будет назначена только мобам с X-Ray ИИ.
                    // Значит, команда отобразить значок на клиенте игрока-цели уже отправлена в основной ИИ задаче.
                    // Не нужно отправлять команду на клиент ещё раз.
                    return;
                }

                // Последующие успешные вызовы
                if (this.oldTarget != null) {
                    String oldTargetName = this.oldTarget.getName();
                    String newTargetName = ((EntityPlayer) attackTarget).getName(); // TODO redundant cast to EntityPlayer?
                    if ( !oldTargetName.equals(newTargetName) ) {
                        // Моб сменил цель для атаки
//                        updateTarget(this.oldTarget, (EntityPlayer) attackTarget);
                        removeMobFromTargetAttackersList(this.oldTarget);
                        this.oldTarget = (EntityPlayer) attackTarget;
                        return;
                    }
                }

            } else {
//                updateTarget();
                // Если у моба до этого была валидная цель для атаки, но теперь нет - исключить моба из списка угроз цели
                if (this.oldTarget != null) {
                    removeMobFromTargetAttackersList(this.oldTarget);
                    this.oldTarget = null;
                }
            }

        }
    }

    @Override
    public void resetTask() {
        if (this.oldTarget != null) {
            if (this.oldTarget instanceof EntityPlayer && !(this.oldTarget instanceof FakePlayer)) { // TODO нужно ли
//                removeMobFromTargetAttackersList(this.oldTarget);
                setTargetAndProcessNBT(this.mob, null, this.oldTarget, EnumXRayMode.EXACT, true);
                checkAttackersForPlayer((EntityPlayer) this.oldTarget, EnumXRayMode.EXACT);
                setTargetAndProcessNBT(this.mob, null, this.oldTarget, EnumXRayMode.CACHED, true);
                checkAttackersForPlayer((EntityPlayer) this.oldTarget, EnumXRayMode.CACHED);
            }
        }
        if (this.mob.getAttackTarget() != null) {
            if (this.mob.getAttackTarget() instanceof EntityPlayer) {
//                removeMobFromTargetAttackersList((EntityPlayer) this.mob.getAttackTarget());
                setTargetAndProcessNBT(this.mob, null, (EntityPlayer) this.mob.getAttackTarget(), EnumXRayMode.EXACT, true);
                checkAttackersForPlayer((EntityPlayer) this.mob.getAttackTarget(), EnumXRayMode.EXACT);
                setTargetAndProcessNBT(this.mob, null, (EntityPlayer) this.mob.getAttackTarget(), EnumXRayMode.CACHED, true);
                checkAttackersForPlayer((EntityPlayer) this.mob.getAttackTarget(), EnumXRayMode.CACHED);
            }
        }
    }

//    private void updateTarget(EntityPlayer previousTarget, EntityPlayer newTarget) {
//        // Скрыть HUD для старой цели, показать HUD для новой
//        removeMobFromTargetAttackersList(previousTarget);
//        showHUDForTarget(newTarget);
//        // TODO вместо отправки команды на клиент - сначала записывать в NBT, и на основании NBT разрешать/запрещать HUD!
//    }

    private void removeMobFromTargetAttackersList(EntityPlayer target) {
//        sendXRayNotificationMessage(target, EnumXRayTracking.HIDE, EnumXRayTracking.HIDE);
        NBTTagCompound persistentData = getPersistent(target);

        if (this.xRayExactTracking) {
            NBTTagCompound attackersExact = SightTags.getExactAttackersList(persistentData);
            if (!attackersExact.getKeySet().isEmpty()) {
                removeAttackerFromXRayList(attackersExact);
                tryToChangeHUDForTarget(target);
            }
        }

        if (this.xRayCachedTracking) {
            NBTTagCompound attackersCached = SightTags.getCachedAttackersList(persistentData);
            if (!attackersCached.getKeySet().isEmpty()) {
                removeAttackerFromXRayList(attackersCached);
                tryToChangeHUDForTarget(target);
            }
        }
    }

    private void removeAttackerFromXRayList(final NBTTagCompound tagList) {
        for (String key : tagList.getKeySet()) {
            try {
                int entityId = Integer.parseInt(key);
                if (this.mob.getEntityId() == entityId) {
                    tagList.removeTag(key);
                    return;
                }

            } catch (Exception e) {  }
        }
    }

    private void tryToChangeHUDForTarget(EntityPlayer target) {
        // Мой код добавляет X-Ray задачи только в targetTasks моба
        // TODO предполагается, что у моба может быть только один режим X-Ray
        boolean shouldStop = processTasksSet(this.mob.targetTasks.taskEntries, target);
        if (!shouldStop) {
            processTasksSet(this.mob.tasks.taskEntries, target);
        }
    }

    private boolean processTasksSet(final Set<EntityAITasks.EntityAITaskEntry> set, final EntityPlayer target) {
        if (!this.xRayCachedTracking && !this.xRayExactTracking) {
            // Оба режима запрещены, задача ничего не делает
            return true;
        }

        for (EntityAITasks.EntityAITaskEntry taskEntry : set) {
            if (this.xRayExactTracking) {
                if (taskEntry.action instanceof XRayExactEntityAI) {
                    // Show 'exact' icon
                    sendXRayNotificationMessage(target, EnumXRayTracking.NONE, EnumXRayTracking.SHOW);
                    return true;
                }
            }
            if (this.xRayCachedTracking) {
                if (taskEntry.action instanceof XRayEntityAI) {
                    // Show 'cached' icon
                    sendXRayNotificationMessage(target, EnumXRayTracking.SHOW, EnumXRayTracking.NONE);
                    return true;
                }
            }
        }

        return false;
    }

}
