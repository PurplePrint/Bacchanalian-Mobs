package com.purplerupter.bacchanalianmobs.etc.utils.entity;

import com.purplerupter.bacchanalianmobs.BacchanalianMobs;
import com.purplerupter.bacchanalianmobs.lords.ability.utils.shoot.AbstractEntitySpark;
import net.minecraft.entity.Entity;
import net.minecraft.entity.IProjectile;
import net.minecraft.entity.projectile.EntityFireball;
import techguns.entities.projectiles.GenericProjectile;

public class IsEntityProjectile {
    public static boolean isEntityProjectile(Entity entity) {
        if (entity == null) {
            return false;
        }

        /**
         * Vanilla content (like arrows)
         */
        if (entity instanceof IProjectile) {
            return true;
        }

        /**
         * Vanilla fireball and SRParasites projectiles
         */
        if (entity instanceof EntityFireball) {
            return true;
        }

        /**
         * Techguns bullets
         */
        if (BacchanalianMobs.techgunsIntegration) {
            if (entity instanceof GenericProjectile) {
                return true;
            }
        }

        /**
         * 'FrozenShoot', 'BlazeShoot' and other lord's abilities projectiles
         */
        if (entity instanceof AbstractEntitySpark) {
            return true;
        }

        return false;
    }
}
