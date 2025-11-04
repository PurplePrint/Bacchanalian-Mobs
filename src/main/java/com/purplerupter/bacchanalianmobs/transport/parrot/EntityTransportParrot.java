package com.purplerupter.bacchanalianmobs.transport.parrot;

//import com.purplerupter.bacchanalianmobs.transport.parrot.LaunchBoostAI;

import com.purplerupter.bacchanalianmobs.aiutils.target.LawfulTarget;
import com.purplerupter.bacchanalianmobs.pathfinding.old.better.base.FixedPathNavigateFlying;
import com.purplerupter.bacchanalianmobs.transport.config.TransportConfig;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.passive.EntityParrot;
import net.minecraft.pathfinding.PathNavigate;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.List;

import static com.purplerupter.bacchanalianmobs.etc.utils.entity.GetAttackReach.getAttackReach;

public class EntityTransportParrot extends EntityParrot {

    public static final int MINIMUM_DISTANCE_TO_DISMOUNT = 2; // TODO from config

    public final FixedPathNavigateFlying actualNavigator;

    private EntityLiving passenger;
    private EntityLivingBase target;

    public static final int intervalToMove = 5;
    public static final double DISTANCE_TO_TARGET_TOLERANCE_SQ = 4.5 * 4.5;

    private int idleTime;
    private int noPassengerTime;
    private float speed;
//    private boolean boostCompleted = false; // Флаг для проверки, завершился ли взлёт
//    private byte boostDifference; // Разница между изначальной высотой моба и высотой после буста. Нужна чтобы стремиться не к "ногам" игрока, а к такой же высоте относительно игрока

    private int startPosX;
    private int startPosY;
    private int startPosZ;

    public EntityTransportParrot(final World worldIn) {
        this(worldIn, TransportConfig.defaultFlightSpeed());
    }

