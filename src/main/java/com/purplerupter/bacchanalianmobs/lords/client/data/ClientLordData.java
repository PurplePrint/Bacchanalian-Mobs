package com.purplerupter.bacchanalianmobs.lords.client.data;

import java.util.List;
import java.util.Map;

public class ClientLordData {
    public final int level;
    public final List<String> abilities;
    public final Map<Byte, Byte> buffs;

    public static ClientLordData SHOW_ONLY_PARTICLES(final int level) {
        return new ClientLordData(level, null, null);
    }

    public ClientLordData(int level, List<String> abilities, Map<Byte, Byte> buffs) {
        this.level = level;
        this.abilities = abilities;
        this.buffs = buffs;
    }

    public boolean isOnlyParticles() {
        return this.level > 0 && this.buffs == null && this.abilities == null;
    }

}