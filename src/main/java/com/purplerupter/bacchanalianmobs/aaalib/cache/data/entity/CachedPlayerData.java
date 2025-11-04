package com.purplerupter.bacchanalianmobs.aaalib.cache.data.entity;

import com.purplerupter.bacchanalianmobs.BacchanalianMobs;
import com.purplerupter.bacchanalianmobs.BMobsConstants;
import com.purplerupter.bacchanalianmobs.aaalib.cache.WorldCachedPlayersData;
import com.purplerupter.bacchanalianmobs.aaalib.debug.Crash;
import com.purplerupter.bacchanalianmobs.aaalib.provider.entity.EntityPlayerDataProvider;
import com.purplerupter.bacchanalianmobs.aaalib.provider.entity.TargetEntityClass;
import com.purplerupter.bacchanalianmobs.aaalib.util.nbt.PlayerTag;
import net.darkhax.gamestages.GameStageHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagDouble;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import org.apache.commons.lang3.tuple.Pair;

import javax.annotation.Nullable;
import java.util.*;
import java.util.function.Consumer;
import java.util.function.Function;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;

//public class CachedPlayerData extends CachedEntityData {
@TargetEntityClass(EntityPlayer.class)
public class CachedPlayerData extends CachedEntityLivingBaseData implements EntityPlayerDataProvider {

    @Deprecated
    public static void addNBTTagToSyncWaitingStorage(final EntityPlayerDataProvider playerData, final String tag) {
        if (playerData.isCache()) {
            addNBTTagToSyncWaitingStorage((CachedPlayerData) playerData, tag);
        }
    }

    public static final Map< UUID, Pair<CachedPlayerData, Set<String>> > NBT_SYNC_WAITING = new HashMap<>();
    @Deprecated
    public static void addNBTTagToSyncWaitingStorage(final CachedPlayerData playerData, final String tag) {
        if (!NBT_SYNC_WAITING.containsKey(playerData.uuid)) {
            NBT_SYNC_WAITING.put(playerData.uuid, Pair.of(playerData, new HashSet<>()));
        }
        NBT_SYNC_WAITING.get(playerData.uuid).getRight().add(tag);
    }
    public static Set<String> getWaitingTags(final UUID uuid) {
        if (NBT_SYNC_WAITING.get(uuid) != null) {
            return NBT_SYNC_WAITING.get(uuid).getRight();
        } else {
            return null;
        }
    }
    public static NBTTagCompound getCachedPersistentTag(final UUID uuid) {
        return NBT_SYNC_WAITING.get(uuid).getLeft().persistent;
    }

    /**
     * Сколько времени должно пройти с последнего момента присутствия игрока в мире,
     * чтобы он всё ещё мог быть целевым игроком для мобов поблизости.
     */
//    public static final int MAX_TIME_THRESHOLD = 30_000;
    public static final int MAX_TIME_THRESHOLD = 120_000;

    public long lastTimeOnline;

    public long lastTimeUpdate = 0;

//    public final String playerName;
//    public final UUID uuid;
//    public int dimension;
//    public long lastTimeOnline;
//    public BlockPos position;
//    public float health;
    private NBTTagCompound persistent;
    private final Object persistentMonitor = new Object();
    @Override
    public NBTTagCompound getEntityData_Actual() {
        return this.getPersistentNBT();
    }

    @Deprecated
    @Override
    public void writeEntityNBT(final Consumer<NBTTagCompound> consumer) {
        // При работе с сущностями игроков, нужно записывать данные в persistent хранилище
        return;
    }

    @Override
    public NBTTagCompound getPersistentNBT() {
        synchronized (this.persistentMonitor) {
            return this.persistent;
        }
    }

    @Override
    public <T> T readFromPersistentNBT(final Function<NBTTagCompound, T> function) {
        synchronized (this.persistentMonitor) {
            return function.apply(this.persistent);
        }
    }

    @Override
    public boolean hasKeyInPersistentNBT(final Function<NBTTagCompound, Boolean> function) {
        synchronized (this.persistentMonitor) {
            return function.apply(this.persistent);
        }
    }

