package com.purplerupter.bacchanalianmobs.features.general.shortleap;

import com.purplerupter.bacchanalianmobs.MutexConstants;
import com.purplerupter.bacchanalianmobs.reaching.main.EnumReachTargetAI;
import com.purplerupter.bacchanalianmobs.reaching.main.IReachingMethod;
import com.purplerupter.bacchanalianmobs.targetselection.ITargetAndReaching;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAITasks;
import net.minecraft.pathfinding.Path;
import net.minecraft.pathfinding.PathNavigateGround;
import net.minecraft.server.MinecraftServer;

import javax.annotation.Nullable;
import java.util.Random;

import static com.purplerupter.bacchanalianmobs.aiutils.target.LawfulTarget.lawfulTarget;

public class ShortLeapAI extends EntityAIBase implements IReachingMethod {
//    public static final int TASK_PRIORITY = 4;
//    public static final int TASK_PRIORITY = 0;
    public static final int TASK_PRIORITY = 1;

    private final EntityLiving mob;
    private EntityLivingBase target;
    private final Random random;

    public int minimumInterval;
    public int maximumInterval;
    public byte chancePerSecond;
    public double minimumDistanceToTarget;

    public double leapDistance;

    private boolean shouldContinueCached = false;
    private int timer = 0;

    private boolean forceToLeap = false;
    private boolean restricted = false;

    private boolean reachingDisabledOnTargetChange = false;

    public ShortLeapAI(
            final EntityLiving mob, final short minimumInterval, final short maximumInterval,
            final byte chancePerSecond, final double minimumDistanceToTarget, final double leapDistance
    ) {
        this.mob = mob;
        this.random = mob.getRNG();

        this.minimumInterval = minimumInterval * 20;
        this.maximumInterval = maximumInterval * 20;
        this.chancePerSecond = chancePerSecond;
        this.minimumDistanceToTarget = minimumDistanceToTarget;

        this.leapDistance = leapDistance;

        this.setMutexBits(MutexConstants.LEAP_ANY_TYPE);
    }

    @Override
    public boolean shouldExecute() {
        if (this.reachingDisabledOnTargetChange) {
            return false;
        }

        if (this.forceToLeap) {
            return true;
        }
        if (this.restricted) {
            return false;
        }

        if (this.mob.getNavigator() == null || !(this.mob.getNavigator() instanceof PathNavigateGround)) {
            return false;
        }

        return condition();
    }

    private boolean condition() {
        if (this.reachingDisabledOnTargetChange) {
            return false;
        }

        if (this.forceToLeap) {
            return true;
        }
        if (this.restricted) {
            return false;
        }

        if (this.mob.getNavigator() != null) {
            if (this.mob.getNavigator().noPath()) {
                return false;
            }

            final @Nullable EntityLivingBase attackTarget = this.mob.getAttackTarget();
            final @Nullable Path currentPath = this.mob.getNavigator().getPath();
            /*
            У моба есть цель для атаки, но она недостижима.
             */
            if (attackTarget != null && (currentPath == null || currentPath.isFinished())) {
                return false;
            }
        }

        if (!lawfulTarget(this.mob.getAttackTarget())) {
            return false;
        }

        return true;
    }

    @Override
    public boolean shouldContinueExecuting() {
        if (this.reachingDisabledOnTargetChange) {
            return false;
        }

        if (this.mob.ticksExisted % 20 == 0) {
            this.shouldContinueCached = condition();
        }

        return this.shouldContinueCached;
    }

    @Override
    public void startExecuting() {
        this.shouldContinueCached = true;
        this.target = this.mob.getAttackTarget();
    }