    public EntityTransportParrot(final World worldIn, final float speed) {
        super(worldIn);
        this.speed = speed;

//        if (debug) { System.out.println("EntityTransportParrot called"); }
        this.idleTime = 0;
        this.noPassengerTime = 0;
        this.experienceValue = 0;
        this.tasks.taskEntries.clear();
        this.targetTasks.taskEntries.clear();

//        this.actualNavigator = (FixedPathNavigateFlying) createNavigator(worldIn);
        this.actualNavigator = (FixedPathNavigateFlying) this.navigator; // TODO field or method?

//        this.setNoGravity(true);

        // Добавление базовых задач
        this.tasks.addTask(9, new EntityAILookIdle(this));

        // Задача LaunchBoostAI будет добавлена позже, когда пассажир будет найден
    }

//    public void setBoostDifference(byte amount) {
//        this.boostDifference = amount;
//        if (debug) { System.out.println("The boost difference is: " + this.boostDifference); }
//    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(64.0D);
        this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(speed);
        this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(10.0D);
    }

    @Override
    public void onLivingUpdate() {
//        super.onLivingUpdate(); // TODO ???

        // Проверяем наличие пассажиров и обновляем переменную passenger
        if (this.passenger == null || !this.passenger.isEntityAlive()) {
            updatePassenger();
        }

        if (this.passenger == null || !this.passenger.isEntityAlive()) {
            this.noPassengerTime++;
//            if (this.noPassengerTime >= 60) {
            if (this.noPassengerTime >= 20) {
                killParrot();
            }
            return;

        } else {
            this.noPassengerTime = 0;
        }

        // Если взлёт ещё не завершён и пассажир есть, запускаем LaunchBoostAI
//        if (!boostCompleted && this.passenger != null) {
//            this.tasks.addTask(1, new LaunchBoostAI(this, this.passenger, this.speed));
//            boostCompleted = true; // Отмечаем, что задача по взлёту запущена
//        }

//        if (this.passenger == null || !this.passenger.isEntityAlive()
//                || this.passenger.getAttackTarget() == null || !this.passenger.getAttackTarget().isEntityAlive()) {
////            if (debug) { System.out.println("This transport parrot is idle. Waiting..."); }
//            this.idleTime++;
//
//            if (this.idleTime > 500) {
////                if (debug) { System.out.println("Kill this parrot"); }
//                if (this.passenger != null && this.passenger.isEntityAlive()) {
//                    this.dismountEntity(this.passenger);
//                }
////                this.attackEntityFrom(DamageSource.OUT_OF_WORLD, Float.MAX_VALUE); // TODO такой скорый вызов атаки - может быть, это он создаёт проблемы?
//            }
//        } else {
//            this.idleTime = 0;
//        }

        if (this.passenger != null) {
            final EntityLivingBase target = this.passenger.getAttackTarget();
            if (target != null) {

                if (shouldDismount(this.passenger)) {
//                    if (debug) { System.out.println("Close enough! Time to dismount!"); }
                    dismountPassenger();
//                    this.attackEntityFrom(DamageSource.OUT_OF_WORLD, Float.MAX_VALUE); // TODO такой скорый вызов атаки - может быть, это он создаёт проблемы?
                    updatePassenger();

                    super.onLivingUpdate();
                    return;
                }

                if (!LawfulTarget.lawfulTarget(target, true)) {
                    return;
                }
                this.target = target;

                // Навигация к цели
//                    this.getNavigator().tryMoveToXYZ(target.posX, target.posY, target.posZ, 1);
                tickToMoveOrWait(this.target);
            }
        }

        super.onLivingUpdate();
    }

    public void setStartPos(final EntityLiving rider) {
        this.setStartPos(
                (int) rider.posX,
                (int) rider.posY,
                (int) rider.posZ
        );
    }

    public void setStartPos(final int x, final int y, final int z) {
        this.startPosX = x;
        this.startPosY = y;
        this.startPosZ = z;
    }

    public void updatePassenger() {
        final List<Entity> passengers = this.getPassengers();
        if (!passengers.isEmpty() && passengers.get(0) instanceof EntityLiving) {
            this.passenger = (EntityLiving) passengers.get(0);
        }
    }

    private void dismountPassenger() {
        this.passenger.dismountRidingEntity();
        this.passenger = null;
    }

    private void killParrot() {
        this.attackEntityFrom(DamageSource.OUT_OF_WORLD, Float.MAX_VALUE);
    }

    public void increaseIdleTime() {
        this.idleTime++;
    }

    private void tickToMoveOrWait(final EntityLivingBase target) {
        // Костыль. По какой-то причине, с вызовом tryMoveTo() только по нужде, попугай перестаёт двигаться.
        // Здесь используется кастомный навигатор, и tryMoveToXYZ() переопределён, чтобы не перестраивать уже подходящий путь
        if (true) {
            tryMoveTo(target);
            return;
        }

//        if (this.ticksExisted % intervalToMove == 0) {
//            System.out.println("1");
//            if (LawfulTarget.lawfulTarget(target, true)) {
//                System.out.println("2");
//
//                boolean needNewPath = false;
//
//                if (this.getNavigator().noPath()) {
//                    System.out.println("3");
//                    needNewPath = true;
//                }
//
//                if (!needNewPath) {
//                    System.out.println("4");
//                    if (this.getNavigator().currentPath != null) {
//                        final PathPoint finishPoint = this.getNavigator().currentPath.getFinalPathPoint();
//                        if (finishPoint != null) {
//                            System.out.println("5");
//
//                            if (target.getDistanceSq(finishPoint.x, finishPoint.y, finishPoint.z) > DISTANCE_TO_TARGET_TOLERANCE_SQ) {
//                                System.out.println("6");
//                                needNewPath = true;
//                            }
//
//                        } else { needNewPath = true; }
//                    } else { needNewPath = true; }
//                }
//
//                if (needNewPath) {
//                    System.out.println("7");
//                    tryMoveTo(target);
//                }
//
//            }
//        }
    }

    private void tryMoveTo(final EntityLivingBase target) {
        this.getActualNavigator().updateAttackTarget(target);

//        if (debug) { System.out.println("tryMoveToXYZ: " + target.posX + ", " + target.posY + ", " + target.posZ); }
        this.getActualNavigator().tryMoveToXYZ(target.posX, target.posY, target.posZ, 3);

//        // TODO remove debug
//        System.out.println("Current path: " + this.getActualNavigator().currentPath);
//        if (this.getActualNavigator().currentPath != null) {
//            System.out.println("Length: " + this.getActualNavigator().currentPath.getCurrentPathLength());
//            System.out.println("Finish point: " + this.getActualNavigator().currentPath.getFinalPathPoint());
//        }
    }

    private boolean shouldDismount(final EntityLiving mob) {
        if (closeToStartPoint()) {
            return false;
        }

        final @Nullable EntityLivingBase target = mob.getAttackTarget();
        if (target != null && target.isEntityAlive()
                && mob.getDistanceSq(target.posX, target.posY, target.posZ) <= (getAttackReach(mob) * getAttackReach(mob))) {
            return this.world.getBlockState(this.getPosition().down()).getMaterial().isSolid(); }

        return false;
    }

    private boolean closeToStartPoint() {
        return validDistance(this.posX, this.startPosX) && validDistance(this.posZ, this.startPosZ);
    }

    private static boolean validDistance(final double a, final int b) {
        return (int) Math.abs(a) - Math.abs(b) < MINIMUM_DISTANCE_TO_DISMOUNT;
    }

    // No loot for transport mobs
    @Override
    protected void dropFewItems(boolean wasRecentlyHit, int lootingModifier) {

    }

    @Override
    protected ResourceLocation getLootTable() {
        return null;
    }

    @Override
    protected PathNavigate createNavigator(World worldIn) {
//        PathNavigateFlying nav = new FixedPathNavigateFlying(this, worldIn);
        FixedPathNavigateFlying nav = new FixedPathNavigateFlying(this, worldIn);
        nav.setCanFloat(true);
//        nav.setCanFloat(false);

//        if (this.actualNavigator == null) {
//            this.actualNavigator = nav;
//        }

        return nav;
    }

    public FixedPathNavigateFlying getActualNavigator() {
//        if (this.actualNavigator == null) {
//            this.actualNavigator = (FixedPathNavigateFlying) this.getNavigator();
//        }
        return this.actualNavigator;
    }

}