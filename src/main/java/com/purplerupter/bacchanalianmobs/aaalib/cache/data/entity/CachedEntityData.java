package com.purplerupter.bacchanalianmobs.aaalib.cache.data.entity;

import com.google.common.collect.Maps;
import com.purplerupter.bacchanalianmobs.BacchanalianMobs;
import com.purplerupter.bacchanalianmobs.BMobsConstants;
import com.purplerupter.bacchanalianmobs.aaalib.cache.data.world.ChunkSnapshot;
import com.purplerupter.bacchanalianmobs.aaalib.cache.data.world.WorldImitation;
import com.purplerupter.bacchanalianmobs.aaalib.event.WorldLoadEventHandler;
import com.purplerupter.bacchanalianmobs.aaalib.identifier.TimeBasedUniqueKey;
import com.purplerupter.bacchanalianmobs.aaalib.provider.entity.EntityDataProvider;
import com.purplerupter.bacchanalianmobs.aaalib.provider.entity.TargetEntityClass;
import com.purplerupter.bacchanalianmobs.aaalib.provider.world.WorldDataProvider;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.pathfinding.PathNodeType;
import net.minecraft.util.EnumHand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Function;

import static com.purplerupter.bacchanalianmobs.etc.utils.srp.GetEvolutionPhase.getCurrentPhase;

@TargetEntityClass(Entity.class)
public class CachedEntityData implements EntityDataProvider {

    /**
     * Выбрать класс для 'new Object()' в соответствии с классом Entity-объекта.
     * Предотвращает ClassCastException при работе с CachedEntityData.
     */
    public static CachedEntityData createNewCache(final Entity entity) {
        if (entity instanceof EntityPlayer) {
            return new CachedPlayerData((EntityPlayer) entity);

        } else if (entity instanceof EntityLiving) {
            return new CachedEntityLivingData((EntityLiving) entity);

        } else if (entity instanceof EntityLivingBase) {
            return new CachedEntityLivingBaseData((EntityLivingBase) entity);

        } else {
            return new CachedEntityData(entity);
        }
    }

    public static final String LINK_TO_ENTITY_CACHE = BacchanalianMobs.NBT_PREFIX + "LinkToEntityCache";

    public static void setTagLink(final Entity entity, final int entityID) {
        setTagLink(entity.getEntityData(), entityID);
    }

    public static void setTagLink(final NBTTagCompound entityData, final int entityID) {
        entityData.setInteger(LINK_TO_ENTITY_CACHE, entityID);
    }

    @Override
    public boolean isCache() {
        return true;
    }


    protected final Object actualEntityObjectMonitor = new Object();

    protected boolean onGround;
    protected boolean inWater;

    // TODO использовать!
    public void updateImportantData(final boolean onGround, final boolean inWater) {
        this.onGround = onGround;
        this.inWater = inWater;
    }


    public World world;
    private final Object worldMonitor = new Object();
    @Override
    public World getWorld_Actual() {
        synchronized (this.worldMonitor) {
            return this.world;
        }
    }

    public WorldImitation worldImitation;
    private final Object worldImitationMonitor = new Object();
    public WorldImitation getWorldImitation() {
//        synchronized (this.worldImitationMonitor) { // TODO излишний замок?
//            return this.worldImitation;
//        }
        return this.worldImitation;
    }

    @Override
    public WorldDataProvider getWorldDataProvider() {
        final @Nullable WorldDataProvider existedProvider = this.getWorldDataProvider_Actual();
        if (existedProvider != null) {
            return existedProvider;
        } else {
            return WorldLoadEventHandler.getWorldImitation(this.world);
        }
    }

    @Nullable
    private WorldDataProvider getWorldDataProvider_Actual() {
//        try {
//            return WorldDataProvider.getProvider(this.getWorldImitation());
//        } catch (NullPointerException e) {
//            return null;
//        }
        return this.getWorldImitation();
    }

    public final String name;

