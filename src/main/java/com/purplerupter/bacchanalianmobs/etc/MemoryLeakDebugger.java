package com.purplerupter.bacchanalianmobs.etc;

import com.purplerupter.bacchanalianmobs.etc.events.EntityJoin;

// TODO remove debug
public class MemoryLeakDebugger {
    public static void sendMemoryLeakDebugMessage() {
        System.out.println("[Memory leak debugger]: ");
        System.out.println("(EntityJoin) 'Default data for mobs' structure: " + EntityJoin.DEFAULT_DATA_FOR_MOBS.keySet().size());
        System.out.println("(EntityJoin) 'Waiting minions' structure: " + EntityJoin.WAITING_MINIONS.keySet().size());
        System.out.println("(EntityJoin) 'Waiting hydra clones' structure: " + EntityJoin.WAITING_HYDRA_CLONES.keySet().size());
    }
}