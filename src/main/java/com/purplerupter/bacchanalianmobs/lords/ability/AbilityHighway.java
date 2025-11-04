package com.purplerupter.bacchanalianmobs.lords.ability;

import com.purplerupter.bacchanalianmobs.etc.utils.object.BlockPosExact;
import com.purplerupter.bacchanalianmobs.lords.LordsMain;
import com.purplerupter.bacchanalianmobs.lords.ability.main.AbilityBase;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;

public class AbilityHighway extends AbilityBase {

    public static final String NORMAL_SPEED_ATTRIBUTES = LordsMain.LORD_NBT_PREFIX + "NormalSpeedAttributes";
    public static final String ATTRIBUTE_WALK = "Walk";
    public static final String ATTRIBUTE_FLIGHT = "Flight";

    public static final byte STAMPS_TICK_INTERVAL = 5;
//    public static final int STAMPS_MAX_COUNT = 5;
    public static final int STAMPS_MAX_COUNT = 3;
    private static final BlockPosExact[] PATH_STAMPS = new BlockPosExact[STAMPS_MAX_COUNT];
    private int currentStampIndex = 0;

    public static double deflectionAngleXZ = 0D;
    public static double deflectionAngleY = 0D;

    public boolean speedIncreasingMode = false;
    public static double increasePerOperation;
    public static double decreasePerOperation;
    public static double maxSpeedMultiplier;
    public double maxSpeedWalk;
    public double maxSpeedFlight;

    public static double nerfedNormalSpeedMultiplier;
    public double defaultSpeedWalk = Double.MIN_VALUE;
    public double defaultSpeedFlight = Double.MIN_VALUE;
    public double nerfedSpeedWalk = Double.MIN_VALUE;
    public double nerfedSpeedFlight = Double.MIN_VALUE;

    public AbilityHighway() {
        super(AbilityHighway.class);
    }

    public boolean applyAbility(EntityLiving mob, String targetPlayer) {
        if (!super.applyAbility(mob, targetPlayer)) {
            return false;
        }

        deflectionAngleXZ = this.abilityConfig.get("Deflection angle XZ").getAsDouble();
        deflectionAngleY = this.abilityConfig.get("Deflection angle Y").getAsDouble();

        increasePerOperation = this.abilityConfig.get("Increase per operation").getAsDouble();
        decreasePerOperation = this.abilityConfig.get("Decrease per operation").getAsDouble();
        maxSpeedMultiplier = this.abilityConfig.get("Max speed multiplier").getAsDouble();
        nerfedNormalSpeedMultiplier = this.abilityConfig.get("Nerfed normal speed multiplier").getAsDouble();

        // TODO getAttributeValue() or getBaseValue() ???
        if (this.entity.getEntityData().hasKey(NORMAL_SPEED_ATTRIBUTES)) {

            if (this.entity.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED) != null &&
                    this.entity.getEntityData().getCompoundTag(NORMAL_SPEED_ATTRIBUTES).hasKey(ATTRIBUTE_WALK)) {
                this.defaultSpeedWalk = this.entity.getEntityData().getCompoundTag(NORMAL_SPEED_ATTRIBUTES).getDouble(ATTRIBUTE_WALK);
            }
            if (this.entity.getEntityAttribute(SharedMonsterAttributes.FLYING_SPEED) != null &&
                    this.entity.getEntityData().getCompoundTag(NORMAL_SPEED_ATTRIBUTES).hasKey(ATTRIBUTE_FLIGHT)) {
                this.defaultSpeedFlight = this.entity.getEntityData().getCompoundTag(NORMAL_SPEED_ATTRIBUTES).getDouble(ATTRIBUTE_FLIGHT);
            }

        } else {

            if (this.entity.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED) != null) {
                this.defaultSpeedWalk = this.entity.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).getBaseValue(); // ???
//            this.defaultSpeedWalk = this.entity.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).getAttributeValue();
            }
            if (this.entity.getEntityAttribute(SharedMonsterAttributes.FLYING_SPEED) != null) {
                this.defaultSpeedFlight = this.entity.getEntityAttribute(SharedMonsterAttributes.FLYING_SPEED).getBaseValue(); // ???
//            this.defaultSpeedFlight = this.entity.getEntityAttribute(SharedMonsterAttributes.FLYING_SPEED).getAttributeValue();
            }
        }
        if (this.defaultSpeedWalk != Double.MIN_VALUE) {
            this.maxSpeedWalk = this.defaultSpeedWalk * maxSpeedMultiplier;
        }
        if (this.defaultSpeedFlight != Double.MIN_VALUE) {
            this.maxSpeedFlight = this.defaultSpeedFlight * maxSpeedMultiplier;
        }
        safeDefaultValues();
        nerfNormalWalkSpeed(this.entity.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED));
        nerfNormalFlightSpeed(this.entity.getEntityAttribute(SharedMonsterAttributes.FLYING_SPEED));

        return true;
    }

    @Override
    public void onUpdate() {
        if (this.entity.ticksExisted % STAMPS_TICK_INTERVAL == 0) {
            updatePathStamps();
//            processStamps();
            this.speedIncreasingMode = isMovingStraight();

            if (this.speedIncreasingMode) {
//                if (debug) { System.out.println("Increase!"); }
                increaseSpeed();
            } else {
//                if (debug) { System.out.println("Decrease!"); }
                decreaseSpeed();
            }
        }
    }

    @Override
    public void onAttackVictim(LivingAttackEvent event) {

    }

    @Override
    public void onAttackAttacker(LivingAttackEvent event) {

    }

    @Override
    public void onHurtVictim(LivingHurtEvent event) {

    }

    @Override
    public void onHurtAttacker(LivingHurtEvent event) {

    }

    @Override
    public void onDeath(LivingDeathEvent event) {

    }

    @Override
    public void onProjectileHit(LivingHurtEvent event) {

    }

    private void updatePathStamps() {
        if (this.currentStampIndex < STAMPS_MAX_COUNT) {
            setStamp();
            this.currentStampIndex++;
        } else {
            this.currentStampIndex = 0;
            setStamp();
        }
    }

    private void setStamp() {
        PATH_STAMPS[this.currentStampIndex] = new BlockPosExact(this.entity);
    }