    @Override
    public String getCustomName() {
        return this.name;
    }
    private final String registryName;
    @Override
    public String getRegistryName() {
        return this.registryName;
    }
//    @Deprecated
//    public String getRegistryName() { // TODO remove deprecated
//        return this.registryName;
//    }
    public final int entityID;
    @Override
    public int getEntityID() {
        return this.entityID;
    }
    public final UUID uuid;
    @Override
    public UUID getUUID() {
        return this.uuid;
    }

    public final long tbuk;

    public final Class<? extends Entity> entityClass;
    @Override
    public Class<? extends Entity> getEntityClass() {
        return this.entityClass;
    }

    @Nullable
    protected final AxisAlignedBB collisionBox; // null при восстановлении из NBT
    @Override
    public AxisAlignedBB getHitBox() {
        return this.collisionBox;
    }

    private final float eyeHeight;
    @Override
    public float getEyeHeight_Actual() {
        return this.eyeHeight;
    }

    private final float stepHeight;
    @Override
    public float getStepHeight() {
        return this.stepHeight;
    }

    private final int maxFallHeight;
    private static final int MAX_FALL_HEIGHT_DEFAULT = 3;
    @Override
    public int getMaxFallHeight() {
        return this.maxFallHeight;
    }

    public BlockPos position;
    public Vec3d positionExact;
    @Override
    public double getPosXExact() {
        synchronized (this.positionExactMonitor) {
            return this.positionExact.x;
        }
    }
    @Override
    public double getPosYExact() {
        synchronized (this.positionExactMonitor) {
            return this.positionExact.y;
        }
    }
    @Override
    public double getPosZExact() {
        synchronized (this.positionExactMonitor) {
            return this.positionExact.z;
        }
    }
    private final Set<ChunkSnapshot> collidedChunks = new HashSet<>();
    public final int dimensionID;
    @Override
    public int getDimensionID() {
        return this.dimensionID;
    }
    public final String biomeName;
//    public final int biomeID = Integer.MIN_VALUE; // TODO нужно ли???
    public byte evolutionPhase;

//    @Deprecated
//    public float health; // TODO remove because OOP
    private boolean isDead = false;
    // TODO полный инвентарь со слотами брони
//    @Deprecated
//    public @Nullable ItemStack mainHandStack; // TODO remove because OOP
//    @Deprecated
//    public @Nullable ItemStack offHandStack; // TODO remove because OOP
    protected @Nullable NBTTagCompound entityData;
    private final Object entityDataMonitor = new Object();
    public NBTTagCompound getEntityData_Actual(){
        synchronized (this.entityDataMonitor) {
            return this.entityData;
        }
    }

    @Override
    public <T> T readFromEntityNBT(final Function<NBTTagCompound, T> function) {
        synchronized (this.entityDataMonitor) {
            return function.apply(this.entityData);
        }
    }

    @Override
    public void writeEntityNBT(final Consumer<NBTTagCompound> consumer) {
        synchronized (this.entityDataMonitor) {
            consumer.accept(this.entityData);
        }
    }

    @Override
    public void updateEntityData(final NBTTagCompound newEntityData) {
        synchronized (this.entityDataMonitor) {
            this.entityData = newEntityData;
        }
    }

    @Deprecated
    private final Map<PathNodeType, Float> mapPathPriority = Maps.newEnumMap(PathNodeType.class); // TODO remove because OOP

    private boolean isOutsideBorder;

    public final @Nullable CachedEntityData[] parts;

    public final Object healthMonitor = new Object(); // for 'boolean isDead'
    public final Object positionMonitor = new Object();
    public final Object positionExactMonitor = new Object();

