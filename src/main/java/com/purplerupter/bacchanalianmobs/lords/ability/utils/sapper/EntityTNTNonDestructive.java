package com.purplerupter.bacchanalianmobs.lords.ability.utils.sapper;

import com.purplerupter.bacchanalianmobs.aaalib.provider.entity.EntityDataProvider;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityTNTPrimed;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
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

    private Class<? extends EntityLiving> sapperClass;

    public byte activationRadius;
    public boolean preventGriefing;
    public boolean noDamageToMonsters;

//    public int ownerID;
    private long ownerTBUK;

    public void setOwner(long tbuk) {
        this.ownerTBUK = tbuk;
    }

    public void setOwner(Entity entity) {
        setOwner(EntityDataProvider.getProvider(entity).getTBUK());
    }

    public long getOwner() {
        return this.ownerTBUK;
    }

    private static final int fuseAfterActivation = 10; // TODO from config

    private boolean activated = false;

    public EntityTNTNonDestructive(
            World worldIn, double x, double y, double z, @Nullable EntityLivingBase igniter,
            EntityLiving sapper,
            byte activationRadius, boolean preventGriefing, boolean noDamageToMonsters
    ) {
        super(worldIn, x, y, z, igniter);
        this.sapperClass = sapper.getClass();
        this.activationRadius = activationRadius;
        this.preventGriefing = preventGriefing;
        this.noDamageToMonsters = noDamageToMonsters;
    }

    @Override
    public void onUpdate() {
//        if (this.ticksExisted % 5 == 0 && this.fuse > fuseAfterActivation) {
        if (this.ticksExisted % 5 == 0 && !this.activated) {
            List<Entity> entitiesNearby = world.getEntitiesWithinAABB(EntityPlayer.class, this.getEntityBoundingBox().grow(this.activationRadius));
            if (entitiesNearby.isEmpty()) {

            } else {
                activate();
            }
        }

        // Обычное поведение TNT
        if (this.fuse <= 0) {
            this.setDead(); // Удаляем сущность из мира
            if (!this.world.isRemote) {
                this.customExplosion(); // Вызываем кастомный взрыв
            }
        } else {
//            this.fuse--;
            if (this.activated) {
                this.fuse--;
            }
            this.handleWaterMovement(); // Обрабатываем нахождение в воде
            this.world.spawnParticle(EnumParticleTypes.SMOKE_NORMAL, this.posX, this.posY + 0.5, this.posZ, 0.0, 0.0, 0.0);
        }
    }

    private void activate() {
        this.fuse = fuseAfterActivation;
        this.activated = true;
    }

    private void customExplosion() {
        // Взрыв без разрушения блоков
        Explosion explosion = new Explosion(world, this, this.posX, this.posY, this.posZ, 4.0F, false, !this.preventGriefing);
        if (this.sapperClass != null) {
            ((ICustomExplosion) explosion).setSapperClass(this.sapperClass);
        }
        ((ICustomExplosion) explosion).setNoDamageToMonsters(this.noDamageToMonsters);

        explosion.doExplosionA(); // Производим эффект взрыва (ударная волна)
        explosion.doExplosionB(true); // Производим визуальные эффекты (огонь и частицы)
    }

    @Override
    protected void writeEntityToNBT(NBTTagCompound tag)
    {
        super.writeEntityToNBT(tag);

        tag.setBoolean("Activated", activated);
        tag.setByte("ActivationRadius", activationRadius);
        tag.setBoolean("PreventGriefing", preventGriefing);
        tag.setBoolean("NoDamageToMonsters", noDamageToMonsters);

        tag.setLong("OwnerTBUK", ownerTBUK);

        if (sapperClass != null)
            tag.setString("SapperClass", sapperClass.getName());
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound tag)
    {
        super.readEntityFromNBT(tag);

        activated = tag.getBoolean("Activated");
        activationRadius = tag.getByte("ActivationRadius");
        preventGriefing = tag.getBoolean("PreventGriefing");
        noDamageToMonsters = tag.getBoolean("NoDamageToMonsters");

        ownerTBUK = tag.getLong("OwnerTBUK");

        if (tag.hasKey("SapperClass", 8)) // 8 = String
        {
            try {
                sapperClass = (Class<? extends EntityLiving>)
                        Class.forName(tag.getString("SapperClass"));
            }
            catch (ClassNotFoundException e) {
                sapperClass = null;
            }
        }
    }
}