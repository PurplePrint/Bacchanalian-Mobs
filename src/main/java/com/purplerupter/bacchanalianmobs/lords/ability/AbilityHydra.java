package com.purplerupter.bacchanalianmobs.lords.ability;

import com.purplerupter.bacchanalianmobs.etc.utils.object.EntityKeyLong;
import com.purplerupter.bacchanalianmobs.lords.LordsMain;
import com.purplerupter.bacchanalianmobs.lords.ability.main.AbilityBase;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

import java.util.ArrayList;
import java.util.List;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;

public class AbilityHydra extends AbilityBase {

    public static final String HYDRA_HOST_NBT_TAG = LordsMain.LORD_NBT_PREFIX + "ThisIsHydraClone";
//    public static final String ALREADY_SPAWNED_CLONES_NBT_TAG = LordsMain.LORD_DATA_NBT_TAG + "AlreadySpawnedClones";
    public static final String ALREADY_SPAWNED_CLONES_NBT_TAG = LordsMain.LORD_NBT_PREFIX + "AlreadySpawnedClones";

    private static final byte defaultAmount = 10;
    private byte healthPercentLeftUntilNextSpawn = defaultAmount;

    private float mobHealthFull = Float.MIN_VALUE;

    private final List<EntityLiving> hydraClones = new ArrayList<>();
    private byte spawnedMobs = 0;

    public boolean isClone = false;

    public AbilityHydra() {
        super(AbilityHydra.class);
    }

    @Override
    public boolean applyAbility(EntityLiving mob, String targetPlayer) {
        if (!super.applyAbility(mob, targetPlayer)) {
            return false;
        }

        this.healthPercentLeftUntilNextSpawn = this.abilityConfig.get("Percent HP left until next spawn").getAsByte();
        if (this.healthPercentLeftUntilNextSpawn > 100) {
            this.healthPercentLeftUntilNextSpawn = (byte) 100;
        }

        return true;
    }

    @Override
    public void onUpdate() {

    }

    @Override
    public void onAttackVictim(LivingAttackEvent event) {

    }

    @Override
    public void onAttackAttacker(LivingAttackEvent event) {

    }

    @Override
    public void onHurtVictim(LivingHurtEvent event) {
        if (event.getAmount() < 0.05F) {
            if (debug) { System.out.println("Damage amount of this hurt event is too low. Skip."); }
            return;
        }

//        if (isClone(event.getEntity())) {
        if (this.isClone) {
            if (debug) { System.out.println("This entity is a clone of a 'hydra' lord. Skip."); }
            return;
        }

        if (this.mobHealthFull == Float.MIN_VALUE) {
            this.mobHealthFull = this.entity.getMaxHealth();
        }
        if (debug) { System.out.println("The full HP of this hydra: " + this.mobHealthFull); }

        if (debug) { System.out.println("The hydra entity is: " + this.entity + " with UUID: " + this.entity.getUniqueID()); }

//        final float currentHealthPercent = (this.entity.getHealth() / this.mobHealthFull) * 100F;
        final float currentHealthPercent = this.entity.getHealth() / this.mobHealthFull * 100F;
        byte spawnCount = (byte) ( (100F - currentHealthPercent) / this.healthPercentLeftUntilNextSpawn );
        if (debug) {
            System.out.println("Current health percent: " + currentHealthPercent +
                ", this equals to " + spawnCount + " mobs (and " + this.spawnedMobs + " of them are already spawned).");
        }
        spawnCount -= this.spawnedMobs;

        for (byte i = 0; i < spawnCount; i++) {
            this.spawnHydraClone();
            this.spawnedMobs += 1;
        }

        this.entity.getEntityData().setByte(ALREADY_SPAWNED_CLONES_NBT_TAG, this.spawnedMobs);
    }


    @Override
    public void onHurtAttacker(LivingHurtEvent event) {

    }

    @Override
    public void onDeath(LivingDeathEvent event) {
        if (debug) { System.out.println("NBT on death: " + event.getEntity().getEntityData()); }

//        if (isClone(event.getEntity())) {
        if (this.isClone) {
            if (debug) { System.out.println("A clone of a 'hydra' lord death"); }
            return;
        }

        if (debug) {
            System.out.println("Let's kill all clones of this hydra");
            System.out.println("Total count of clones: " + this.hydraClones.size());
            System.out.println("The list is: " + this.hydraClones); // TODO delete
        }
        for (EntityLiving clone : this.hydraClones) {
            if (debug) {
                System.out.println("Clone: " + clone +
                        " in dimension: " + clone.dimension + " with UUID: " + clone.getUniqueID());
            }
            clone.attackEntityFrom(DamageSource.OUT_OF_WORLD, Float.MAX_VALUE);
        }
    }

    @Override
    public void onProjectileHit(LivingHurtEvent event) {

    }

    private void spawnHydraClone() {
        try {
            EntityLiving clone = this.entity.getClass()
                    .getConstructor(World.class).newInstance(this.entity.world);

            clone.setHealth(this.entity.getHealth());
            clone.setLocationAndAngles(
                    this.entity.posX, this.entity.posY, this.entity.posZ,
                    this.entity.rotationYaw, this.entity.rotationPitch
            );

            clone.getEntityData().setString(
                    HYDRA_HOST_NBT_TAG,
                    EntityKeyLong.getKeyFromEntity(this.entity).toString()
            );

            boolean success = this.entity.world.spawnEntity(clone);
            if (debug) { System.out.println("Success? " + success); }
            this.hydraClones.add(clone);

            this.entity.applyEntityCollision(clone);

            if (debug) {
                System.out.println("Clone was spawned at X: " + (int) clone.posX +
                    ", Y: " + (int) clone.posY +
                    ", Z: " + (int) clone.posZ);
            }

            if (debug) { System.out.println("2/2 Hydra NBT is: " + this.entity.getEntityData()); }

        } catch (Exception e) {
            System.out.println("Something went wrong in with a Hydra clone:");
            e.printStackTrace();
        }
    }

    private static float moveMobAfterSpawn(float axis) {
        final float target = 2.25F;
        final float difference = 0.75F;
        final float max = target + difference;
        final float min = target - difference;
        return axis + (float) ((Math.random() * (max - min)) + min);
    }

    public void restoreCloneInList(Entity clone) {
        try {
            for (EntityLiving mob : this.hydraClones) {
                if (mob.getEntityId() == clone.getEntityId()) {
                    return;
                }
            }
            this.hydraClones.add((EntityLiving) clone);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static boolean isClone(EntityLivingBase mob) {
        return isClone((Entity) mob);
    }

    public static boolean isClone(Entity mob) {
        if (mob.getEntityData().hasKey(HYDRA_HOST_NBT_TAG)) {
            return true;
        }
        return false;
    }
}