    // Restored from NBT
    // Only used for players
    public CachedEntityData(
            final String registryName, final String name, final UUID uuid,
            final double x, final double y, final double z,
            final int dimensionID, final String biomeName,
//            final float health,
//            final boolean isPlayer,
            final Class<? extends Entity> entityClass,
            final @Nullable double[] aabbArray, final float eyeHeight
    ) {
        this.registryName = BMobsConstants.PLAYER_REGISTRY_NAME;
        this.name = name;
        this.entityID = Integer.MIN_VALUE;
        this.uuid = uuid;
        this.tbuk = Long.MIN_VALUE; // Time-Based Unique Key не используется для игроков
//        this.entityClass = isPlayer ? EntityPlayer.class : Entity.class;
        this.entityClass = entityClass;
        this.position = new BlockPos(x, y, z);
        this.positionExact = new Vec3d(x, y, z);
        this.dimensionID = dimensionID;
        this.biomeName = biomeName;
//        this.evolutionPhase = evolutionPhase;
        this.updateEvolutionPhase();
//        this.health = health;

//        this.collisionBox = null;
        this.collisionBox = this.getCollisionBoxFromSource(aabbArray);
        this.eyeHeight = eyeHeight;
        this.stepHeight = 0.6F; // Дефолтное значение для EntityLivingBase. Актуально для игрока (данный конструктор - для игроков)
        this.maxFallHeight = MAX_FALL_HEIGHT_DEFAULT;
        this.parts = null; // TODO тоже восстановить!
    }

    public CachedEntityData(final Entity entity) {
        this.world = entity.getEntityWorld();
        this.worldImitation = WorldLoadEventHandler.getWorldImitation(this.world);
        this.name = entity.getName();
        if (entity instanceof EntityPlayer) {
            this.registryName = BMobsConstants.PLAYER_REGISTRY_NAME;
        } else {
//            this.registryName = EntityList.getKey(entity).toString(); // NPE here - очень странные дела
            final @Nullable ResourceLocation entityKey = EntityList.getKey(entity);
            this.registryName = entityKey != null ? entityKey.toString() : BMobsConstants.UNKNOWN_ID;
        }
        this.entityID = entity.getEntityId();
        this.uuid = entity.getUniqueID();
        this.tbuk = TimeBasedUniqueKey.getTBUK(entity);
        this.entityClass = entity.getClass();
//        this.collisionBox = entity.getEntityBoundingBox();
        this.collisionBox = new AxisAlignedBB(
                entity.getEntityBoundingBox().minX, entity.getEntityBoundingBox().minY, entity.getEntityBoundingBox().minZ,
                entity.getEntityBoundingBox().maxX, entity.getEntityBoundingBox().maxY, entity.getEntityBoundingBox().maxZ
        );
        this.position = new BlockPos(entity);
//        this.positionExact = entity.getPositionVector();
        this.positionExact = new Vec3d(entity.getPositionVector().x, entity.getPositionVector().y, entity.getPositionVector().z);
        this.dimensionID = entity.dimension;
        this.biomeName = entity.world.getBiome(this.position).getRegistryName().toString();
        this.evolutionPhase = getCurrentPhase(entity);
//        this.health = getHealth(entity);
//        this.mainHandStack = getItemStackInHand(entity, EnumHand.MAIN_HAND);
//        this.offHandStack = getItemStackInHand(entity, EnumHand.OFF_HAND);
        if (entity instanceof EntityPlayer) {
            this.entityData = null;
//            this.entityData = PlayerTag.getPersistent(((EntityPlayer) entity));
        } else {
//            this.entityData = entity.getEntityData(); // ссылка, небезопасно вне потока
            this.entityData = entity.getEntityData().copy(); // независимая копия, безопасно всегда
        }

//        if (entity instanceof EntityLiving) {
//            final Map<PathNodeType, Float> temp = ((EntityLiving) entity).mapPathPriority;
//            for (final PathNodeType pathNodeType : temp.keySet()) {
//                this.mapPathPriority.put(pathNodeType, temp.get(pathNodeType));
//            }
//        }

        this.eyeHeight = entity.getEyeHeight();
        this.stepHeight = entity.stepHeight;
        this.maxFallHeight = entity.getMaxFallHeight();

//        if (entity.getParts() == null) {
//            this.parts = null;
//
//        } else {
////            this.parts = new CachedEntityBaseData[entity.getParts().length];
////
////            for (int partIndex = 0; partIndex < entity.getParts().length; partIndex++) {
////                this.parts[partIndex] = new CachedEntityBaseData(
////                        entity.getParts()[partIndex]
////                );
////            }
//            this.parts = CachedEntityBaseData.initEntityParts(entity.getParts());
//        }
        this.parts = CachedEntityData.initEntityParts(entity);
    }

