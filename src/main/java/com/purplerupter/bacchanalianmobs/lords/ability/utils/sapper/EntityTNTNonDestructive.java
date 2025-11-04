package com.purplerupter.bacchanalianmobs.lords.ability.utils.sapper;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityTNTPrimed;
import net.minecraft.entity.monster.IMob;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.world.Explosion;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.List;

public class EntityTNTNonDestructive extends EntityTNTPrimed {

    public EntityTNTNonDestructive(World worldIn) {
        super(worldIn);
    }

    public EntityTNTNonDestructive(World worldIn, double x, double y, double z, @Nullable EntityLivingBase igniter) {
        super(worldIn, x, y, z, igniter);
    }

    @Override
    public void onUpdate() {
        // Обычное поведение TNT
        if (this.fuse <= 0) {
            this.setDead(); // Удаляем сущность из мира
            if (!this.world.isRemote) {
                this.customExplosion(); // Вызываем кастомный взрыв
            }
        } else {
            this.fuse--;
            this.handleWaterMovement(); // Обрабатываем нахождение в воде
            this.world.spawnParticle(EnumParticleTypes.SMOKE_NORMAL, this.posX, this.posY + 0.5, this.posZ, 0.0, 0.0, 0.0);
        }
    }

    private void customExplosion() {
        // Взрыв без разрушения блоков
        Explosion explosion = new Explosion(world, this, this.posX, this.posY, this.posZ, 4.0F, false, false);
        explosion.doExplosionA(); // Производим эффект взрыва (ударная волна)
        explosion.doExplosionB(true); // Производим визуальные эффекты (огонь и частицы)

        // Убираем урон для враждебных мобов
        List<Entity> affectedEntities = world.getEntitiesWithinAABB(Entity.class, this.getEntityBoundingBox().grow(4.0));
        for (Entity entity : affectedEntities) {
            if (entity instanceof IMob) {
                continue; // Пропускаем враждебных мобов
            }
            entity.attackEntityFrom(DamageSource.causeExplosionDamage(this.getTntPlacedBy()), 10.0F);
        }
    }
}
