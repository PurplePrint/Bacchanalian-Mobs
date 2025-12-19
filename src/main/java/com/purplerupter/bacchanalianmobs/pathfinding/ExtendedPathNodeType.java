package com.purplerupter.bacchanalianmobs.pathfinding;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.pathfinding.PathNodeType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public enum ExtendedPathNodeType {
    /**
     * Альтернатива для обычного PathNodeType.
     * Больше возможных значений для новой логики (например - копание), и другие приоритеты
     */

    BLOCKED(Constants.IMPASSABLE_PRIORITY),
    OPEN(Constants.NORMAL_PRIORITY),
    WALKABLE(Constants.NORMAL_PRIORITY),

    /*
    Копание
     */
//    DIGGABLE_EASY(Calculator.getAboveNormal(1.25F)),
//    DIGGABLE_EASY_NO_TOOL(Calculator.getAboveNormal(1.75F)),
//    DIGGABLE_NORMAL(Calculator.getAboveNormal(3.0F)),
//    DIGGABLE_NORMAL_NO_TOOL(Calculator.getAboveNormal(3.5F)),
//    DIGGABLE_HARD(Calculator.getAboveNormal(5.0F)),
//    DIGGABLE_HARD_NO_TOOL(Calculator.getAboveNormal(5.5F)),
    // TODO remove debug
    DIGGABLE_EASY(0.3F),
    DIGGABLE_EASY_NO_TOOL(0.3F),
    DIGGABLE_NORMAL(0.3F),
    DIGGABLE_NORMAL_NO_TOOL(0.3F),
    DIGGABLE_HARD(0.3F),
    DIGGABLE_HARD_NO_TOOL(0.3F),
//    DIGGABLE_IMPOSSIBLE(Calculator.getAboveSuperDanger(16.0F)),

    DIGGABLE_FREE(0.3F), // Небольшие пустоты в толще копаемых блоков
    DIGGABLE_FREE_HUGE(0.1F), // Большие пустоты, по которым можно ходить
    DIGGABLE_FLUID_SAFE(Calculator.getAboveDanger(5.0F)),
    DIGGABLE_FLUID_DANGER(Calculator.getAboveDanger(5.0F)),
//    DIGGABLE_OPEN(Calculator.getAboveNormal(0.3F)),
//    DIGGABLE_OPEN_HUGE(Calculator.getAboveNormal(0.1F)),
    DIGGABLE_OPEN(Constants.NORMAL_PRIORITY), // Пустое место, без твёрдой опоры, как и обычный 'OPEN', но в толще блоков

    TRAPDOOR(Constants.NORMAL_PRIORITY),
    FENCE(Constants.IMPASSABLE_PRIORITY),

    LAVA(Constants.IMPASSABLE_PRIORITY),
    WATER(Constants.DANGER_PRIORITY),

    RAIL(Constants.NORMAL_PRIORITY),

    DANGER_FIRE(Constants.DANGER_PRIORITY),
    DAMAGE_FIRE(Constants.SUPER_DANGER_PRIORITY),
    DANGER_CACTUS(Constants.DANGER_PRIORITY),
    DAMAGE_CACTUS(Constants.IMPASSABLE_PRIORITY),
    DANGER_OTHER(Constants.DANGER_PRIORITY),
    DAMAGE_OTHER(Constants.IMPASSABLE_PRIORITY),

    DOOR_OPEN(Constants.NORMAL_PRIORITY),
    DOOR_WOOD_CLOSED(Constants.IMPASSABLE_PRIORITY),
    DOOR_IRON_CLOSED(Constants.IMPASSABLE_PRIORITY);

    private final float priority;
    @Deprecated // Использовалось в старом NodeProcessor, но в новом этой логики уже нет
    private @Nullable ExtendedPathNodeType normalNodeType;

    ExtendedPathNodeType(final float priorityIn) {
        this.priority = priorityIn;
    }

    public float getPriority() {
        return this.priority;
    }

    public void setNormalNodeType(final @Nonnull ExtendedPathNodeType type) {
        this.normalNodeType = type;
    }

    public ExtendedPathNodeType getEfficientNodeType() {
        if (this.normalNodeType != null) {
            return this.normalNodeType;

        } else {
            return this;
        }
    }

    public @Nullable ExtendedPathNodeType getNormalNodeType() {
        return this.normalNodeType;
    }

    public boolean isWalkable(final boolean diggingMode) {
        if (this == WALKABLE) {
            return true;

        } else if (diggingMode) {
            return isDiggingSafe();

        } else {
            return false;
        }
    }

    public boolean isAnyDigging() {
        return this.isDiggingSafe() || this.isDiggingDanger();
    }

    public boolean isImpassable2(final float entitySpecificPriority) {
        return entitySpecificPriority == Constants.IMPASSABLE_PRIORITY;
    }

    public boolean isBarrier() {
        return this == BLOCKED
                || this == TRAPDOOR || this == FENCE
                || this == DOOR_WOOD_CLOSED || this == DOOR_IRON_CLOSED;
    }

    public boolean isDiggingSafe() {
        return this == DIGGABLE_EASY || this == DIGGABLE_EASY_NO_TOOL
                || this == DIGGABLE_NORMAL || this == DIGGABLE_NORMAL_NO_TOOL
                || this == DIGGABLE_HARD || this == DIGGABLE_HARD_NO_TOOL
                || this == DIGGABLE_FREE || this == DIGGABLE_FREE_HUGE;
    }

    public boolean isImpassable(final float entitySpecificPriority, final boolean diggingMode) {
        if (this.isWalkable(diggingMode)) {
            return false;
        }

        // TODO более продвинутая проверка непроходимости
        return entitySpecificPriority < 0F;
    }

    public boolean isDiggingDanger() {
        return this == DIGGABLE_FLUID_DANGER;
    }

    public boolean isCustomNodeType() {
        return this.isDiggingSafe() || this.isDiggingDanger();
    }

    public static ExtendedPathNodeType getDiggingNodeType(final float timeToDestroy, final boolean hasEffectiveTool) {
        // TODO точные значения
        if (timeToDestroy >= 1.0F && timeToDestroy <= 2.0F) {
            return hasEffectiveTool ? DIGGABLE_EASY : DIGGABLE_EASY_NO_TOOL;

        } else if (timeToDestroy >= 3.0F && timeToDestroy <= 5.0F) {
            return hasEffectiveTool ? DIGGABLE_NORMAL : DIGGABLE_NORMAL_NO_TOOL;

        } else {
            return hasEffectiveTool ? DIGGABLE_HARD : DIGGABLE_HARD_NO_TOOL;
        }
    }

    @Nullable
    public static ExtendedPathNodeType getFromVanilla(final @Nullable PathNodeType vanilla) {
        if (vanilla == null) {
            return null;
        }

        switch (vanilla) {
            case BLOCKED:
                return BLOCKED;
            case OPEN:
                return OPEN;
            case WALKABLE:
                return WALKABLE;
            case LAVA:
                return LAVA;
            case RAIL:
                return RAIL;
            case FENCE:
                return FENCE;
            case WATER:
                return WATER;
            case TRAPDOOR:
                return TRAPDOOR;
            case DOOR_OPEN:
                return DOOR_OPEN;
            case DAMAGE_FIRE:
                return DAMAGE_FIRE;
            case DANGER_FIRE:
                return DANGER_FIRE;
            case DAMAGE_OTHER:
                return DAMAGE_OTHER;
            case DANGER_OTHER:
                return DANGER_OTHER;
            case DAMAGE_CACTUS:
                return DAMAGE_CACTUS;
            case DANGER_CACTUS:
                return DANGER_CACTUS;
            case DOOR_IRON_CLOSED:
                return DOOR_IRON_CLOSED;
            case DOOR_WOOD_CLOSED:
                return DOOR_WOOD_CLOSED;

            default:
                return null;
        }
    }

    public static PathNodeType getVanilla(final ExtendedPathNodeType type) {
        switch (type) {
            case OPEN:
                return PathNodeType.OPEN;
            case BLOCKED:
                return PathNodeType.BLOCKED;
            case WALKABLE:
                return PathNodeType.WALKABLE;
            case FENCE:
                return PathNodeType.FENCE;
            case TRAPDOOR:
                return PathNodeType.TRAPDOOR;
            case LAVA:
                return PathNodeType.LAVA;
            case WATER:
                return PathNodeType.WATER;
            case RAIL:
                return PathNodeType.RAIL;
            case DOOR_OPEN:
                return PathNodeType.DOOR_OPEN;
            case DOOR_IRON_CLOSED:
                return PathNodeType.DOOR_IRON_CLOSED;
            case DOOR_WOOD_CLOSED:
                return PathNodeType.DOOR_WOOD_CLOSED;
            case DAMAGE_CACTUS:
                return PathNodeType.DAMAGE_CACTUS;
            case DAMAGE_FIRE:
                return PathNodeType.DAMAGE_FIRE;
            case DANGER_CACTUS:
                return PathNodeType.DANGER_CACTUS;
            case DANGER_OTHER:
                return PathNodeType.DANGER_OTHER;
            case DAMAGE_OTHER:
                return PathNodeType.DAMAGE_OTHER;
            case DANGER_FIRE:
                return PathNodeType.DANGER_FIRE;

            default:
                return null;
        }
    }

    public static final class Constants {
        public static final float NORMAL_PRIORITY = 0.0F;
        public static final float DANGER_PRIORITY = 8.0F;
        public static final float SUPER_DANGER_PRIORITY = 16.0F;
//        private static final float IMPASSABLE_PRIORITY = Float.MIN_VALUE;
        private static final float IMPASSABLE_PRIORITY = -1.0F;
    }

    private static final class Calculator {
        public static float getBelowNormal(final float amount) {
            return (Constants.NORMAL_PRIORITY - amount);
        }

        public static float getAboveNormal(final float amount) {
            return (Constants.NORMAL_PRIORITY + amount);
        }

        public static float getAboveDanger(final float amount) {
            return (Constants.DANGER_PRIORITY + amount);
        }

        public static float getAboveSuperDanger(final float amount) {
            return (Constants.SUPER_DANGER_PRIORITY + amount);
        }
    }


    public static ExtendedPathNodeType getAiPathNodeType(
            final Block block,
            final IBlockState state, final IBlockAccess world, final BlockPos pos, final @Nullable EntityLivingBase entity
    ) {
//        if (!(entity instanceof EntityLiving)) {
//            // TODO add debug
//        }
        return getAiPathNodeType(block, state, world, pos, (EntityLiving) entity);
    }

    // TODO метод небезопасный для многопотока:
    //  принимает потоконебезопасные объекты.
    //  Другие моды могут переопределяют этот метод в своих 'Block', и читать эти объекты из аргументов.
    //  Мой поиск по репозиториям на Github выдал всего 5 страниц результата. Ни в одном случае я не заметил никаких небезопасных действий.
    public static ExtendedPathNodeType getAiPathNodeType(
            final Block block,
            final IBlockState state, final IBlockAccess world, final BlockPos pos, final @Nullable EntityLiving entity
    ) {
        try {
            final PathNodeType vanilla = block.getAiPathNodeType(state, world, pos, entity);
            return getFromVanilla(vanilla);

        } catch (Exception e) {
            // TODO add debug
            return null;
        }
    }
}