    public void updateEvolutionPhase() {
        this.evolutionPhase = getCurrentPhase(this.dimensionID);
    }

    public AxisAlignedBB getCollisionBoxFromSource(final @Nullable double[] source) {
        try {
            if (source == null) {
                throw new NullPointerException("The " + AxisAlignedBB.class.getSimpleName() + " source array is null");
            }
            if (source.length != 6) {
                throw new Exception("Cannot get " + AxisAlignedBB.class.getSimpleName() + " from the source 'double[]' array" +
                        " because number of elements in array is wrong (It is: " + source.length + ")");
            }

            return new AxisAlignedBB(source[0], source[1], source[2], source[3], source[4], source[5]);

        } catch (Exception e) {
            return null;
        }
    }

    public void addCollidedChunk(final ChunkSnapshot collidedChunk) {
        synchronized (this.collidedChunks) {
            this.collidedChunks.add(collidedChunk);
        }
    }

    public void setCollidedChunks(final Set<ChunkSnapshot> collidedChunks) {
        synchronized (this.collidedChunks) {
            this.collidedChunks.clear();
            this.collidedChunks.addAll(collidedChunks);
        }
    }

    public Set<ChunkSnapshot> getCollidedChunks() {
        synchronized (this.collidedChunks) {
            return this.collidedChunks;
        }
    }

    public void setDead() {
        synchronized (this.healthMonitor) {
//            this.health = 0;
            this.isDead = true;
        }
    }

    public boolean isEntityAlive() {
//        return this.health > 0;
        synchronized (this.healthMonitor) {
            return !this.isDead;
        }
    }

//    private static float getHealth(final Entity entity) {
//        if (entity instanceof EntityLiving) {
//            return ((EntityLiving) entity).getHealth();
//        } else {
//            return Float.MIN_VALUE;
//        }
//    }

    public BlockPos getPosition() {
        synchronized (this.positionMonitor) {
            return this.position;
        }
    }

    public Vec3d getPositionExact() {
        synchronized (this.positionExactMonitor) {
            return this.positionExact;
        }
    }

    private static ItemStack getItemStackInHand(final Entity entity, final EnumHand hand) {
        if (entity instanceof EntityLiving) {
            EntityLiving entityLiving = (EntityLiving) entity;
//            return entityLiving.getHeldItem(hand);
            return entityLiving.getHeldItem(hand).copy();

        } else {
            // Бесполезно записывать предмет в руке у игроков - игрок 1000 раз поменяет предмет в руке
            return null;
        }
    }

    @Override
    @Nullable
    public CachedEntityData[] getParts_Actual() {
        return this.parts;
    }

//    @Deprecated
//    public void updateHealth(final float newHealth) {
////        synchronized (this.healthMonitor) {
////            this.health = newHealth;
////        }
//    }

    public void updatePosition(final double x, final double y, final double z) {
//        // TODO remove debug
//        System.out.println("Update position! " + x + ", " + y + ", " + z);

        // TODO мутабельные объекты, сократить нагрузку на GC и память. Но не думаю, что это имеет смысл, если эти данные сущностей обновляются не слишком часто...
        synchronized (this.positionMonitor) {
            this.position = new BlockPos(x, y, z);
        }
        synchronized (this.positionExactMonitor) {
            this.positionExact = new Vec3d(x, y, z);
        }
    }

    public boolean isOutsideBorder_Actual() {
        return this.isOutsideBorder;
    }

    @Override
    public long getTBUK() {
        return this.tbuk;
    }

