package com.purplerupter.bacchanalianmobs.lords.client.data;

import com.purplerupter.bacchanalianmobs.lords.network.RequestLordDataPacket;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import net.minecraft.entity.EntityLiving;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.NETWORK;


public class ClientDataStorage {
//    public static final Map<Integer, ClientLordData> DATA_MAP = new HashMap<>();
    public static final Int2ObjectOpenHashMap<ClientLordData> DATA_MAP = new Int2ObjectOpenHashMap<>();

    public static void storeData(final int entityId, final ClientLordData data) {
        DATA_MAP.put(entityId, data);
    }

    public static ClientLordData getClientLordData(EntityLiving mob) {
        int entityId = mob.getEntityId();
//        if (!DATA_MAP.containsKey(entityId)) { // TODO потенциальный баг: моб станет лордом после того как игрок наведёт курсор на него, сохранив неактуальные данные в память
//            NETWORK.sendToServer(new RequestLordDataPacket(entityId));
//        } else {
//            return DATA_MAP.get(entityId);
//        }
//        return null;

        if (!DATA_MAP.containsKey(entityId)
                || DATA_MAP.get(entityId) == null
                || DATA_MAP.get(entityId).level == 0) {
//            if (mob.world.getTotalWorldTime() % 20 == 0) {
            if (mob.world.getTotalWorldTime() % 5 == 0) {
                NETWORK.sendToServer(new RequestLordDataPacket(entityId));
            }
        }

//        if (DATA_MAP.get(entityId) == null || DATA_MAP.get(entityId).level <= 0) {
        if (DATA_MAP.get(entityId) == null) {
            return null;
        }

        return DATA_MAP.get(entityId);
    }

    public static void cleanDataForMissingMob(final IntOpenHashSet entityIDs) {
        for (final int id : entityIDs) {
            DATA_MAP.remove(id);
        }
    }
}