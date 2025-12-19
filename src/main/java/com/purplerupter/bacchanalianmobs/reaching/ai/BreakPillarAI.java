package com.purplerupter.bacchanalianmobs.reaching.ai;

import com.purplerupter.bacchanalianmobs.MutexConstants;
import com.purplerupter.bacchanalianmobs.aiutils.target.LawfulTarget;
import com.purplerupter.bacchanalianmobs.etc.CommonConfig;
import com.purplerupter.bacchanalianmobs.etc.datastorage.CustomMobPillarBreaking;
import com.purplerupter.bacchanalianmobs.aaalib.debug.Crash;
import com.purplerupter.bacchanalianmobs.reaching.check.PlayerPillarCheck;
import com.purplerupter.bacchanalianmobs.reaching.entity.EntityControlledFalling;
import com.purplerupter.bacchanalianmobs.reaching.main.EnumReachTargetAI;
import com.purplerupter.bacchanalianmobs.reaching.main.IReachingMethod;
import com.purplerupter.bacchanalianmobs.targetselection.ITargetAndReaching;
import net.minecraft.block.BlockFalling;
import net.minecraft.block.BlockLiquid;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAITasks;
import net.minecraft.entity.item.EntityFallingBlock;
import net.minecraft.pathfinding.Path;
import net.minecraft.pathfinding.PathPoint;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.common.util.FakePlayerFactory;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;
import static com.purplerupter.bacchanalianmobs.breakblocks.util.BlockHardness.getBlockHardness;

public class BreakPillarAI extends EntityAIBase implements IReachingMethod {

    public static final int TASK_PRIORITY = 0;

    public static final int Y_AXIS_TOLERANCE = 20;

    private final EntityLiving mob;
    private EntityLivingBase attackTarget = null;
    private final CustomMobPillarBreaking pillarBreaking;

    private final Set<Entity> entitiesOnConstruction = new HashSet<>();

//    private final Set<Entity> entitiesToVelocityBoost = new HashSet<>();
//    public static final byte VELOCITY_BOOST_TICKS = 4;
//    public static final String BOOST_TICKS = BacchanalianMobs.NBT_PREFIX + "BreakPillar_BoostTicks";

    private static final int interval = 10;

    private BlockPos firstBlock = null;
//    private int firstBlockShift = 0;
    private Set<BlockPos> blocksInPillarStructure = null;
    private Set<BlockPos> blocksInPillarStructureWhileFalling = null;
    public boolean startTaskFlag = false;
    public boolean startBreakingFlag = false;
    public boolean finishFlag = false;
    public boolean waitFlag = false;

    boolean newPathAtFirstRun = true;

    private float breakProgress;
    private int digTick;

    private int waitFallbackTimer = 20;

    private final AdvancedReachingAI reachingAI;

    public BreakPillarAI(final EntityLiving mob, final CustomMobPillarBreaking pillarBreaking, final AdvancedReachingAI reachingAI) {
        this.mob = mob;
        this.pillarBreaking = pillarBreaking;

        this.reachingAI = reachingAI;

        // Иначе моб будет каждый раз, когда достигнет целевого блока столба, идти к ближайшей от игрока точке по прямой, и так по кругу.
//        this.setMutexBits(TASK_PRIORITY);
//        this.setMutexBits(TASK_PRIORITY | MutexConstants.REACHING_AND_RELATED);
        this.setMutexBits(MutexConstants.REACHING_AND_RELATED | MutexConstants.blockMovement());
    }

    public static void startPillarBreaking(final EntityLiving mob, final Set<BlockPos> blocksInPillarStructure) {
        mob.getServer().addScheduledTask(() -> {

            if (!((ITargetAndReaching) mob).getReachingLauncher().isReachingAllowed()) {
                return;
            }
            for (final EntityAITasks.EntityAITaskEntry taskEntry : mob.tasks.taskEntries) {
                if (taskEntry.action instanceof BreakPillarAI) {
                    ((BreakPillarAI) taskEntry.action).startPillarBreaking(blocksInPillarStructure);
                    break;
                }
            }

        });
    }

//    // TODO remove debug
//    private void sendMessage(final String message) {
//        for (EntityPlayer player : this.mob.world.playerEntities) {
//            player.sendMessage(new TextComponentString(message));
//        }
//    }

