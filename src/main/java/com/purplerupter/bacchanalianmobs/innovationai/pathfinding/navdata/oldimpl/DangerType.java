package com.purplerupter.bacchanalianmobs.innovationai.pathfinding.navdata.oldimpl;

import com.purplerupter.bacchanalianmobs.aaalib.util.enumutils.SerializableEnum;

public enum DangerType implements SerializableEnum {
    NONE,
    UNKNOWN,

    /**
     * Температура
     */
    THERMAL,
    CRYO,
    INAPPROPRIATE_TEMPERATURE,

    /**
     * Физический урон
     */
    SHARP,
//    BLUNT,
    /*
    "Механический" означает - приводится в движение механизмом
     */
    SHARP_MECHANICAL,
    BLUNT_MECHANICAL,

    /**
     * Угроза здоровью
     */
    VENOM,
    VIRUS,
    BIO_HAZARD,
    WITHER, // Стандартный эффект иссушения из Minecraft
    ROT,

}