    @Override
    public void writePersistentNBT(final Consumer<NBTTagCompound> consumer) {
        synchronized (this.persistentMonitor) {
//            consumer.accept(this.getPersistentNBT()); // двойной замок
            consumer.accept(this.persistent);
        }
    }

    @Override
    public void updatePersistentData(final NBTTagCompound persistent) {
        synchronized (this.persistentMonitor) {
            this.persistent = persistent;
        }
        this.updateEntityData(persistent); // redundant or not?
    }

    @Override
    public Collection<String> getGameStages() {
        return this.gameStages;
    }

    public Collection<String> gameStages;

//    public CachedPlayerData(String name, BlockPos pos, float health, NBTTagCompound persistent) {
    public CachedPlayerData(
            final long lastTimeOnline,
            final String name, final UUID uuid,
            final int dimension, final String biomeName,
            final double x, final double y, final double z,
            final float health, final NBTTagCompound persistent, final Collection<String> gameStages,
            final @Nullable double[] aabbArray,
            final float eyeHeight
    ) {
        super(BMobsConstants.PLAYER_REGISTRY_NAME, name, uuid, x, y, z, dimension, biomeName, health, EntityPlayer.class, aabbArray, eyeHeight);
        this.lastTimeOnline = lastTimeOnline;
        this.setLastTimeUpdate();
        this.persistent = persistent;
        this.gameStages = gameStages;
    }

    public CachedPlayerData(final EntityPlayer player) {
        super(player);
        this.updateLastTimeOnline();
        this.setLastTimeUpdate();
        this.persistent = PlayerTag.getPersistent(player).copy();
        if (BacchanalianMobs.gameStagesIntegration) {
            this.gameStages = GameStageHelper.getPlayerData(player).getStages();
        } else {
            this.gameStages = new ArrayList<>();
        }
    }

    public void updateLastTimeOnline() {
        this.lastTimeOnline = System.currentTimeMillis();
    }

    public void setLastTimeUpdate() {
        this.lastTimeUpdate = System.currentTimeMillis(); // Потому что нельзя надёжно подсчитать тики для конкретного игрока, игнорируя его текущий Entity экземпляр.
    }

    public boolean isSuitableByOnlineTime() {
        return (System.currentTimeMillis() - this.lastTimeOnline) <= MAX_TIME_THRESHOLD;
    }

    public void updatePosition(final EntityPlayer player) {
        this.updatePosition(
                (int) player.posX,
                (int) player.posY,
                (int) player.posZ
        );
    }

    public void updatePosition(final int x, final int y, final int z) {
        this.position = new BlockPos(x, y, z);
    }

    public NBTTagCompound toNBT() {
        NBTTagCompound tag = new NBTTagCompound();
        tag.setLong("LastTimeOnline", lastTimeOnline);
        tag.setString("Name", name);
        tag.setString("UUID", uuid.toString());
        tag.setInteger("Dimension", dimensionID);
        tag.setString("BiomeName", biomeName);
//        tag.setByte("EvolutionPhase", evolutionPhase); // pointless?
        tag.setDouble("X", positionExact.x);
        tag.setDouble("Y", positionExact.y);
        tag.setDouble("Z", positionExact.z);
        tag.setFloat("Health", health);
        tag.setTag("Persist", persistent.copy());
        final NBTTagList stagsList = new NBTTagList();
        for (String stage : gameStages) {
            stagsList.appendTag(new NBTTagString(stage));
        }
        tag.setTag("GameStages", stagsList);

        final @Nullable AxisAlignedBB aabb = collisionBox;
        if (aabb == null) {
            if (debug) { System.err.println(AxisAlignedBB.class.getSimpleName() + " is null for "
                    + this.getClass().getSimpleName() + ": " + this.toString() + " !"); }
            Crash.crashGameIfAllowed();

        } else {
            final NBTTagList aabbList = new NBTTagList();
            aabbList.appendTag(new NBTTagDouble(aabb.minX));
            aabbList.appendTag(new NBTTagDouble(aabb.minY));
            aabbList.appendTag(new NBTTagDouble(aabb.minZ));
            aabbList.appendTag(new NBTTagDouble(aabb.maxX));
            aabbList.appendTag(new NBTTagDouble(aabb.maxY));
            aabbList.appendTag(new NBTTagDouble(aabb.maxZ));
            tag.setTag("CollisionBox", aabbList);
            tag.setFloat("EyeHeight", this.getEyeHeight_Actual());
        }
        return tag;
    }