    public void startPillarBreaking(final Set<BlockPos> pillarStructure) {
        this.blocksInPillarStructure = pillarStructure;

        final @Nullable BlockPos firstBlock = getFirstBlock();

        if (firstBlock == null) {
            if (debug) { System.err.println("Unable to start " + this.getClass().getSimpleName() + ": First block in this pillar structure is null!"); }
            if (CommonConfig.debugCrashGame) {
                Crash.crashGame();
            }
            return;
        }

        this.firstBlock = firstBlock;

        this.startTaskFlag = true;
        this.startBreakingFlag = false;
        this.finishFlag = false;
        this.newPathAtFirstRun = true;

//        sendMessage("Start pillar breaking!");
    }

    @Override
    public boolean shouldExecute() {
        return should();
    }

    @Override
    public boolean shouldContinueExecuting() {
        return should();
    }

    private boolean should() {
//        return this.startTaskFlag && !this.finishFlag;
        return this.startTaskFlag;
    }

    @Override
    public void updateTask() {

        if (this.mob.ticksExisted % interval == 0) {
            boolean targetIsUnreachable = isTargetUnreachable();
            if (debug) { System.out.println("Target is unreachable? " + targetIsUnreachable); }
            if (!targetIsUnreachable) {
                // Цель атаки стала досягаемой. Возможно - игрок спрыгнул со столба. Нет больше смысла ломать столб.
                resetTask();
                return;
            }
        }

        // Кэшировать цель для атаки, иначе потом моб может её потерять, и код сломается
        if (this.attackTarget == null || !this.attackTarget.isEntityAlive()) {
            if (this.mob.getAttackTarget() != null && this.mob.getAttackTarget().isEntityAlive()) {
//                sendMessage("Update target n1");
                this.attackTarget = this.mob.getAttackTarget();
            }

        } else if (this.mob.getAttackTarget() != null && this.attackTarget != null) {
            // Цель для атаки сменилась - обновить
            if (this.attackTarget.getEntityId() != this.mob.getAttackTarget().getEntityId()) {
//                sendMessage("Update target n2");
                this.attackTarget = this.mob.getAttackTarget();
            }
        }

        if (this.startBreakingFlag) {
            pillarBreakingTick();
            return;
        }

        if (needNewPath()) {
            if (debug) { System.out.println("Need a new path!"); }
            this.mob.getNavigator().tryMoveToXYZ(this.firstBlock.getX(), this.firstBlock.getY(), this.firstBlock.getZ(), 1);
        }

        // Слишком большая задержка здесь ломает эту ИИ задачу
//        if (this.mob.ticksExisted % interval + 2 == 0) {
        if (this.mob.ticksExisted % 4 == 0) {
            startBreakingCheck();
        }

    }

    private boolean isTargetUnreachable() {
        if (LawfulTarget.lawfulTarget(this.attackTarget, true)) {
//            final @Nullable Path newPathToTarget = mob.getNavigator().getPathToEntityLiving(this.mob.getAttackTarget());
            final @Nullable Path newPathToTarget = mob.getNavigator().getPathToEntityLiving(this.attackTarget);
            if (newPathToTarget == null) {
                return true;

            } else {
                final PathPoint finishPoint = newPathToTarget.getFinalPathPoint();
                if (finishPoint == null) {
                    return true;
                }
                if (this.attackTarget.getDistance(finishPoint.x, finishPoint.y, finishPoint.z) <= 2.2) {
                    // Конечная точка пути в непосредственной близости от цели - цель достижима
                    return false;
                }
            }
        }
        return true;
    }