    @Override
    public boolean isInWater() {
        return this.inWater;
    }

    @Override
    public boolean onGround() {
        return this.onGround;
    }

    public void setOutsideBorder(boolean outsideBorder) {
        this.isOutsideBorder = outsideBorder;
    }

    @Override
    public float getHeight() {
        return (float) (collisionBox.maxY - collisionBox.minY);
    }

    @Override
    public float getWidth() {
        return (float) Math.max(collisionBox.maxX - collisionBox.minX, collisionBox.maxZ - collisionBox.minZ);
    }

//    public int getChunkCoordX() {
//        return this.position.getX() >> 4;
//    }
//
//    public int getChunkCoordZ() {
//        return this.position.getZ() >> 4;
//    }

//    @Deprecated
//    public boolean healthChanged(final @Nonnull EntityLivingBase originalEntity) {
////        return this.health != originalEntity.getHealth();
//        return false;
//    }

//    public boolean positionChanged(final @Nonnull Entity originalEntity) {
//        // Насколько мне известно, использование 'floor' - правильно, т.к. ванильный код с BlockPos тоже использует 'floor'
//        return this.position.getX() != (int) Math.floor(originalEntity.posX)
//                || this.position.getY() != (int) Math.floor(originalEntity.posY)
//                || this.position.getZ() != (int) Math.floor(originalEntity.posZ);
//    }
    @Override
    public boolean positionChanged(final @Nonnull Entity originalEntity) {
        // TODO
//        return this.getPosX() != originalEntity.getPosX() || ;
        return true;
    }

    @Deprecated
    public float getPathPriority(PathNodeType nodeType)
    {
        Float f = this.mapPathPriority.get(nodeType);
        return f == null ? nodeType.getPriority() : f.floatValue();
    }

//    public boolean isCollidedWithChunk(final ChunkSnapshot chunk) {
//        return this.positionExact.x + this.getWidth() / 2
//    }

    public static CachedEntityData getCacheFromEntity(final Entity entity) {
        return new CachedEntityData(entity);
    }

    @Nullable
    public static CachedEntityData[] initEntityParts(final Entity entity) {
        if (entity == null || entity.getParts() == null || entity.getParts().length == 0) {
            return null;

        } else {
            return CachedEntityData.initEntityParts(entity.getParts());
        }
    }

    public static CachedEntityData[] initEntityParts(final Entity[] parts) {
        final CachedEntityData[] cachedParts = new CachedEntityData[parts.length];

        for (int partIndex = 0; partIndex < parts.length; partIndex++) {
            cachedParts[partIndex] = new CachedEntityData(
                    parts[partIndex]
            );
        }

        return cachedParts;
    }

    public void markDead(final WorldImitation worldImitation) {
        this.setDead();

//        synchronized (this) {
//            worldImitation.removeCacheForDeadEntity(this);
//        }
        worldImitation.removeCacheForDeadEntity(this);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof CachedEntityData)) return false;
        return uuid.equals(((CachedEntityData) obj).uuid);
    }

    @Override
    public int hashCode() {
        return uuid.hashCode();
    }

    @Override
    public String toString() {
        return "[" + this.getClass().getSimpleName() + "] Entity " + this.name
                + " (Class: " + this.entityClass.getSimpleName() + ") with IDs: " + this.uuid + " // " + this.entityID;
    }


    public static CachedEntityData[] from(final Entity[] entities) {
        if (entities == null) {
            return null;

        } else if (entities.length == 0) {
            return new CachedEntityData[0];

        } else {
            final CachedEntityData[] cachedEntities = new CachedEntityData[entities.length];
            for (int i = 0; i < entities.length; i++) {
                cachedEntities[i] = CachedEntityData.from(entities[i]);
            }
            return cachedEntities;
        }
    }

    public static CachedEntityData from(final Entity entity) {
        if (entity == null) {
            return null;

        } else {
            return new CachedEntityData(entity);
        }
    }
}