    @Override
    public void updateTask() {
        if (this.forceToLeap) {
            resetTimer();
            if (this.restricted) {
                resetShouldContinueCached(); // Подстраховка, чтобы эта ИИ задача выполнялась только при ручном разрешении, и ни тиком больше
            }
//            leap();
            leapWithSimpleCheck();
            return;
        }

        this.timer++;
        if (this.timer < this.minimumInterval) {
            return;
        }

        if (this.timer >= this.maximumInterval) {
            resetTimer();
            leapWithCheck();
            return;
        }

        if (this.timer % 20 == 0) {
            byte randomNumber = (byte) this.random.nextInt(100);
            if (randomNumber <= this.chancePerSecond) {
                resetTimer();
                leapWithCheck();
                return;
            }
        }
    }

    private void leapWithCheck() {
        this.target = this.mob.getAttackTarget();
        if (this.target == null || !this.target.isEntityAlive()) {
            return;
        }

        if (!this.leapCondition()) {
            return;
        }

        leap();
    }

    private void leapWithSimpleCheck() {
        if (this.target == null || !this.target.isEntityAlive()) {
            return;
        }

        leap();
    }

    private void leap() {
        // Вектор направления к цели
        final double dx = this.target.posX - this.mob.posX;
        final double dz = this.target.posZ - this.mob.posZ;

        // Нормализация
        final double horizontalDistance = Math.sqrt(dx * dx + dz * dz);
        if (horizontalDistance < 0.0001) {
            return; // Моб и цель почти в одной точке
        }

        final double normX = dx / horizontalDistance;
        final double normZ = dz / horizontalDistance;

        // Применение фиксированной длины рывка
        double leapX = normX * getLeapDistance();
        double leapZ = normZ * getLeapDistance();


        double motionY = 0.42D; // стандартная сила прыжка (можно уменьшить или увеличить)
//        double nerfY = 0.6D;
//        double motionY = 0.42D * ((Math.abs(motionX) + Math.abs(motionZ)) / 2D) * nerfY;

        // Применяем рывок
        this.mob.motionX = leapX;
        this.mob.motionY = motionY;
        this.mob.motionZ = leapZ;
        this.mob.velocityChanged = true;

        if (this.forceToLeap) {
            stopForceLeaping();
        }

//        // TODO remove debug
//        for (EntityPlayer player : this.mob.world.playerEntities) {
//            player.sendMessage(new TextComponentString(this.getClass().getSimpleName()));
//        }
    }

    private double getLeapDistance() {
        return this.leapDistance / 3;
    }

    private boolean leapCondition() {
        return this.mob.canEntityBeSeen(this.target)
                && !this.mob.isAirBorne
                && this.mob.getDistanceSq(this.target) >= this.minimumDistanceToTarget * this.minimumDistanceToTarget;
    }

    private void resetTimer() {
        this.timer = 0;
    }

    @Override
    public void resetTask() {
        this.shouldContinueCached = false;
        resetTimer();
        stopForceLeaping();
//        this.reachingDisabledOnTargetChange = false; // TODO нужно ли?
    }

    public static void startLeap(final EntityLiving mob) {
        startLeap(mob, mob.getServer());
    }

    public static void startLeap(final EntityLiving mob, final MinecraftServer server) {
        server.addScheduledTask(() -> {

            if (!((ITargetAndReaching) mob).getReachingLauncher().isReachingAllowed()) {
                return;
            }
            for (final EntityAITasks.EntityAITaskEntry entry : mob.tasks.taskEntries) {
                if (entry.action instanceof ShortLeapAI) {
                    ((ShortLeapAI) entry.action).startLeap();
                    return;
                }
            }

        });
    }

    public void startLeap() {
        this.forceToLeap = true;
        this.shouldContinueCached = true;
        this.reachingDisabledOnTargetChange = false;
    }

    public void stopForceLeaping() {
        this.forceToLeap = false;
    }

    public void markAsRestricted() {
        this.restricted = true;
    }

    private void resetShouldContinueCached() {
        this.shouldContinueCached = false;
    }

    @Override
    public EnumReachTargetAI getVariant() {
        return EnumReachTargetAI.SHORT_LEAP;
    }

    @Override
    public void stopAdvancedReaching() {
        this.reachingDisabledOnTargetChange = true;
    }
}