    private boolean needNewPath() {
        // первый запуск мгновенно, оптимизация не нужна
        if (this.newPathAtFirstRun) {
            if (debug) { System.out.println("New path at first run!"); }
            this.newPathAtFirstRun = false;
            return true;
        }

        // оптимизация - выполнять проверки не каждый тик, реже
        if (this.mob.ticksExisted % interval == 0) {

            if (this.mob.getNavigator().currentPath != null) {
                // Если моб завершил текущий путь, и стоит, ждёт, но всё не может достичь цели - значит нужно идти и ломать столб, на котором расположилась цель
                if (this.mob.getNavigator().currentPath.isFinished()) {
                    PathPoint finalPathPoint = this.mob.getNavigator().currentPath.getFinalPathPoint();
                    if (finalPathPoint != null) {
                        // Если конечная цель текущего пути моба - не тот блок, который нужно ломать первым в конструкции столба - нужен новый путь к столбу
                        if (!isFinishAtTheFirstPillarBlock(finalPathPoint)) {
                            if (debug) { System.out.println("New path to new block!"); }
                            return true;
                        }
                    }
                }

            } else {
                // Нет пути? Если моб дошёл до первого блока - начать его ломать, иначе - создать новый путь
                if (!startBreakingCheck()) {
                    if (debug) { System.out.println("No path, need to create a new one!"); }
                    return true;
                }
            }

        }

        return false;
    }

    private boolean isFinishAtTheFirstPillarBlock(PathPoint pathPoint) {
        // игнорирую Y-координату, т.к. блок столбовой конструкции будет нависать над землёй
        // TODO возможные проблемы с пещерами, летающими островами, в The Beneath и прочих нестандартных случаях. Надеюсь, внедрение 'Y_AXIS_TOLERANCE' решит их
        boolean byX = pathPoint.x == this.firstBlock.getX();
        boolean byZ = pathPoint.z == this.firstBlock.getZ();
        boolean yTolerance = Math.abs(pathPoint.y - (int) Math.ceil(mob.posY)) <= Y_AXIS_TOLERANCE;
        if (debug) { System.out.println("By X? " + byX); }
        if (debug) { System.out.println("By Z? " + byZ); }
        if (debug) { System.out.println("Y tolerance? " + yTolerance); }

        boolean aaa = byX && byZ && yTolerance;
        if (debug) { System.out.println("Is finish at the first pillar block? " + aaa); }
        return aaa;
    }

    private boolean startBreakingCheck() {
        if (this.mob.getNavigator().currentPath != null) {
            // Моб подошёл к концу пути
            if (this.mob.getNavigator().currentPath.isFinished()) {
                PathPoint finishPathPoint = this.mob.getNavigator().currentPath.getFinalPathPoint();
                if (finishPathPoint != null) {
                    // Моб подошёл к первому блоку в конструкции столба
                    if (isFinishAtTheFirstPillarBlock(finishPathPoint)) {
                        // Начать ломать
                        if (debug) { System.out.println("Start breaking!"); }
                        this.startBreakingFlag = true;
                        return true;
                    } else if (debug) { System.out.println("Wrong finish"); }
                } if (debug) { System.out.println("Finish PathPoint is null"); }
            } else if (debug) { System.out.println("Current path is not finished"); }

        } else {
//            if (this.mob.getDistanceSq(this.firstBlock) <= 2.2 * 2.2) {
            if (this.mob.getDistanceSq(this.firstBlock) <= 3 * 3) {
                if (debug) { System.out.println("Close enough to first block. Start breaking!"); }
                this.startBreakingFlag = true;
                return true;
            }
            if (debug) { System.out.println("Square distance to the first block: " + this.mob.getDistanceSq(this.firstBlock)); }
            if (debug) { System.out.println("Current path is null"); }
        }

        return false;
    }

