package com.purplerupter.bacchanalianmobs.features.general.shortening;

import com.purplerupter.bacchanalianmobs.aiutils.target.LawfulTarget;
import com.purplerupter.bacchanalianmobs.etc.datastorage.features.CustomJumpOverPit;
import com.purplerupter.bacchanalianmobs.features.general.jumpoverpit.JumpOverPitAI;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.pathfinding.Path;
import net.minecraft.util.text.TextComponentString;

import javax.annotation.Nullable;

/**
 * Задача никак не связана с прыжками через яму - она нужна для сокращения пути.
 * Всё что делает - отдаёт команду вкл/выкл основной задаче JumpOverPit,
 * где есть уже готовый механизм для начала/прекращения прыжка.
 * Сам прыжок управляется ИИ задачей 'LongLeap'.
 */
public class JumpOverPitShortening extends EntityAIBase {

    public static final int TASK_PRIORITY = 1;

    private final EntityLiving entity;
    private final CustomJumpOverPit config;

//    private boolean shouldContinueCached = true;

    private final @Nullable JumpOverPitAI mainTask;

    public JumpOverPitShortening(final EntityLiving entity, final CustomJumpOverPit config) {
        this(entity, config, null);
    }

    public JumpOverPitShortening(final EntityLiving entity, final CustomJumpOverPit config, final JumpOverPitAI mainTask) {
        this.entity = entity;
        this.config = config;

        this.mainTask = mainTask;
    }

    @Override
    public boolean shouldExecute() {
        if (!lawfulTarget()) {
            return false;
        }

        final @Nullable Path currentPath = this.entity.getNavigator().getPath();

        if (currentPath == null || currentPath.isFinished()) {
            return false;
        }

        return tooLongPathLength(currentPath);
    }

    private boolean lawfulTarget() {
        return LawfulTarget.lawfulTarget(this.entity.getAttackTarget());
    }

    private boolean tooLongPathLength(final Path currentPath) {
        return currentPath.getCurrentPathLength() >= this.config.pathLengthThreshold;
    }

    @Override
    public void startExecuting() {
//        JumpOverPitAI.enableJumpOverPitForMob(this.entity);
        triggerJumpOverPit();
    }

    private void triggerJumpOverPit() {
        if (this.mainTask != null) {
            this.mainTask.enableJumpOverWithSafetyCheck(true);

        } else {
            JumpOverPitAI.enableJumpOverPitForMob(this.entity, true);
        }
    }

    @Override
    public boolean shouldContinueExecuting() {
        if (this.entity.ticksExisted % 10 == 0) {
            if (!lawfulTarget()) {
                return false;
            }

            final @Nullable Path currentPath = this.entity.getNavigator().getPath();
            if (currentPath == null || currentPath.isFinished()) {
                return false;
            }
        }

        return true;
    }
}