    public static CachedPlayerData fromNBT(NBTTagCompound tag) {
        long lastTimeOnline = tag.getLong("LastTimeOnline");
        String name = tag.getString("Name");
        UUID uuid = UUID.fromString(tag.getString("UUID"));
        int dimension = tag.getInteger("Dimension");
        String biomeName = tag.getString("BiomeName");
//        byte evolutionPhase = tag.getByte("EvolutionPhase");
        double x = tag.getDouble("X");
        double y = tag.getDouble("Y");
        double z = tag.getDouble("Z");
        float health = tag.getFloat("Health");
        NBTTagCompound persist = tag.getCompoundTag("Persist");
        Collection<String> stages = new HashSet<>();
        if (tag.hasKey("GameStages", 9)) { // 9 = NBTTagList
            NBTTagList list = tag.getTagList("GameStages", 8); // 8 = NBTTagString
            for (int i = 0; i < list.tagCount(); i++) {
                stages.add(list.getStringTagAt(i));
            }
        }
        final double[] aabbArray;
        if (tag.hasKey("CollisionBox")) {
            final NBTTagList list = tag.getTagList("CollisionBox", 6); // 6 = NBTTagDouble
            if (list.tagCount() == 6) {
                aabbArray = new double[6];
                for (byte i = 0; i < aabbArray.length; i++) {
                    aabbArray[i] = list.getDoubleAt(i);
                }

            } else {
                aabbArray = null;
            }
        } else {
            aabbArray = null;
        }

        if (aabbArray == null) {
            if (debug) { System.err.println("The " + AxisAlignedBB.class.getSimpleName() + " source array is null for the " + name + " // " + uuid + " player!"); }
            Crash.crashGameIfAllowed();
        }

        final float eyeHeight = tag.getFloat("EyeHeight");

        return new CachedPlayerData(lastTimeOnline, name, uuid, dimension, biomeName, x, y, z, health, persist, stages, aabbArray, eyeHeight);
    }

    public double distanceSqXZ(final double x, final double z) {
        double dx = x - position.getX();
        double dz = z - position.getZ();
        return dx * dx + dz * dz;
    }

    // TODO более подходящее место для этого метода
    public boolean isWithingDistance(final int x, final int z, final int distance) {
        return processDistance(this.position.getX(), x, distance) && processDistance(this.position.getZ(), z, distance);
    }

    private static boolean processDistance(final int playerPos, final int targetPos, final int chunkDistance) {
        return Math.abs(playerPos - targetPos) <= chunkDistance * 16;
    }

    public static CachedPlayerData getDataForPlayer(final EntityPlayer player) {
//        return new CachedPlayerData(player);
        final WorldCachedPlayersData worldData = WorldCachedPlayersData.get(player);
        if (worldData == null) {
            return createNewPlayerData(player);

        } else {
            try {
                return worldData.getPlayerDataFromCache(player.getName());

            } catch (RuntimeException e) {
                return createNewPlayerData(player);
            }
        }
    }

    private static CachedPlayerData createNewPlayerData(final EntityPlayer player) {
        if (debug) { System.out.println("Create new " + CachedPlayerData.class.getSimpleName() + " for player " + player.getName()); }
        return new CachedPlayerData(player);
    }

//    @Override
//    public boolean equals(Object obj) {
//        if (this == obj) return true;
//        if (!(obj instanceof CachedPlayerData)) return false;
//        CachedPlayerData other = (CachedPlayerData) obj;
//        return uuid.equals(other.uuid);
//    }
//
//    @Override
//    public int hashCode() {
//        return uuid.hashCode();
//    }

    @Override
    public String toString() {
        return "[ " + this.name + ": " + this.uuid + ", " + this.entityID
                + ". Position: " + this.position.getX() + ", " + this.position.getY() + ", " + this.position.getZ() + " ]";
    }
}