    private void pillarBreakingTick() {
//        if (debug) { System.out.println("Pillar breaking tick..."); }

        if (this.waitFlag) {

//            if (debug) { System.out.println("Waiting tick..."); }

            this.waitFallbackTimer--;
            if (this.waitFallbackTimer <= 0) {
                if (debug) { System.out.println("Stop waiting by fallback timer!"); }
                this.waitFallbackTimer = 20;
                this.waitFlag = false;
                return;
            }

            // TODO remove debug
            // Моб ожидает, пока падающий блок опустится на -1.
            // Только после этого можно будет выбрать самый подходящий (первый) блок ещё раз и продолжить ломать.
//            if (debug) { System.out.println("Waiting..."); }

            // Добавить всем сущностям искусственное движение вверх.
            // Чтобы они не падали сквозь блок. Иначе они окажутся внутри блока уровнем ниже, и будут вытолкнуты, упадут со столба.
            for (final Entity entity : this.entitiesOnConstruction) {
                if (entity.motionY < 0) {
                    // Если сущность далеко от любого падающего (опускающегося на 1 вниз) блока - ничего не делать
                    if (entity.world.getEntitiesWithinAABB(
                            EntityControlledFalling.class,
                            entity.getEntityBoundingBox().grow(0.35)
                    ).isEmpty()) {
                        continue;
                    }

                    if (this.blocksInPillarStructureWhileFalling.contains( (new BlockPos(entity)).down(2)) ) { // TODO BlockPos pool and GC
//                        entity.motionY = Math.abs(entity.motionY) * 2;
                        entity.motionY = Math.abs(entity.motionY);
                        entity.velocityChanged = true;
                    }
                }
            }

            return;
        }

        else {
            if (!this.entitiesOnConstruction.isEmpty()) {
                for (final Entity entity : this.entitiesOnConstruction) {
                    entity.motionY = 0;
                    entity.velocityChanged = true;
                }
                this.entitiesOnConstruction.clear();
            }
        }

        // Смотреть на блок, который нужно ломать
        processLook();

//        this.mob.getNavigator().clearPath(); // нужно ли?

        // Сломать блок
        blockBreakingTick();
    }

    private void processLook() {
        // TODO ИИ вращения туловища и взгляда
        this.mob.getLookHelper().setLookPosition(
                this.firstBlock.getX() + 0.5,
                this.firstBlock.getY() + 0.75,
                this.firstBlock.getZ() + 0.5,
                this.mob.rotationYaw, this.mob.rotationPitch
        );
    }

    private void blockBreakingTick() {
//        if (debug) { System.out.println("blockBreakingTick..."); }
        // Сломать первый (наиболее удобный) блок из конструкции столба
        // TODO копипаста из основного класса копания блоков
        final IBlockState blockState = this.mob.world.getBlockState(this.firstBlock);
        final float blockHardness = getBlockHardness(this.mob, this.mob.world, this.firstBlock);
        if (blockHardness > 0) {
            float progressPerTick = 1.0f;
//            progressPerTick /= diggingSpeed; // TODO новый аргумент в конфиге
            progressPerTick /= 50;
            this.breakProgress += progressPerTick;
            if (debug) { System.out.println("digTick: " + this.digTick + ", breakProgress: " + this.breakProgress + ", blockHardness: " + blockHardness); }

            if (this.breakProgress >= 1.0f) {
                if (debug) { System.out.println("Block broken!"); }

                this.mob.world.destroyBlock(this.firstBlock, false);

                // TODO Ограничить доступные для ломания блоки по их твердости и по силе моба (и его инструмента)
//                if (this.canHarvest(this.destroyer, this.blockPos, this.toolRequires) && this.world instanceof WorldServer) {
                if (true && this.mob.world instanceof WorldServer) {
                    final FakePlayer player = FakePlayerFactory.getMinecraft((WorldServer)this.mob.world);
                    player.setHeldItem(EnumHand.MAIN_HAND, this.mob.getHeldItem(EnumHand.MAIN_HAND));
                    TileEntity tile = this.mob.world.getTileEntity(this.firstBlock);
                    blockState.getBlock().harvestBlock(this.mob.world, player, this.firstBlock, blockState, tile, player.getHeldItem(EnumHand.MAIN_HAND));
                }

                afterABrokenBlock();

                intermediateBreakingReset();

            } else if (this.digTick % 20 == 0) { // Каждые 20 тиков проигрывать звук и показывать прогресс
                this.mob.world.playSound(null, this.firstBlock, blockState.getBlock().getSoundType(blockState, this.mob.world, this.firstBlock, this.mob).getHitSound(), SoundCategory.BLOCKS, 1.0f, 1.0f);
                this.mob.swingArm(EnumHand.MAIN_HAND);
                this.mob.world.sendBlockBreakProgress(this.mob.getEntityId(), this.firstBlock, (int)(this.breakProgress * 10.0f));
            }

        } else { if (debug) { System.out.println("Error! The block hardness is less than 0! It's: " + blockHardness); } }
    }