//    private void processStamps() {
//        boolean XZExceeds = false;
//        boolean YExceeds = false;
//
//        // Проверяем, что все слепки существуют
//        for (int i = 0; i < STAMPS_MAX_COUNT; i++) {
//            if (PATH_STAMPS[i] == null) {
//                return;
//            }
//        }
//
//        // Проходим по всем слепкам и вычисляем отклонения
//        for (int i = 0; i < STAMPS_MAX_COUNT - 1; i++) {
//            BlockPosExact stamp1 = PATH_STAMPS[i];
//            BlockPosExact stamp2 = PATH_STAMPS[i + 1];
//
//            // Отклонение по оси XZ (горизонтальная плоскость)
//            double deltaX = stamp2.getPosX() - stamp1.getPosX();
//            double deltaZ = stamp2.getPosZ() - stamp1.getPosZ();
//            double XZDeviation = Math.sqrt(deltaX * deltaX + deltaZ * deltaZ);
//            if (XZDeviation > maxDifferenceXZ) {
//                XZExceeds = true;
//                break;
//            }
//
//            // TODO Может ли подсчёт отклонения по Y заваливать весь процесс в некоторых особых случаях передвижения моба?
//            // Отклонение по оси Y (вертикальная плоскость)
//            double deltaY = Math.abs(stamp2.getPosY() - stamp1.getPosY());
//            if (deltaY > maxDifferenceY) {
//                YExceeds = true;
//                break;
//            }
//        }
//
//        if (XZExceeds || YExceeds) {
//            this.speedIncreasingMode = false;
//        } else {
//            this.speedIncreasingMode = true;
//        }
//    }

    private boolean isMovingStraight() {
        return isMovingStraightXZ() && isMovingStraightY();
    }

    private boolean isMovingStraightXZ() {
        if (PATH_STAMPS[0] == null || PATH_STAMPS[1] == null || PATH_STAMPS[2] == null) {
//            if (debug) { System.out.println("Some of Path Stamps entries are empty"); }
            return false;
        }

        BlockPosExact p1 = PATH_STAMPS[0];
        BlockPosExact p2 = PATH_STAMPS[1];
        BlockPosExact p3 = PATH_STAMPS[2];

        double dx1 = p2.getPosX() - p1.getPosX();
        double dz1 = p2.getPosZ() - p1.getPosZ();
        double dx2 = p3.getPosX() - p2.getPosX();
        double dz2 = p3.getPosZ() - p2.getPosZ();

        double dot = dx1 * dx2 + dz1 * dz2;
        double len1 = Math.sqrt(dx1 * dx1 + dz1 * dz1);
        double len2 = Math.sqrt(dx2 * dx2 + dz2 * dz2);

        if (len1 == 0 || len2 == 0) {
//            if (debug) { System.out.println("No movement"); }
            return false; // Нет движения
        }

        double cosTheta = dot / (len1 * len2);
        double angle = Math.toDegrees(Math.acos(cosTheta));

//        if (debug) { System.out.println("The angle is: " + angle); }

//        return angle < deflectionAngleXZ; // Порог угла (можно настроить)
        return angle < deflectionAngleXZ || angle > 180 - deflectionAngleXZ; // Порог угла (можно настроить)
    }

    private boolean isMovingStraightY() {
        if (PATH_STAMPS[0] == null || PATH_STAMPS[1] == null || PATH_STAMPS[2] == null) {
//            if (debug) { System.out.println("Some of Path Stamps entries are empty"); }
            return false;
        }

        BlockPosExact p1 = PATH_STAMPS[0];
        BlockPosExact p2 = PATH_STAMPS[1];
        BlockPosExact p3 = PATH_STAMPS[2];

        double dy1 = p2.getPosY() - p1.getPosY();
        double dy2 = p3.getPosY() - p2.getPosY();

        double dot = dy1 * dy2;
        double len1 = Math.abs(dy1);
        double len2 = Math.abs(dy2);

        if (len1 == 0 || len2 == 0) {
            // No problem for no movement at Y-axis
            return true;
        }

        double cosTheta = dot / (len1 * len2);
        double angle = Math.toDegrees(Math.acos(cosTheta));

//        if (debug) { System.out.println("The angle is: " + angle); }

//        return angle < deflectionAngleY; // Порог угла для вертикального отклонения
        return angle < deflectionAngleY || angle > 180 - deflectionAngleY; // Порог угла для вертикального отклонения
    }


    private void increaseSpeed() {
        speedUpWalk(this.entity.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED));
        speedUpFlight(this.entity.getEntityAttribute(SharedMonsterAttributes.FLYING_SPEED));
    }

    private void decreaseSpeed() {
        slowDownWalk(this.entity.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED));
        slowDownFlight(this.entity.getEntityAttribute(SharedMonsterAttributes.FLYING_SPEED));
    }

    private void speedUpWalk(IAttributeInstance attribute) {
        if (attribute == null) {
//            if (debug) { System.out.println("No"); }
            return;
        }
        if (attribute.getBaseValue() >= this.maxSpeedWalk) {
//            if (debug) { System.out.println("No"); }
            return;
        }
        double baseValue = attribute.getBaseValue();
        baseValue *= increasePerOperation;
        baseValue = Math.min(baseValue, this.maxSpeedWalk);
        attribute.setBaseValue(baseValue);
    }

    private void speedUpFlight(IAttributeInstance attribute) {
        if (attribute == null) {
//            if (debug) { System.out.println("No"); }
            return;
        }
        if (attribute.getBaseValue() >= this.maxSpeedFlight) {
//            if (debug) { System.out.println("No"); }
            return;
        }
        double baseValue = attribute.getBaseValue();
        baseValue *= increasePerOperation;
        baseValue = Math.min(baseValue, this.maxSpeedFlight);
        attribute.setBaseValue(baseValue);
    }

    private void slowDownWalk(IAttributeInstance attribute) {
        if (attribute == null) {
            return;
        }
        if (attribute.getBaseValue() <= this.nerfedSpeedWalk) {
            return;
        }
        double baseValue = attribute.getBaseValue();
        baseValue *= decreasePerOperation;
        baseValue = Math.max(baseValue, this.nerfedSpeedWalk);
        attribute.setBaseValue(baseValue);
    }

    private void slowDownFlight(IAttributeInstance attribute) {
        if (attribute == null) {
            return;
        }
        if (attribute.getBaseValue() <= this.nerfedSpeedFlight) {
            return;
        }
        double baseValue = attribute.getBaseValue();
        baseValue *= decreasePerOperation;
        baseValue = Math.max(baseValue, nerfedSpeedFlight);
        attribute.setBaseValue(baseValue);
    }

    private void safeDefaultValues() {
        if (!this.entity.getEntityData().hasKey(NORMAL_SPEED_ATTRIBUTES)) {
            NBTTagCompound defaultSpeedTag = new NBTTagCompound();
            if (this.entity.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED) != null) {
                defaultSpeedTag.setDouble(
                        ATTRIBUTE_WALK,
                        this.entity.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).getBaseValue()
                );
            }
            if (this.entity.getEntityAttribute(SharedMonsterAttributes.FLYING_SPEED) != null) {
                defaultSpeedTag.setDouble(
                        ATTRIBUTE_FLIGHT,
                        this.entity.getEntityAttribute(SharedMonsterAttributes.FLYING_SPEED).getBaseValue()
                );
            }
            this.entity.getEntityData().setTag(NORMAL_SPEED_ATTRIBUTES, defaultSpeedTag);
        }
    }

    private void nerfNormalWalkSpeed(IAttributeInstance attribute) {
        if (attribute == null) {
            return;
        }
        double baseValue = this.defaultSpeedWalk;
        if (baseValue == Double.MIN_VALUE) {
            return;
        }
        if (debug) { System.out.println("Default baseValue for this attribute: " + baseValue); }
        baseValue *= nerfedNormalSpeedMultiplier;
        if (debug) { System.out.println("Nerfed baseValue for this attribute: " + baseValue); }
        this.nerfedSpeedWalk = baseValue;
        attribute.setBaseValue(baseValue);
    }

    private void nerfNormalFlightSpeed(IAttributeInstance attribute) {
        if (attribute == null) {
            return;
        }
        double baseValue = this.defaultSpeedFlight;
        if (baseValue == Double.MIN_VALUE) {
            return;
        }
        if (debug) { System.out.println("Default baseValue for this attribute: " + baseValue); }
        baseValue *= nerfedNormalSpeedMultiplier;
        if (debug) { System.out.println("Nerfed baseValue for this attribute: " + baseValue); }
        this.nerfedSpeedFlight = baseValue;
        attribute.setBaseValue(baseValue);
    }
}
