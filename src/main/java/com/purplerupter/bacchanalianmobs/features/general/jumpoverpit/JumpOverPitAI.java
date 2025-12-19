package com.purplerupter.bacchanalianmobs.features.general.jumpoverpit;

import com.purplerupter.bacchanalianmobs.aiutils.target.LawfulTarget;
import com.purplerupter.bacchanalianmobs.etc.datastorage.features.CustomJumpOverPit;
import com.purplerupter.bacchanalianmobs.features.general.longleap.LongLeapAIMutex;
import com.purplerupter.bacchanalianmobs.reaching.check.JumpOverPitCheck;
import com.purplerupter.bacchanalianmobs.targetselection.ITargetAndReaching;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAITasks;

import javax.annotation.Nullable;

/**
 * Задача, которая осуществляет прыжок через яму, включаясь и выключаясь сторонней логикой.
 * Так же, принимает вкл/выкл от задачи JumpOverPitShortening, которая не связана с прыжками через яму,
 * а нужна для сокращения пути.
 * Сам прыжок управляется ИИ задачей 'LongLeap'. Эта задача лишь определяет начало/прекращение прыжка.
 */
public class JumpOverPitAI extends EntityAIBase {

    // TODO централизованно
    public static final int TASK_PRIORITY = 1;
    public static final int LEAP_TASK_PRIORITY = 1;

    private final EntityLiving mob;
    private @Nullable EntityLivingBase target;

    private final CustomJumpOverPit jumpOverPitConfig;

    public boolean reachingByJumpOverEnabled = false;

    private boolean should = false;

    // bruh
    private boolean rEsEt = false;

    public JumpOverPitAI(EntityLiving mob, CustomJumpOverPit jumpOverPitConfig) {
        this.mob = mob;
        this.jumpOverPitConfig = jumpOverPitConfig;
    }

    public void enableJumpOver() {
        this.reachingByJumpOverEnabled = true;
        stopReset();
    }
    public void disableJumpOver() {
        this.reachingByJumpOverEnabled = false;
    }

    public void enableJumpOverWithSafetyCheck() {
        enableJumpOverWithSafetyCheck(false);
    }

    public void enableJumpOverWithSafetyCheck(final boolean shorteningMode) {
//        if (callSafetyCheck(shorteningMode)) {
//            enableJumpOver();
//        }
        if (preCheck()) {
            callSafetyCheck(shorteningMode);
        }
    }

//    private boolean safetyCheck(final boolean shorteningMode) {
//        final EntityLiving mob = this.mob;
//        if (mob == null) {
//            return false;
//        }
//        final EntityLivingBase target = this.mob.getAttackTarget();
//        if (target == null) {
//            return false;
//        }
//
//        // TODO здесь дальше по вызовам происходит построение Path
//        return JumpOverPitCheck.ballisticCheck(mob, target, this.jumpOverPitConfig, shorteningMode);
//    }

    private boolean preCheck() {
        final EntityLiving mob = this.mob;
        if (mob == null) {
            return false;
        }
//        final EntityLivingBase target = this.mob.getAttackTarget();
        this.target = this.mob.getAttackTarget();
        if (this.target == null) {
            return false;
        }

        return true;
    }

    private void callSafetyCheck(final boolean shorteningMode) {
        // TODO здесь дальше по вызовам происходит построение Path
        JumpOverPitCheck.ballisticCheck(this.mob, this.target, this.jumpOverPitConfig, path -> enableJumpOver(), shorteningMode);
    }

    @Override
    public boolean shouldExecute() {
        if (this.rEsEt) {
            return false;
        }

        if (!this.reachingByJumpOverEnabled) {
            return false;
        }

        this.target = this.mob.getAttackTarget();
        this.should = LawfulTarget.lawfulTarget(this.target);
        return this.should;
    }

    @Override
    public void startExecuting() {
        changeJumpOverPitState(true);
        stopReset();
    }

    private void changeJumpOverPitState(boolean state) {
        for (final EntityAITasks.EntityAITaskEntry entry : this.mob.tasks.taskEntries) {
//            if (entry.action instanceof LongLeapAI) {
            if (entry.action instanceof LongLeapAIMutex) {
                if (state) {
                    // TODO remove debug
//                    for (EntityPlayer player : this.mob.world.playerEntities) {
//                        player.sendMessage(new TextComponentString(JumpOverPitAI.class.getSimpleName() + ": start executing!"));
//                    }
//                    ((LongLeapAI) entry.action).startJumpOverPit();
                    ((LongLeapAIMutex) entry.action).startJumpOverPit();
                } else {
                    // TODO remove debug
//                    for (EntityPlayer player : this.mob.world.playerEntities) {
//                        player.sendMessage(new TextComponentString(JumpOverPitAI.class.getSimpleName() + ": reset task!"));
//                    }
//                    ((LongLeapAI) entry.action).stopJumpOverPit();
                    ((LongLeapAIMutex) entry.action).stopJumpOverPit();
                }
                break;
            }
        }
    }

    @Override
    public boolean shouldContinueExecuting() {
        if (this.rEsEt) {
            return false;
        }

        return this.should;
    }

    @Override
    public void resetTask() {
        changeJumpOverPitState(false);
        this.target = null;
    }

//    @Override
//    public void updateTask() {
//
//    }

    public static void enableJumpOverPitForMob(final EntityLiving mob) {
        enableJumpOverPitForMob(mob, false);
    }

    public static void enableJumpOverPitForMob(final EntityLiving mob, final boolean safetyCheck) {
        mob.getServer().addScheduledTask(() -> {

            if (!((ITargetAndReaching) mob).getReachingLauncher().isReachingAllowed()) {
                return;
            }
            for (final EntityAITasks.EntityAITaskEntry entry : mob.tasks.taskEntries) {
                if (entry.action instanceof JumpOverPitAI) { // Если этот метод вызван - значит, моб уже имеет эту ИИ задачу (назначено в конфиге, применено методом из 'Features')
                    if (safetyCheck) {
                        ((JumpOverPitAI) entry.action).enableJumpOverWithSafetyCheck();
                    } else {
                        ((JumpOverPitAI) entry.action).enableJumpOver();
                    }
                    return;
                }
            }

        });
    }

    public static void resetJumpOverPitForMob(final EntityLiving mob) {
        for (final EntityAITasks.EntityAITaskEntry entry : mob.tasks.taskEntries) {
            if (entry.action instanceof JumpOverPitAI) {
                ((JumpOverPitAI) entry.action).resetJumpOverPit();
                return;
            }
        }
    }

    public void resetJumpOverPit() {
        resetTask();
        markReset();
    }

    private void markReset() {
        this.rEsEt = true;
    }

    private void stopReset() {
        this.rEsEt = false;
    }
}