    private void afterABrokenBlock() {
        if (!this.attackTarget.isEntityAlive()) {
            resetTask(); // нужно ли?
            return;
        }

        // Игрок мог добавить или убрать блоки из конструкции столба - обновить список
        boolean continueWork = updatePillarStructure();
        if (!continueWork) {
            resetTask(); // нужно ли?
            return;
        }

        // Найти всех сущностей, которые стоят на конструкции столба. Позже, для них будет исправлена проблема с падением внутрь нижнего блока и выталкиванием.
        for (final BlockPos blockPos : this.blocksInPillarStructure) {
            if (!isEmptySpace(this.mob.world, blockPos.up())) {
                continue;
            }
            AxisAlignedBB area = new AxisAlignedBB(blockPos);
            area = area.expand(0, 1, 0); // TODO проверить правильность написания
            this.entitiesOnConstruction.addAll(
                    this.mob.world.getEntitiesWithinAABB(Entity.class, area)
            );
        }

        if (this.blocksInPillarStructureWhileFalling == null) {
            this.blocksInPillarStructureWhileFalling = new HashSet<>(this.blocksInPillarStructure);
        } else {
            this.blocksInPillarStructureWhileFalling.addAll(this.blocksInPillarStructure);
        }

        // Некоторые блоки обрушаются
        processFallingBlocks();

        // Остальные блоки проседают на Y -= 1
        shiftPillarDown(mob.world, blocksInPillarStructure, blocksInPillarStructureWhileFalling, this.firstBlock, this);

        if (isEmptySpace(this.mob.world, this.firstBlock)) {
            // Первый блок был сломан, на его месте пустота. Блок выше уже начал падать, но ещё не успел занять нужное место.
            // До той поры, вероятно - поиск блока выдаст тот же самый BlockPos, но там пусто, и задача сломается.
            if (debug) { System.out.println("Empty space!"); }
            startWaitToFirstBlockFall();
            return;

        } else {
            // Найти новый наиболее подходящий блок для ломания
            this.firstBlock = getFirstBlock();
            if (debug) { System.out.println("Now first block pos is: " + this.firstBlock); }
        }

        // Структура частично разрушена. Изменилась, значит - обновить.
        // На самом деле, это бесполезный вызов: с падающими блоками, список блоков в структуре всегда будет пустым после вызова
//        updatePillarStructure();
    }

    private void intermediateBreakingReset() {
        this.breakProgress = 0;
    }

    private boolean updatePillarStructure() {
        this.mob.setAttackTarget(this.attackTarget); // Иначе моб может потерять цель для атаки, и тогда код сломается

        this.blocksInPillarStructure = PlayerPillarCheck.playerPillarCheck(this.mob, this.attackTarget, this.pillarBreaking, true);

        if (this.blocksInPillarStructure == null) {
            if (debug) { System.err.println("NULL"); }
            if (CommonConfig.debugCrashGame) {
                Crash.crashGame();
            }
            return false;
        }

        if (this.blocksInPillarStructure.isEmpty()) {
            if (debug) { System.out.println("List of blocks in pillar structure is empty!"); }
            resetTask();
            return false;
        }

        return true;
    }

