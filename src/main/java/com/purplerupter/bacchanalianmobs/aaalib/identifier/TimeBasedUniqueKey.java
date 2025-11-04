package com.purplerupter.bacchanalianmobs.aaalib.identifier;

import com.purplerupter.bacchanalianmobs.aaalib.provider.entity.EntityDataProvider;
import net.minecraft.entity.Entity;

public final class TimeBasedUniqueKey {

    private TimeBasedUniqueKey() {
        // utility class
    }

    // ================ Настройки упаковки ================

    // 34 бита для timestamp: покрытие ~544 лет в секундах
    private static final int TIMESTAMP_BITS = 34;
    private static final int SEQUENCE_BITS = 30;

    static {
        if (TIMESTAMP_BITS + SEQUENCE_BITS != 64) {
            throw new IllegalStateException("Bit allocation must sum to 64");
        }
    }

    private static final long SEQUENCE_MASK = (1L << SEQUENCE_BITS) - 1;

    // ================ Упаковка/распаковка ================

    public static long of(long timestampSeconds, int sequence) {
        if (timestampSeconds < 0 || timestampSeconds >= (1L << TIMESTAMP_BITS)) {
            throw new IllegalArgumentException("Timestamp out of range");
        }
        if (sequence < 0 || sequence > SEQUENCE_MASK) {
            throw new IllegalArgumentException("Sequence out of range");
        }
        return (timestampSeconds << SEQUENCE_BITS) | (sequence & SEQUENCE_MASK);
    }

    public static long getTimestampSeconds(long raw) {
        return raw >>> SEQUENCE_BITS;
    }

    public static int getSequence(long raw) {
        return (int) (raw & SEQUENCE_MASK);
    }

    public static String toString(long raw) {
        return getTimestampSeconds(raw) + "-" + getSequence(raw);
    }

    // ================ Централизованный генератор ================

    private static final class Generator {
        private long lastTimestamp = -1;
        private int sequence = 0;

        public synchronized long next() {
            final long now = System.currentTimeMillis() / 1000;

            if (now < 0 || now >= (1L << TIMESTAMP_BITS)) {
                throw new IllegalStateException("Current time out of range");
            }

            if (now != lastTimestamp) {
                lastTimestamp = now;
                sequence = 0;
            } else {
                if (sequence == SEQUENCE_MASK) {
                    throw new IllegalStateException("Too many keys generated in one second");
                }
                sequence++;
            }

            return TimeBasedUniqueKey.of(now, sequence);
        }
    }

    private static final Generator GLOBAL_GENERATOR = new Generator();

    public static long generate() {
        return GLOBAL_GENERATOR.next();
    }

    // ================ Вспомогательные «статические классы» ================

    public static final class Info {
        private Info() {}

        public static String getName() {
            return "Time-Based Unique Key";
        }

        public static String getNameWithBrackets() {
            return "[" + getName() + "]";
        }

        public static String getShortName() {
            return "TBUK";
        }

        public static String getShortNameWithBrackets() {
            return "[" + getShortName() + "]";
        }
    }

    public static long getTBUK(final Entity entity) {
        final EntityDataProvider provider = EntityDataProvider.getProvider(entity);
        return provider.getTBUK();
    }
}