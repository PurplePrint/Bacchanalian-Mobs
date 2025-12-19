package com.purplerupter.bacchanalianmobs.aiutils.main;

public class AIConstants {
    public static final float SPEED_CALCULATION_MULTIPLIER_FLOAT = 43.17F;
    public static final double SPEED_CALCULATION_MULTIPLIER_DOUBLE = 43.17D;

    public static final float DEFAULT_MOVEMENT_SPEED_FLOAT = 1.0F;
    public static final double DEFAULT_MOVEMENT_SPEED_DOUBLE = 1.0D;

    public static final float MINECRAFT_GRAVITY_FLOAT = 0.08F;
    public static final double MINECRAFT_GRAVITY_DOUBLE = 0.08D;

    public static final byte DIRECTION_PLUS = 1;
    public static final byte DIRECTION_MINUS = -1;

    /*
    Правильно использовать minY хитбокса моба, вместо поля Entity#posY.
    И, дополнительно, я считаю нужным добавить небольшой отступ для пущей надёжности.
     */
//    public static final float ENTITY_MIN_Y_RESERVE_F = 0.003F;
//    public static final double ENTITY_MIN_Y_RESERVE_D = 0.003D;
    public static final float ENTITY_MIN_Y_RESERVE_F = 0.0001F;
    public static final double ENTITY_MIN_Y_RESERVE_D = 0.0001D;

    public static final float VERTICAL_DIRECTION_THRESHOLD_F = 0.2F;
    public static final double VERTICAL_DIRECTION_THRESHOLD_D = 0.2D;
}