    private void processFallingBlocks() {
        final int blocksToFallCount;
        if (pillarBreaking.fallingBlocksMode == CustomMobPillarBreaking.FallingBlocksMode.NORMAL) {
            blocksToFallCount = Math.min(this.blocksInPillarStructure.size(), (int) Math.ceil(pillarBreaking.fallingBlocksAtATime));

        } else if (pillarBreaking.fallingBlocksMode == CustomMobPillarBreaking.FallingBlocksMode.RELATIVE) {
            if (pillarBreaking.fallingBlocksAtATime > 1F) {
                blocksToFallCount = this.blocksInPillarStructure.size();
            } else if (pillarBreaking.fallingBlocksAtATime < 0F) {
                blocksToFallCount = 0;

            } else {
                blocksToFallCount = (int) Math.ceil(this.blocksInPillarStructure.size() * pillarBreaking.fallingBlocksAtATime);
            }

        } else {
            blocksToFallCount = 0;
        }

        final Set<BlockPos> selectedBlocksToFall = new HashSet<>();

        int counter = 0;
        final long startTime = System.currentTimeMillis();
        final int fallbackTime = 10_000;

        // Select random: loop through, exclude random based on chance, add the rest
        // TODO использовать нормальный код случайного выбора
        while (counter < blocksToFallCount) {
            for (final BlockPos blockPos : this.blocksInPillarStructure) {
                if (mob.getRNG().nextInt(this.blocksInPillarStructure.size()) >= blocksToFallCount) {
                    continue;
                }

                // Без дубликатов
                if (selectedBlocksToFall.contains(blockPos)) {
                    continue;
                }

                // К сожалению, tile entity не поддерживаются
                if (mob.world.getTileEntity(blockPos) != null) {
                    continue;
                }
                final IBlockState state = mob.world.getBlockState(blockPos);
                // Пропускаем невидимые или "воздушные" блоки
                if (state.getMaterial().isReplaceable()
                        || state.getBlock().isAir(state, mob.world, blockPos)
                        || state.getBlock() instanceof BlockLiquid
                ) {
                    continue;
                }
                selectedBlocksToFall.add(blockPos);

                counter++;
                if (counter >= blocksToFallCount) {
                    break;
                }
            }
            if (System.currentTimeMillis() - startTime >= fallbackTime) {
                if (debug) { System.err.println("Fallback from stuck 'while'!"); }
                if (CommonConfig.debugCrashGame) {
                    Crash.crashGame();
                }
                break;
            }
        }

        for (final BlockPos posToFall : selectedBlocksToFall) {
            // нет смысла спавнить блок, которому некуда падать (уже находится на земле)
            /**
             * TODO дилемма - баг или фича!
             * Если эта проверка будет в цикле 'while' выше, то могут возникнуть случаи,
             * когда подходящее количество блоков для падения не может быть набрано, потому что все они устойчивые.
             * С другой стороны - это не баг, а фича:
             * Чем меньше неустойчивых блоков в конструкции, тем меньше она подвержена обрушению!
             */
            BlockPos below = posToFall.down();
            if (!BlockFalling.canFallThrough(mob.world.getBlockState(below))) {
                continue;
            }

            final IBlockState state = mob.world.getBlockState(posToFall);

            mob.world.setBlockToAir(posToFall);
            this.blocksInPillarStructure.remove(posToFall);
            this.blocksInPillarStructureWhileFalling.remove(posToFall); // Этот список для блоков, которые опустятся на 1 блок вниз за счёт падения. Падение на землю - не нужно.

            final EntityFallingBlock falling = new EntityFallingBlock(
                    mob.world,
                    posToFall.getX() + 0.5,
                    posToFall.getY() + 1,
                    posToFall.getZ() + 0.5,
                    state
            );
            falling.shouldDropItem = true;
            falling.setHurtEntities(true); // при желании — наносить урон
            falling.fallTime = 10;

            mob.world.spawnEntity(falling);
        }
    }

    private static void shiftPillarDown(
            final World world,
            final Set<BlockPos> pillarBlocks, final Set<BlockPos> blocksInPillarStructureWhileFalling,
            final BlockPos firstBlock, final BreakPillarAI task
    ) {
        if (pillarBlocks.isEmpty()) return;

        // Сортируем блоки по убыванию Y
        final List<BlockPos> sorted = new ArrayList<>(pillarBlocks);
        sorted.sort((a, b) -> Integer.compare(b.getY(), a.getY()));

        // Сохранить в этот список позицию блока после того как он сдвинется на 1 ниже.
        blocksInPillarStructureWhileFalling.removeAll(pillarBlocks);
        for (final BlockPos blockPos : sorted) {
            blocksInPillarStructureWhileFalling.add(blockPos.down());
        }

        // Сдвигаем блоки вниз
        for (final BlockPos blockPos : sorted) {
            // Этот код не нужен - с ним вышестоящие блоки останутся висеть в воздухе (на старом BlockPos), потому что перед падением, под ними был твёрдый блок
//            BlockPos below = blockPos.down();
//            if (!BlockFalling.canFallThrough(world.getBlockState(below))) {
//                continue;
//            }

            IBlockState state = world.getBlockState(blockPos);
            TileEntity tile = world.getTileEntity(blockPos);
            // Тайл-ентити слишком запарно делать падающими блоками
            // TODO а может быть, это не проблема?
            if (tile != null) {
                continue;
            }

            world.setBlockToAir(blockPos);
            pillarBlocks.remove(blockPos);

//            final EntityFallingBlock falling = new EntityFallingBlock(
            final EntityControlledFalling falling = new EntityControlledFalling(
                    world,
                    blockPos.getX() + 0.5,
                    blockPos.getY(),
                    blockPos.getZ() + 0.5,
                    state,
                    1,
                    task
            );
            falling.shouldDropItem = true;
            falling.setHurtEntities(true); // при желании — наносить урон
            falling.fallTime = 10;

            if (firstBlock.equals(blockPos.down())) {
                falling.markAsFirstBlock();
            }

            world.spawnEntity(falling);
        }

    }

