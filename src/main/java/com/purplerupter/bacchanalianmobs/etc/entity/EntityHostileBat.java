//package com.purplerupter.bacchanalianmobs.etc.entity;
//
//import net.minecraft.entity.Entity;
//import net.minecraft.entity.SharedMonsterAttributes;
//import net.minecraft.entity.ai.EntityAIAttackMelee;
//import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
//import net.minecraft.entity.passive.EntityBat;
//import net.minecraft.entity.player.EntityPlayer;
//import net.minecraft.util.DamageSource;
//import net.minecraft.world.World;
//
//public class EntityHostileBat extends EntityBat {
//
//    public EntityHostileBat(World world) {
//        super(world);
//        this.isImmuneToFire = true; // Опционально
//        this.setSize(0.5F, 0.9F);   // Размеры как у летучей мыши
//    }
//
//    @Override
//    protected void initEntityAI() {
//        this.tasks.addTask(1, new EntityAIAttackMelee(this, 1.0D, true));
//        this.targetTasks.addTask(1, new EntityAINearestAttackableTarget<>(this, EntityPlayer.class, true));
//    }
//
//    @Override
//    protected void applyEntityAttributes() {
//        super.applyEntityAttributes();
//        this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(6.0D);
//        this.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(2.0D); // Урон
//        this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.3D);
//    }
//
//    @Override
//    public boolean getCanSpawnHere() {
//        return super.getCanSpawnHere();
//    }
//
//    @Override
//    public boolean attackEntityAsMob(Entity entityIn) {
//        return entityIn.attackEntityFrom(DamageSource.causeMobDamage(this), 2.0F);
//    }
//}
