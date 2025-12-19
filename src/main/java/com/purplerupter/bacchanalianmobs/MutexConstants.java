package com.purplerupter.bacchanalianmobs;

import com.purplerupter.bacchanalianmobs.features.general.longleap.LongLeapAIMutex;

public class MutexConstants {
    public static final int LEAP_ANY_TYPE = 0b00000001000000000000000000000000;
    public static final int REACHING_AND_RELATED = 0b00000000000000000000000010000000;

    // Для ИИ задач, блокирующих движение
    public static int blockMovement() {
        return LongLeapAIMutex.LEAP_MUTEX_BITS // TODO cringe
                | LEAP_ANY_TYPE;
    }

//    public static final int BLOCK_MOVEMENT_VANILLA = 3; // Ванильные ИИ задачи используют этот mutex, чтобы блокировать движение
}