    private static boolean isEmptySpace(final World world, final BlockPos pos) {
        if (world.isAirBlock(pos)) {
            return true;
        }
        IBlockState state = world.getBlockState(pos);
        if (state.getMaterial().isReplaceable() || state.getMaterial().isLiquid()) {
            return true;
        }

        return false;
    }

    private BlockPos getFirstBlock() {
        // Поиск наиболее "удобного" блока, с которого нужно начать ломать структуру столба
        BlockPos firstBlock = null;

        int heightOfFirstBlock;
        if (pillarBreaking.heightDifferenceMode == CustomMobPillarBreaking.HeightDifferenceMode.NORMAL) {
            heightOfFirstBlock = ((int) Math.ceil(mob.posY)) + (int) Math.floor(pillarBreaking.heightOfFirstBlock);

        } else if (pillarBreaking.heightDifferenceMode == CustomMobPillarBreaking.HeightDifferenceMode.RELATIVE) {
            heightOfFirstBlock = ((int) Math.ceil(mob.posY)) + (int) Math.ceil(pillarBreaking.heightOfFirstBlock * mob.height);

        } else {
            if (debug) { System.err.println("Invalid value for enum " + pillarBreaking.heightDifferenceMode.getClass().getSimpleName()
                    + ": " + pillarBreaking.heightDifferenceMode); }
            if (CommonConfig.debugCrashGame) {
                Crash.crashGame();
            }
//            heightOfFirstBlock = Integer.MIN_VALUE;
            return null;
        }
        if (debug) { System.out.println("Height of first block: " + heightOfFirstBlock); }

        boolean stop = false;
        while (!stop) {
            for (final BlockPos blockPos : this.blocksInPillarStructure) {
                if (blockPos.getY() <= heightOfFirstBlock) {
                    firstBlock = blockPos;
                    stop = true;
                    break;
                }
            }
            if (stop) {
                break;
            }

            if (debug) { System.err.println("Not a single block of suitable height!"); }
            if (CommonConfig.debugCrashGame) {
                Crash.crashGame();
                return null;
            }
            for (final BlockPos fallback : this.blocksInPillarStructure) {
                if (mob.getRNG().nextInt(100) < 25) {
                    firstBlock = fallback;
                    stop = true;
                    break;
                }
            }
        }

        return firstBlock;
    }

    public void startWaitToFirstBlockFall() {
        if (debug) { System.out.println("Start waiting!"); }
//        if (debug) {
//            for (StackTraceElement element : Thread.currentThread().getStackTrace()) {
//                System.out.println(element);
//            }
//        }
        this.waitFlag = true;
    }

    public void stopWaitToFirstBlockFall() {
        if (debug) { System.out.println("Stop waiting!"); }
        this.waitFlag = false;
    }

    private void reset() {
        this.firstBlock = null;
        this.blocksInPillarStructure = null;
        this.blocksInPillarStructureWhileFalling = null;
        this.startTaskFlag = false;
        this.startBreakingFlag = false;
        this.finishFlag = false;
        this.newPathAtFirstRun = true;
        this.waitFlag = false;
        this.entitiesOnConstruction.clear();
    }

    @Override
    public void resetTask() {
//        if (debug) { System.out.println("resetTask!"); }
        reset();
    }

    private void resetAdvancedReachingTaskState() {
        // TODO
//        this.reachingAI.resetUnreachableTargetFlag();
    }

    @Override
    public EnumReachTargetAI getVariant() {
        return EnumReachTargetAI.PILLAR_BREAKER;
    }

    @Override
    public void stopAdvancedReaching() {
        this.startTaskFlag = false;
        this.reset();
    }
}