package com.purplerupter.bacchanalianmobs.raid.executing.spawn;

import com.purplerupter.bacchanalianmobs.raid.config.object.RaidMobSpawn;
import com.purplerupter.bacchanalianmobs.raid.config.utils.EnumSpawnType;
import net.minecraft.block.Block;
import net.minecraft.block.BlockLiquid;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;
import static com.purplerupter.bacchanalianmobs.aiutils.positionfinder.utils.BlockPosFinderUtils.getNearbyPos;

public class FindFreeSpaceToSpawn {

    public static final List<Short> CAVE_DIMENSION_IDS = Arrays.asList((short) 10);

    private static final int failedAttemptsToWaterFallback = 40;
    private static final int failedAttemptsToIgnoreLightLevel = 30;
    private static final int failedAttemptsCanSeeSkyInCave = 40;

    // Кэшировать хорошие места для спавна, чтобы потом не искать их заново
    private static final List<CachedSpawnSpot> cachedPosList_surface = new ArrayList<>();
    private static final List<CachedSpawnSpot> cachedPosList_cave = new ArrayList<>();
    private static final List<CachedSpawnSpot> cachedPosList_water = new ArrayList<>();
    private static final List<CachedSpawnSpot> cachedPosList_air = new ArrayList<>();

    public static BlockPos findFreeSpaceToSpawn(World world, EntityPlayer player,
                                                RaidMobSpawn config, Class<? extends Entity> entityClass) {

        short dimension = (short) world.provider.getDimension();

        int surfaceFailedAttempts = 0;
        int lightFailedAttempts = 0;
        int seeSkyFromCaveFailedAttempts = 0;

        boolean waterFallback = false;

        try {

            // Размер хитбокса сущности
//            Entity entity = entityClass.getConstructor(new Class[]{World.class}).newInstance(world);
            if (entityClass == null) {
                throw new IllegalStateException("entityClass is null!");
            }
//            Entity entity = entityClass.getConstructor(new Class[]{World.class}).newInstance(world);
            Entity entity = entityClass.getConstructor(World.class).newInstance(world);
            // TODO мобы с множеством связанных хитбоксов (как ендер дракон) - нужно ли обрабатывать их отдельно???
            AxisAlignedBB collision = entity.getEntityBoundingBox();
            if (debug) { System.out.println("Entity: " + entity + " || Collision box: " + collision); }
            int collisionSizeX = getActualCollision((float) collision.maxX - (float) collision.minX);
            int collisionSizeY = getActualCollision((float) collision.maxY - (float) collision.minY);
            int collisionSizeZ = getActualCollision((float) collision.maxZ - (float) collision.minZ);
            if (debug) { System.out.println("Actual box size: " + collisionSizeX + ", " + collisionSizeY + ", " + collisionSizeZ); }

            for (int tries = 0; tries < 500; tries++) { // TODO количество попыток из конфига
//                BlockPos tryPos = new BlockPos(tryX, yToUse, tryZ);
                BlockPos tryPos = null;

                int tryX = getNearbyPos(player.posX, config, world.rand);
                int tryY = getNearbyPos(player.posY, config, world.rand, true);
                int tryZ = getNearbyPos(player.posZ, config, world.rand);

                int surfaceLevel = world.getHeight(tryX, tryZ);
//                surfaceLevel--; // patch TODO why??
                int yToUse;
                if (CAVE_DIMENSION_IDS.contains(dimension)) { // TODO hardcoded dimension ID. In modding, there are another cave dimensions too!
                    yToUse = tryY; // No actual surface in The Beneath
                } else {
                    yToUse = surfaceLevel;
                }

                boolean occupiedAlreadyChecked = false;

//                boolean requireSolidGround = true;
//                if (config.spawnType == EnumSpawnType.WATER || config.spawnType == EnumSpawnType.AIR) {
//                    requireSolidGround = false;
//                }

                boolean caveSpawn = false;
                if (CAVE_DIMENSION_IDS.contains(dimension)) {
                    caveSpawn = true;
                }

                if (config.spawnType == EnumSpawnType.GROUND && waterFallback) {
                    if (debug) { System.out.println("Fallback from " + EnumSpawnType.GROUND.name() + " to " + EnumSpawnType.WATER.name()); } // TODO spam debug
                    config.spawnType = EnumSpawnType.WATER;
                }

                if (config.spawnType == EnumSpawnType.GROUND && !CAVE_DIMENSION_IDS.contains(dimension)) {
                    if (player.posY + 10 > surfaceLevel) {
                        // >= surface level, so use surface
                        yToUse = surfaceLevel + 1;
                    } else {
                        // < surface level, so use cave
                        yToUse = tryY;
                        caveSpawn = true;
                    }
                } else if (config.spawnType == EnumSpawnType.CAVE || CAVE_DIMENSION_IDS.contains(dimension)) {
                    // cave spawn type or cave dimension, so use cave
                    yToUse = tryY;
                    caveSpawn = true;

                } else if (config.spawnType == EnumSpawnType.WATER) {
                    yToUse = tryY;
                    BlockPos pos = new BlockPos(tryX, yToUse, tryZ);

                    if (!isWaterSurface(world, pos)) {
                        pos = goToTheWaterSurface(world, pos);
                    }
                    if (pos == null) {
                        if (debug) { System.out.println("Something went wrong with getting the matched Y of a BlockPos to "
                                + EnumSpawnType.WATER.name() + " spawn"); }
                        continue;
                    }

                    // Достаточно ли блоков воды снизу (учитывая размер хитбокса и дополнительное место)
//                    if (!freeSpaceInArea(world, new BlockPos(tryX, yToUse, tryZ), false, config.strictSpaceCheck, (byte) 2,
                    if (!freeSpaceInArea(world, new BlockPos(tryX, yToUse, tryZ), config.passibleBlocksAreBanned, config.strictSpaceCheck, (byte) 2,
                            config.extraSpace, collisionSizeX, collisionSizeY, collisionSizeZ)) {
                        continue;
                    }
//                    // Достаточно ли блоков воздуха сверху (проверка будет выполнена кодом ниже)
//                    if (!freeSpaceInArea(world, new BlockPos(tryX, yToUse, tryZ), false, (byte) 3,
//                            config.extraSpace, collisionSizeX, collisionSizeY, collisionSizeZ)) {
//                        continue;
//                    }

                    tryPos = pos;
                    occupiedAlreadyChecked = true;

                } else if (config.spawnType == EnumSpawnType.AIR) {
                    yToUse = tryY;
                }

                if (tryPos == null) {
                    tryPos = new BlockPos(tryX, yToUse, tryZ);
                }

                // Мобы не должны спавниться в пустоте
                if (config.spawnType != EnumSpawnType.AIR) {
                    if (isVoidEnvironment(world, tryPos)) {
                        continue;
                    }
                }

                // Запрещено спавнить мобов на воде, если нужно спавнить их на поверхности
                if ( (config.spawnType == EnumSpawnType.GROUND || config.spawnType == EnumSpawnType.CAVE)
                        && world.getBlockState(tryPos.down()).getMaterial() == Material.WATER) {
                    surfaceFailedAttempts++;
                    continue;
                }
                // Откат к водному спавну, если наземный не удался (если остров в океане)
                if (surfaceFailedAttempts > failedAttemptsToWaterFallback) {
                    if (debug) { System.out.println("Too many failed attempts for surface spawn." +
                            "Fallback to water spawn."); }
                    waterFallback = true;
                    continue;
                }

                if (!occupiedAlreadyChecked) {
                    // первостепенная проверка коллизии
                    if (world.getBlockState(tryPos).causesSuffocation()) {
                        continue;
                    }
                    // лава тоже непригодна для спавна
                    if (world.getBlockState(tryPos).getMaterial() == Material.LAVA && !entity.isImmuneToFire()) {
                        continue;
                    }
                    // TODO
//                  // Моб не должен спавниться внутри жидкости. Иначе мобы будут спавниться внутри подземных озёр, нефтяных карманов
//                  // С другой стороны, игроки могут злоупотреблять этим запретом, заливая пещеры водой (для лавы это будет не абуз, а испытание)
//                  if (world.getBlockState(tryPos).getMaterial().isLiquid()) {
//                      continue;
//                  }

                    if (caveSpawn) {
                        if (world.canSeeSky(tryPos)) {
                            if (seeSkyFromCaveFailedAttempts >= failedAttemptsCanSeeSkyInCave) {
                                if (debug) { System.out.println("Too many fails caused by cave block can see the sky. Ignore this rule"); }
                            } else {
                                if (debug) { System.out.println("Can see the sky from that pos. This is baned case for the cave spawn"); }
                                seeSkyFromCaveFailedAttempts++;
                                continue;
                            }
                        }

                        // Большие пещеры с высоким потолком - это большие полости воздуха.
                        // Но пещерный спавн должен происходить на полу пещеры, а не где-то между потолком и полом
                        // Блоки без коллизии (паутина, мелкая растительность) так же не являются надёжным полом
                        if ( world.getBlockState( tryPos.down(1) ).getCollisionBoundingBox(world, tryPos) == null
                                && world.getBlockState( tryPos.down(2) ).getCollisionBoundingBox(world, tryPos) == null
                                && world.getBlockState( tryPos.down(3) ).getCollisionBoundingBox(world, tryPos) == null ) {
                            if (debug) { System.out.println("tryPos: " + tryPos + " is too high above the ground (the ceilings in this cave are too high)!"); }
                            // TODO использовать всегда, чтобы мобы спавнились ровно на полу, а не чуть выше
                            tryPos = goDownToTheFloor(world, tryPos);
                        }
                    }

                    if (tryPos == null) {
                        if (debug) { System.out.println("tryPos is null"); }
                        continue;
                    }

                    // важен не только сам выбранный блок, но и блоки вокруг него в указанном размере (хитбокс сущности + дополнительное пространство из конфига)
                    if (!freeSpaceInArea(world, tryPos, config.passibleBlocksAreBanned, config.strictSpaceCheck, (byte) 1,
                            config.extraSpace, collisionSizeX, collisionSizeY, collisionSizeZ)) {
                        continue;
                    }
                }

                // Проверить уровень освещённости
//                boolean lawfulLightLevel = world.getLight(tryPos) <= 7;
                boolean lawfulLightLevel = world.getBlockState(tryPos.down()).canEntitySpawn(entity);

                if (!lawfulLightLevel && lightFailedAttempts >= failedAttemptsToIgnoreLightLevel) {
                    if (debug) { System.out.println("Too many fails caused by too high light level. Light level ignored."); }
                    lightFailedAttempts = 0;
                    // TODO сделать что-то дальше
                    tryPos = getSpawnSpotFromCache(dimension, false, config.spawnType, world.rand);
                    if (tryPos == null) {
                        continue;
                    }

                } else if (!lawfulLightLevel) {
                    if (debug) { System.out.println("tryPos is: " + tryPos); }
//                    if (debug) { System.out.println("Light level is more than 7. It is: " + world.getLight(tryPos)); }
                    if (debug) { System.out.println("This entity cannot spawn here due to light level"); }
                    lightFailedAttempts++;
                    cacheSpawnSpot(dimension, tryPos, lawfulLightLevel, config.spawnType); // Тоже кэшировать
                    continue;

                } else {
                    // Кэшировать хорошие позиции спавна в пещерах
                    cacheSpawnSpot(dimension, tryPos, lawfulLightLevel, config.spawnType);
                }

                if (debug) { System.out.println("The final pos is: " + tryPos); }
                return tryPos;
            }

            player.sendMessage(new TextComponentString("Unable to find any good spawn position for this raid mob!"));
            return null;
        }

        catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

//    private static int getNearbyPos(double startPos, RaidMobSpawn config, Random random) {
//        return getNearbyPos(startPos, config, random, false);
//    }

    private static boolean isVoidEnvironment(World world, BlockPos pos) {
        if (world.getBlockState(pos).getMaterial() == Material.AIR) {
            if (world.getBlockState(pos.down(1)).getMaterial() == Material.AIR) {
                if (world.getBlockState(pos.down(2)).getMaterial() == Material.AIR) {
                    return true;
                }
            }
        }
        return false;
    }

//    private static int getNearbyPos(double startPos, RaidMobSpawn config, Random random, boolean yMode) {
//        int pos = getRandomShift(startPos, config.maximumDistance, config.minimumDistance, random);
//        if (yMode) {
//            if (pos < 0 || pos > 255) {
//                int triesLeft = 120;
//                while ( (pos < 0 || pos > 255) && triesLeft > 0 ) {
//                    triesLeft--;
//                    pos = getRandomShift(startPos, config.maximumDistance, config.minimumDistance, random);
//                }
//                if (triesLeft <= 0 && (pos < 0 || pos > 255)) {
//                    System.out.println("ERROR! The attempt limit has been reached" +
//                            ", but it was still not possible to find a random position within the vertical boundary of the world!");
//                }
//            }
//        }
//        return pos;
//    }

//    private static int getRandomShift(double startPos, int max, int min, Random random) {
//        return MathHelper.floor(startPos) + (min + 1)
//                + ( random.nextInt(max - min) * (random.nextBoolean() ? 1 : -1) );
//    }

    private static int getActualCollision(float collisionRaw) {
        return (int) collisionRaw +
                (collisionRaw % (int) collisionRaw >= 0.5 ? 1 : 0);
    }

    private static boolean freeSpaceInArea(World world, BlockPos pos, boolean passibleBlocksAreBanned, boolean strictSpaceCheck, byte mode,
                                           byte extraSpace, int sizeX, int sizeY, int sizeZ) {
        int radiusX = 0;
        int radiusY = 0;
        int radiusZ = 0;

        int errorThreshold = strictSpaceCheck ? 0 : freeSpaceErrorThreshold(extraSpace, sizeX, sizeY, sizeZ);
        int totalErrorsCount = 0;

        while (radiusX <= (sizeX / 2) + extraSpace || radiusY <= (sizeY / 2) + extraSpace || radiusZ <= (sizeZ / 2) + extraSpace) {
            for (int y = -radiusY; y <= radiusY; y++) {
                for (int x = -radiusX; x <= radiusX; x++) {
                    for (int z = -radiusZ; z <= radiusZ; z++) {
                        BlockPos checkPos = pos.add(x, y, z);

                        if (mode == 1 || mode == 3) {
                            if (world.getBlockState(checkPos).causesSuffocation()) {
//                                System.out.println("Space is not free at " + checkPos); // TODO spam debug
                                totalErrorsCount++;
                            }
                            if (passibleBlocksAreBanned) {
//                                if (isPassibleBlock(world.getBlockState(checkPos))) {
                                if (isPassibleBlock(world, checkPos, world.getBlockState(checkPos))) {
//                                    System.out.println("Space is not free (Passible block banned) at " + checkPos); // TODO spam debug
                                    totalErrorsCount++;
                                }
                            }

                        } else if (mode == 2) { // Проверка воды
                            if (world.getBlockState(checkPos).getMaterial() != Material.WATER) {
//                                System.out.println("Not-water block detected at " + checkPos); // TODO spam debug
                                totalErrorsCount++;
                            }
                        }

                        if (totalErrorsCount > errorThreshold) {
//                            System.out.println("Too many occupied blocks: " + totalErrorsCount + " (threshold: " + errorThreshold + ")"); // TODO spam debug
                            return false;
                        }
                    }
                }
            }

            // Расширение области
            if (mode == 2) {
                radiusY--; // Уменьшаем, т.к. вода проверяется вниз
            } else {
                radiusY++; // Расширение вверх
            }

            if (radiusY > (sizeY / 2) + extraSpace) {
                radiusX++;
                radiusZ++;
            }
        }

        return true;
    }


//    private static boolean isPassibleBlock(IBlockState state) {
    // TODO перенести в общий класс, ООП. Или разные методы будут отличаться в деталях?
    private static boolean isPassibleBlock(World world, BlockPos pos, IBlockState state) {
        // Имеется в виду - является ли этот блок проходимым, но не полностью свободным
        Block block = state.getBlock();

        // 1. Проверка на воздух
        if (block == Blocks.AIR) {
            return false;
        }

        // 2. Проверка на жидкость
        if (block instanceof BlockLiquid) {
//            return false;
            return true;
        }

        // 3. Проверка, является ли блок "проходимым" (неполным)
        if (!state.isFullBlock() || !state.isOpaqueCube()) {
            if (block == Blocks.ICE || block == Blocks.FROSTED_ICE || block == Blocks.PACKED_ICE) // TODO bruh
                return false;
            return true;
        }

//        // 4. Проверка на проходимость с учетом столкновений (для лестниц, лиан, цветов)
//        if (block.canCollideCheck(state, false)) {
//            return true;
//        }
        AxisAlignedBB collisionBox = state.getCollisionBoundingBox(world, pos);
//        if (collisionBox == null || collisionBox.maxY - collisionBox.minY < 1.0) {
        if (collisionBox == null || collisionBox.maxY - collisionBox.minY < 0.68) {
            return true; // Блок не занимает всю клетку и считается проходимым
        }

        if (state.getMaterial().isReplaceable()) {
            return true; // Снег, трава, цветы - проходимые, но замедляющие
        }

        // Если блок не попал под предыдущие условия, он считается непрозрачным препятствием
        return false;
    }

    private static int freeSpaceErrorThreshold(byte extraSpace, int sizeX, int sizeY, int sizeZ) {
        /**
         * Если для спавна нужна слишком большая область, вероятно, некоторая часть блоков в этой области может быть занята без негативных последствий
         */

        int percent = 0;
        int percentExtraSpace = 0;

        int basicPercent = 25; // TODO from config
        float elongatedMultiplierBasic = 1.5F;
        int basicPercentExtraSpace = 35; // TODO from config
        float elongatedMultiplierExtra = 1.8F;

        int maximumNormalMobHeight = 3;
        int standardMobHeight = 2;
        float multPerWideLevel = 1.12F;

        int bigMobStartsFromXZ = 3;
        int giantMobStartsFromXZ = 6;

        int horizontalLayer = (sizeX + (extraSpace * 2)) * (sizeZ + (extraSpace * 2));
        float averageSideSize = (sizeX + sizeZ) / 2F;

        float widthToHeightFactor = sizeY / averageSideSize; // норма для обычного гуманоидного моба - от 2 до 3
//        float widthToHeightInvert = averageSideSize / sizeY;

        boolean oneOfElongatedMethodsProcessed = false;

        // Если моб высокий и вытянутый - каждый "лишний" блок близкий к краям большой горизонтальной области будет оказывать большее влияние на конечный результат
        if (sizeY > maximumNormalMobHeight && widthToHeightFactor > 2.5F) {
            float tempResult = 1F;
            float tempResultExtra = 1F;
            tempResult *= multPerWideLevel;
            tempResultExtra *= multPerWideLevel;
//            for (int i = 0; i < sizeY + maximumNormalMobHeight; i++) { // TODO sizeY + maximumNormalMobHeight - что это за хуйня?
            for (int i = 0; i < sizeY; i++) {
                tempResult *= multPerWideLevel;
                tempResultExtra *= multPerWideLevel;
            }
            percent = (int) tempResult;
            percentExtraSpace = (int) tempResultExtra;

            oneOfElongatedMethodsProcessed = true;
            if (debug) { System.out.println("Percent: " + percent + " || percent (extra space): " + percentExtraSpace); }
            percent = processOutOfRange(percent);
            percentExtraSpace = processOutOfRange(percentExtraSpace);
        }

        if (!oneOfElongatedMethodsProcessed) {
            // Если размер моба неравномерный и одна сторона сильно длиннее других, значит, для этого моба порог занятых блоков может быть выше
            boolean elongated = widthToHeightFactor > 3 || widthToHeightFactor < 0.6F;
            if (debug) { System.out.println("Elongated? " + elongated); }
            if (elongated) {
                percent = (int) (basicPercent * (elongated ? elongatedMultiplierBasic : 1));
                percentExtraSpace = (int) (basicPercentExtraSpace * (elongated ? elongatedMultiplierExtra : 1));

                oneOfElongatedMethodsProcessed = true;
                if (debug) { System.out.println("Percent: " + percent + " || percent (extra space): " + percentExtraSpace); }
                percent = processOutOfRange(percent);
                percentExtraSpace = processOutOfRange(percentExtraSpace);
            }
        }

        if (!oneOfElongatedMethodsProcessed && (percent == 0 || percentExtraSpace == 0)) {
            if (percent == 0)
                percent = basicPercent;
            if (percentExtraSpace == 0)
                percentExtraSpace = basicPercentExtraSpace;
            if (debug) { System.out.println("INIT WITHOUT ANY MULTIPLIER"); }
            if (debug) { System.out.println("Percent: " + percent + " || percent (extra space): " + percentExtraSpace); }
            percent = processOutOfRange(percent);
            percentExtraSpace = processOutOfRange(percentExtraSpace);
        }

        // Если моб большой или гигантский, ему нужно больше свободных блоков (меньше процент погрешности)
        // TODO hardcoded values
        boolean bigMob = false;
        boolean giantMob = false;
//        if (horizontalLayer >= (giantMobStartsFromXZ + 2) * (giantMobStartsFromXZ + 2)) {
        if (horizontalLayer >= (giantMobStartsFromXZ + 1) * (giantMobStartsFromXZ + 1)) {
            if (debug) { System.out.println("Giant mob size"); }
            giantMob = true;
            percent = (int) (percent * 0.64F);
            percentExtraSpace = (int) (percentExtraSpace * 0.75F);
//        } else if (horizontalLayer >= (bigMobStartsFromXZ + 2) * (bigMobStartsFromXZ + 2)) {
        } else if (horizontalLayer >= (bigMobStartsFromXZ + 1) * (bigMobStartsFromXZ + 1)) {
            if (debug) { System.out.println("Big mob size"); }
            bigMob = true;
            percent = (int) (percent * 0.72F);
            percentExtraSpace = (int) (percentExtraSpace * 0.82F);
        }

        if (debug) { System.out.println("Percent: " + percent + " || percent (extra space): " + percentExtraSpace); }
        percent = processOutOfRange(percent);
        percentExtraSpace = processOutOfRange(percentExtraSpace);

//        boolean outOfRange = percent >= 100 || percentExtraSpace >= 100;
//        if (outOfRange) {
//            if (debug) { System.out.println("OUT OF RANGE"); }
//            if (debug) { System.out.println("Percent: " + percent + " || percent (extra space): " + percentExtraSpace); }
//            if (percent >= 100)
//                percent = (int) (percent * 0.9F);
//            if (percentExtraSpace >= 100)
//                percentExtraSpace = (int) (percentExtraSpace * 0.9F);
//        }
//        if (debug) { System.out.println("PROCESSED"); }
//        if (debug) { System.out.println("Percent: " + percent + " || percent (extra space): " + percentExtraSpace); }

        int boxSize = sizeX * sizeY * sizeZ;
        int extraBoxSize = ( (sizeX + (extraSpace * 2)) * (sizeY + extraSpace) * (sizeZ + (extraSpace * 2)) )
                - boxSize
                - (giantMob || bigMob ? 8 : 0); // corners are overrated for large boxes
        if (debug) { System.out.println("Box size: " + boxSize + " || extra space size: " + extraBoxSize); }

        int result = (int) (boxSize / 100F * percent) + (int) (extraBoxSize / 100F * percentExtraSpace);
        if (debug) { System.out.println("The total number of blocks that can be occupied in this area" +
                "while still maintaining valid spawn: " + result); }
        return result;
    }

    private static int processOutOfRange(int number) {
        if (number > 90) { // not actually out of range, but almost true in this context
            int newnumber = (int) (number * 0.9F);
            if (debug) { System.out.println("Processed! Now it is: " + newnumber); }
            return newnumber;
        }
        return number;
    }

    private static BlockPos goDownToTheFloor(World world, BlockPos pos) {
        for (int i = pos.getY() - (3 + 1); i >= 0; i--) {
//            if (world.getBlockState(pos).getMaterial() != Material.AIR) {
            if (world.getBlockState(pos).getCollisionBoundingBox(world, pos) != null) {
                // Возможная ситуация: дырка в полу, слишком узкая и глубокая чтобы там заспавнился моб
                // '.up' так как опускаясь вниз, код ищет блок пола, но нужна позиция на уровне пола
                if (isFreeSpaceNearby(world, pos.up())) {
                    return pos.up();
                }
            }
            pos = pos.down();
        }
        return null;
    }

    private static boolean isFreeSpaceNearby(World world, BlockPos pos) {
        if (world.getBlockState(pos.north()).causesSuffocation()) return false;
        if (world.getBlockState(pos.north().east()).causesSuffocation()) return false;
        if (world.getBlockState(pos.north().west()).causesSuffocation()) return false;
        if (world.getBlockState(pos.south()).causesSuffocation()) return false;
        if (world.getBlockState(pos.south().east()).causesSuffocation()) return false;
        if (world.getBlockState(pos.south().west()).causesSuffocation()) return false;
        if (world.getBlockState(pos.east()).causesSuffocation()) return false;
        if (world.getBlockState(pos.west()).causesSuffocation()) return false;
        return true;
    }

    // TODO работает только с большими водоёмами в Overworld на уровне моря, не работает с подземными озёрами и модовыми водоёмами
    private static BlockPos goToTheWaterSurface(World world, BlockPos pos) {
        final int seaLevel = 63;

        // This pos is already at the water surface
        if (isWaterSurface(world, pos)) {
            return pos;
        }

        // below the water surface
        else if (pos.getY() < seaLevel) {
            for (int i = 0; pos.getY() < seaLevel; i++) {
                pos = pos.up();
                if (isWaterSurface(world, pos)) return pos;
            }
        }

        // above the water surface
        else if (pos.getY() > seaLevel) {
            for (int i = 0; pos.getY() > seaLevel; i--) {
                pos = pos.down();
                if (isWaterSurface(world, pos)) return pos;
            }
        }

        return null;
    }

    private static boolean isWaterSurface(World world, BlockPos pos) {
        return world.getBlockState(pos).getMaterial() == Material.WATER
                && world.getBlockState(pos.down()).getMaterial() == Material.WATER
                && world.getBlockState(pos.up()).getCollisionBoundingBox(world, pos) == null; // TODO более продвинутая проверка на незанятый блок
    }

    private static void cacheSpawnSpot(short dimension, BlockPos pos, boolean lawfulLightLevel, EnumSpawnType spawnType) {
        CachedSpawnSpot spot = new CachedSpawnSpot(dimension, pos, lawfulLightLevel);

        switch (spawnType) {
            case GROUND:
//                cachedPosList_surface.add(spot);
                if (!cachedPosList_surface.contains(spot))
                    cachedPosList_surface.add(spot);
                break;
            case CAVE:
//                cachedPosList_cave.add(spot);
                if (!cachedPosList_cave.contains(spot))
                    cachedPosList_cave.add(spot);
                break;
            case WATER:
//                cachedPosList_water.add(spot);
                if (!cachedPosList_water.contains(spot))
                    cachedPosList_water.add(spot);
                break;
            case AIR:
//                cachedPosList_air.add(spot);
                if (!cachedPosList_air.contains(spot))
                    cachedPosList_air.add(spot);
                break;
        }
    }

    private static BlockPos getSpawnSpotFromCache(short dimension, boolean lawfulLightLevelRequires, EnumSpawnType spawnType, Random random) {
        List<CachedSpawnSpot> cachedList = null;
        switch (spawnType) {
            case GROUND:
                cachedList = cachedPosList_surface;
                break;
            case CAVE:
                cachedList = cachedPosList_cave;
                break;
            case WATER:
                cachedList = cachedPosList_water;
                break;
            case AIR:
                cachedList = cachedPosList_air;
                break;
        }
        if (cachedList != null) {

            BlockPos pos = null;
            for (int i = 0; i < 50; i++) {
                int randomIndex = random.nextInt(cachedList.size());
                if (cachedList.get(randomIndex).dimension != dimension) continue;
                if (lawfulLightLevelRequires) {
                    if (!cachedList.get(randomIndex).lawfulLightLevel) continue;
                }
                pos = cachedList.get(randomIndex).pos;
                cachedList.get(randomIndex).countOfUses += 1;
            }
            return pos;

        } else {
            System.err.println("Something went wrong with EnumSpawnType");
            return null;
        }
    }
}