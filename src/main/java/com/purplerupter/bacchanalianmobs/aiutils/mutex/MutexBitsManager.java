//package com.purplerupter.bacchanalianmobs.aiutils.mutex;
//
//import it.unimi.dsi.fastutil.bytes.Byte2ObjectOpenHashMap;
//import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
//import net.minecraft.entity.EntityLiving;
//
//import java.util.Map;
//
//public class MutexBitsManager {
//
//    private static final Byte2ObjectOpenHashMap<IntOpenHashSet> DEFAULT_MUTEX_BITS = new Byte2ObjectOpenHashMap<>();
//
//    private static final Map<String, > ENTITY_SPECIFIC_TASK_PRIORITIES = new ;
//
//    public static IntOpenHashSet getMutexBitsForMob(final EntityLiving mob, final EnumAIActionType actionType) {
//        if (false) {
//            return null; // TODO entity-specific data!
//
//        } else {
//            return getDefaultMutexBits(actionType);
//        }
//    }
//
//    public static IntOpenHashSet getDefaultMutexBits(final EnumAIActionType actionType) {
//        final IntOpenHashSet hashSet = new IntOpenHashSet();
//
//        switch (actionType) {
//
//        }
//
//        return hashSet;
//    }
//
//    public static void initDefaultMutexMap() {
//        for (final EnumAIActionType actionType : EnumAIActionType.values()) {
//
//            final byte ordinal = actionType.getByteValue();
//            final IntOpenHashSet hashSet = new IntOpenHashSet();
//
//            switch (actionType) {
//                case SWIM:
//                    hashSet.add(0);
//                    break;
//
//                case AVOID:
//                    hashSet.add(3);
//                    break;
//
//                case ATTACK:
//                case ATTACK_MELEE:
//                case ATTACK_SPECIAL:
//                    hashSet.add(2);
//                    break;
//            }
//
//            DEFAULT_MUTEX_BITS.put(ordinal, hashSet);
//
//        }
//    }
//}