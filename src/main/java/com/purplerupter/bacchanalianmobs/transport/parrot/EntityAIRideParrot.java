package com.purplerupter.bacchanalianmobs.transport.parrot;

import com.purplerupter.bacchanalianmobs.etc.CommonConfig;
import com.purplerupter.bacchanalianmobs.aaalib.debug.Crash;
import com.purplerupter.bacchanalianmobs.reaching.main.EnumReachTargetAI;
import com.purplerupter.bacchanalianmobs.reaching.main.IReachingMethod;
import com.purplerupter.bacchanalianmobs.targetselection.ITargetAndReaching;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAITasks;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;

import javax.annotation.Nullable;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;

// Эта ИИ задача вызывает транспортного попугая (кастомный entity, наследуемый от ванильного попугая)
public class EntityAIRideParrot extends EntityAIBase implements IReachingMethod {

    private final EntityLiving mob;
    private @Nullable EntityTransportParrot transportParrot;
    private EntityPlayer target;
    private int wait = 0; // ticks

    private boolean state = false;

    public boolean forceToFlight;
    public float flightSpeed;

    private int flyingTicksCounter;
    private int flyingTicksMax = 100;

    private boolean cancel = false;

    private short farDistance = 32;

    public EntityAIRideParrot(EntityLiving mob, boolean forceToFLight, float flightSpeed) {
//        if (debug) { System.out.println("CallParrot called. The passenger mob is: " + mob); }
        this.mob = mob;
        this.target = (EntityPlayer) mob.getAttackTarget();
        this.forceToFlight = forceToFLight;
        this.flightSpeed = flightSpeed;

        this.flyingTicksCounter = 0;
        this.wait = 0;

//        this.setMutexBits(5); // TODO mutex!
    }

    @Override
    public boolean shouldExecute() {
        if (this.forceToFlight) {
//            if (debug) { System.out.println("Entity is forced to flight. Call transport parrot anyway."); }
            return true;
        }

        if (this.state) {
            return true;
        }

        return false;
    }

    // TODO а что если игрок летает?
//    private boolean isFlying(EntityPlayer target) {
//        if (target.capabilities.isFlying) {
////            if (debug) { System.out.println("The mob's target, player " + target + " flying!"); }
//            return true;
//        }
//
//        return false;
//    }

    public static void enableFlight(final EntityLiving mob) {
        changeTaskState(mob, true);
    }

    public static void disableFlight(final EntityLiving mob) {
        changeTaskState(mob, false);
    }

    private static void changeTaskState(final EntityLiving mob, final boolean state) {
        mob.getServer().addScheduledTask(() -> {

            if (!((ITargetAndReaching) mob).getReachingLauncher().isReachingAllowed()) {
                return;
            }
            for (final EntityAITasks.EntityAITaskEntry entry : mob.tasks.taskEntries) {
                if (entry.action instanceof EntityAIRideParrot) {
                    ((EntityAIRideParrot) entry.action).state = state;
                    return;
                }
            }
            if (debug) { System.err.println("Unable to change " + EntityAIRideParrot.class.getSimpleName() + " task state!"); }
            Crash.crashGameIfAllowed();

        });
    }

    @Override
    public void startExecuting() {
        if (this.transportParrot != null) {
//            this.transportParrot.attackEntityFrom(DamageSource.OUT_OF_WORLD, Float.MAX_VALUE);
            this.transportParrot.updatePassenger(); // Рассчитываю так: Если у попугая нет пассажиров, должен начаться обратный отсчёт, и дальше - смерть.
        }

        spawnAndRideParrot();

        this.wait = 0;
    }

    private void spawnAndRideParrot() {
        this.transportParrot = new EntityTransportParrot(this.mob.world, this.flightSpeed);
        this.transportParrot.setLocationAndAngles(this.mob.posX, this.mob.posY, this.mob.posZ, this.mob.rotationYaw, this.mob.rotationPitch);
        this.transportParrot.setStartPos(this.mob);
        this.mob.world.spawnEntity(this.transportParrot);
//        this.mob.startRiding(parrot);
        this.mob.startRiding(this.transportParrot, true);
    }

    @Override
    public void updateTask() {
        return;
    }

    @Override
    public void resetTask() {
        this.cancel = true;
    }

    @Override
    public EnumReachTargetAI getVariant() {
        return EnumReachTargetAI.TRANSPORT_FLIGHT;
    }

    @Override
    public void stopAdvancedReaching() {
        // TODO Верный код? (Сомневаюсь, что вся эта ИИ задача правильная...)
        this.cancel = true;
    }

//    private boolean tooFar() {
//        if (this.mob.getAttackTarget() == null) {
//            if (debug) { System.out.println("Mob attack target is null"); }
//            return false;
//        }
//
//        double distanceToTarget = this.mob.getDistanceSq(this.mob.getAttackTarget());
//        if (distanceToTarget > farDistance * farDistance) {
//            if (debug) { System.out.println("The distance to target is: " + distanceToTarget); }
//            if (debug) { System.out.println("The far distance is: " + farDistance + " (or square: " + farDistance * farDistance + ")"); }
//            return true;
//        }
//
//        if (debug) { System.out.println("Attack target is not too far"); }
//        return false;
//    }

}