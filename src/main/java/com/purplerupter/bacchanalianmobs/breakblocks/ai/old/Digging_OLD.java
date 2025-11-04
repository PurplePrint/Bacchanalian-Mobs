//package com.purplerupter.bacchanalianmobs.breakblocks.ai.old;
//
//import com.purplerupter.bacchanalianmobs.aaalib.debug.Crash;
//import com.purplerupter.bacchanalianmobs.aiutils.BlockAboveAbyss;
//import com.purplerupter.bacchanalianmobs.aiutils.target.LawfulTarget;
//import com.purplerupter.bacchanalianmobs.breakblocks.utils.CanHarvest;
//import com.purplerupter.bacchanalianmobs.etc.CommonConfig;
//import com.purplerupter.bacchanalianmobs.etc.datastorage.CustomMobBreaking;
//import net.minecraft.block.state.IBlockState;
//import net.minecraft.entity.EntityLiving;
//import net.minecraft.entity.EntityLivingBase;
//import net.minecraft.entity.ai.EntityAIBase;
//import net.minecraft.entity.ai.EntityAITasks;
//import net.minecraft.item.ItemStack;
//import net.minecraft.pathfinding.Path;
//import net.minecraft.pathfinding.PathNavigate;
//import net.minecraft.pathfinding.PathPoint;
//import net.minecraft.tileentity.TileEntity;
//import net.minecraft.util.EnumHand;
//import net.minecraft.util.SoundCategory;
//import net.minecraft.util.math.BlockPos;
//import net.minecraft.util.math.MathHelper;
//import net.minecraft.util.math.RayTraceResult;
//import net.minecraft.util.math.Vec3d;
//import net.minecraft.world.WorldServer;
//import net.minecraftforge.common.util.FakePlayer;
//import net.minecraftforge.common.util.FakePlayerFactory;
//
//import javax.annotation.Nullable;
//import java.util.ArrayList;
//import java.util.HashSet;
//import java.util.List;
//import java.util.Set;
//
//import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;
//import static com.purplerupter.bacchanalianmobs.breakblocks.utils.BlockHardness.getBlockHardness;
//import static com.purplerupter.bacchanalianmobs.breakblocks.utils.MultipliedBlockHardness.getMultipliedBlockHardness;
//
//public class Digging_OLD extends EntityAIBase
//{
//    private int debugCounter1 = 0;
//    private int debugCounter2 = 0;
//
//    private EntityLivingBase target;
//    private final EntityLiving digger;
//
//    private @Nullable Path cachedPath;
//
//    private BlockPos curBlock;
//    private int scanTick;
//    private int digTick;
//
//    private BlockPos stuckPos;
//    private final float stuckDistance = 2F; // TODO from config
//    private int stuckTick;
////    private final int ticksBeforeStart;
//    public static final int normalWaitTimeBeforeStart = 20;
//
//    // Чтобы моб смотрел в ту сторону, куда копает
////    private BlockPosExact lookPos;
//    private Vec3d lookPos;
//
//    private boolean pause;
//    private int timeout;
//    private final int ticksBetweenBreak;
//
//    private boolean updateBlockAfterPause = false;
//
//    private static final int ticksBetweenBreakDefault = 20;
//    private static final float timeMultiplierForLargeMobs = 0.85F;
//    private static final float normalMobSize = 1.0F * 2.0F;
//
//    private boolean shouldContinueCached = false;
//
//    private final CustomMobBreaking config;
//
//    private boolean diggingReachingEnabled;
//
//    public Digging_OLD(final EntityLiving digger, CustomMobBreaking configObject) {
//        this.scanTick = 0;
//        this.digTick = 0;
//        this.timeout = 0;
//        this.pause = false;
//        this.stuckPos = null;
//        this.stuckTick = 0;
//        this.digger = digger;
//        this.config = configObject;
//        this.lookPos = null;
//
//        // Нужно уменьшить интервал между копанием блоков, если моб большой: ему нужен более широкий проход (больше блоков добыть), и, скорее всего, он сильнее
//        this.ticksBetweenBreak = (int) (ticksBetweenBreakDefault / ((digger.width * digger.height / normalMobSize) * timeMultiplierForLargeMobs));
//
////        this.setMutexBits(1); // Нужно ли?
//
//        this.diggingReachingEnabled = false; // Задача активируется не сразу после назначения - только если алгоритм досягаемости посчитает нужным.
//    }
//
//    public boolean shouldExecute() {
//        if (!this.diggingReachingEnabled) {
////            System.out.println("Digging is not enabled!"); // TODO remove debug
//            return false;
//        }
//
//        if (!LawfulTarget.lawfulTarget(this.digger.getAttackTarget())) {
////            System.out.println("Target is not lawful!"); // TODO remove debug
//            return false;
//        }
//
//        // Если моб стоит вплотную к стене, за которой прячется цель, копание не начнётся. Этот блок кода решает данную проблему.
//        // TODO а нужно ли оно?
//        if (this.digger.getNavigator().noPath()) {
//            if (this.digger.getNavigator().getNodeProcessor() instanceof BetterWalkNodeProcessor_HUYNYA) {
//                if ( ((BetterWalkNodeProcessor_HUYNYA) this.digger.getNavigator().getNodeProcessor()).canBreakBlocks() ) {
//                    return validBlockForStart();
//                }
//            }
//        }
//
//        this.target = this.digger.getAttackTarget();
////        if (!LawfulTarget.lawfulTarget(this.target)) {
//        if (!suitableTarget()) {
////            System.out.println("Target is not suitable!"); // TODO remove debug
//            return false;
//        }
//
//        final PathNavigate navigator = this.digger.getNavigator();
//        final boolean customNav;
//        if (navigator instanceof BetterNavigator_HUYNYA) {
//            // Кастомный навигатор: если есть путь, значит, он может быть как обычным, так и требовать ломать стены на пути
//            customNav = true;
//
//        } else {
//            customNav = false;
//            // Обычный навигатор: если есть путь, значит можно добраться до цели без копания
//            if (!navigator.noPath()) {
////                System.out.println("Has path!"); // TODO remove debug
//                return false;
//            }
//        }
//
//        if (customNav && navigator.noPath()) { // Копание разрешено только с кастомным навигатором.
//            ((BetterWalkNodeProcessor_HUYNYA) navigator.getNodeProcessor()).startBreaking(this);
////            System.out.println("Start breaking!!!"); // TODO remove debug
//            return false; // Вот здесь непонятно: раньше это было частью логики, но после того, как я что-то поменял (единая система Достижения целей?),
//            // эта секция никогда не срабатывает. Возможно, её стоит убрать за ненадобностью.
//        }
//
//        final double dist = this.digger.getDistanceSq(this.target);
//        final double navDist = this.digger.getNavigator().getPathSearchRange();
//        if (dist < 1.0) {
////            System.out.println("Too close!"); // TODO remove debug
//            return false;
//        }
//        if (dist > navDist * navDist) {
////            System.out.println("Too far!"); // TODO remove debug
//            return false;
//        }
//
//        if (this.stuckPos == null) {
//            this.stuckPos = this.digger.getPosition();
//        }
//        if (!this.stuck()) {
//            this.stuckTick = 0;
//            this.stuckPos = null;
////            System.out.println("The mob is not stuck, digging will not be enabled!"); // TODO remove debug
//            return false;
//        }
//
////        if (++this.obsTick < this.ticksBetweenBreak) {
////        if (++this.obsTick < this.ticksBeforeStart) {
//        if (++this.stuckTick < normalWaitTimeBeforeStart) {
////            System.out.println("Need to wait to stuck!"); // TODO remove debug
//            return false;
//        }
//
////        processCurBlock();
////
////        return this.curBlock != null;
//
//        return validBlockForStart();
//    }
//
//    private boolean suitableTarget() {
//        if (!LawfulTarget.lawfulTarget(this.target)) {
//            return false;
//        }
//
//        /*
//        Летающие цели не засчитываются
//         */
//        if (this.target.isElytraFlying()) {
//            return false;
//        }
//
//        return true;
//    }
//
//    private boolean stuck() {
//        /*
//        Если моб слишком долго стоит на одном месте (или дёргается, лишь чуть-чуть сдвигаясь в сторону), значит - он застрял.
//        Нужно начать копать, чтобы продолжить путь.
//         */
//        if (Math.abs(this.digger.posX - this.stuckPos.getX()) >= this.stuckDistance) {
//            return false;
//        }
//        if (Math.abs(this.digger.posZ - this.stuckPos.getZ()) >= this.stuckDistance) {
//            return false;
//        }
//        if (Math.abs(this.digger.posY - this.stuckPos.getY()) >= this.stuckDistance) {
//            return false;
//        }
//
//        return true;
//    }
//
//    private boolean validBlockForStart() {
//        this.processCurBlock();
////        System.out.println("Valid block for start? " + this.curBlock != null); // TODO remove debug
//        return this.curBlock != null;
//    }
//
//    private void processCurBlock() {
//        this.curBlock = (
//                this.useCurBlockCondition() ? this.curBlock : this.getNextBlock()
//        );
//    }
//
//    public void enableDigging() {
//        this.diggingReachingEnabled = true;
//    }
//
//    private void disableDigging() {
//        this.diggingReachingEnabled = false;
//    }
//
//    public void startExecuting() {
////        System.out.println("Start"); // TODO remove debug
//
////        super.startExecuting(); // TODO зачем
//
////        this.digger.getNavigator().clearPath(); // TODO может быть, это не нужно?
//
//        this.stuckTick = 0;
//        this.stuckPos = null;
//        this.shouldContinueCached = true;
//
//        startBlockBreaking();
//    }
//
//    public void resetTask() {
//        System.out.println("reset"); // TODO remove debug
////        this.curBlock = null;
//        this.digTick = 0;
//        this.stuckTick = 0;
//        this.stuckPos = null;
//        this.shouldContinueCached = false;
//
////        this.softReset();
//        this.curBlock = null;
//        this.lookPos = null;
//        this.timeout = 0;
//        this.pause = false;
//
////        this.disableDigging(); // TODO нужно ли?
//
//        this.updateBlockAfterPause = false;
//
////        this.digger.getNavigator().clearPath(); // TODO совет ChatGPT в решении проблемы
//    }
//
//    public boolean shouldContinueExecuting() {
//        // TODO remove debug
//        if (true) {
//            this.debugCounter2++;
//            if (this.debugCounter2 >= 20) {
//                this.debugCounter2 = 0;
//                try {
//                    final Path currentPath = this.digger.getNavigator().currentPath;
////                    System.out.println("Current path: " + currentPath + (currentPath != null ? (
////                            " || index: " + currentPath.getCurrentPathIndex() + "/" + currentPath.getCurrentPathLength()
////                                    + " || start: " + currentPath.getPathPointFromIndex(0) + ", final: " + currentPath.getFinalPathPoint()
////                                    + ", current: " + currentPath.points[currentPath.getCurrentPathIndex()]
////                    ) : ""));
//                    System.out.println("Path is null? " + (currentPath == null));
//                } catch (Exception e) {
//                    e.printStackTrace();
//                }
//            }
//        }
//
//        if (this.digger.ticksExisted % 5 == 0) {
//            if (tryToDisableTask()) {
//                return false;
//            }
//        }
//
////        if (this.digger.ticksExisted % 5 == 0) {
//        if (this.digger.ticksExisted % 10 == 0) {
//            changeShouldContinue();
//        }
//
//        if (true) {
//            this.debugCounter1++;
//            if (this.debugCounter1 >= 20) {
//                this.debugCounter1 = 0;
//                System.out.println("Should continue cached: " + this.shouldContinueCached); // TODO remove debug
//            }
//        }
//
//        return this.shouldContinueCached;
//    }
//
//    private void changeShouldContinue() {
//        if (this.pause) {
//            // Когда ИИ задача на паузе, нет смысла запускать дальнейший код здесь, потому что 'curBlock' будет null
//            return;
//        }
//
////        if (this.updateBlockAfterPause
////                && this.curBlock == null && this.pause) {
////            // Проблема: после одного сломанного блока наступает пауза, 'curBlock' становится 'null' т.к. уже сломан,
////            // во время паузы 'shouldContinue' видит 'curBlock == null' и сбрасывает задачу.
////            // Возможно, это решение - костыль, и есть что-то получше.
////            System.out.println("Update block after pause!"); // TODO remove debug
////            this.processCurBlock();
////            this.updateBlockAfterPause = false;
////            return;
////        }
//
//        this.shouldContinueCached = this.target != null &&
//                this.curBlock != null &&
//                this.digger.getDistanceSq(this.curBlock) <= 16.0 &&
//                this.canHarvest(this.digger, this.curBlock);
//
////        System.out.println("Target not null? " + this.target != null); // TODO remove debug
////        System.out.println("Current block not null? " + this.curBlock != null); // TODO remove debug
////        if (this.digger != null && this.curBlock != null) {
////            System.out.println("Valid distance? " + (this.digger.getDistanceSq(this.curBlock) <= 16.0)); // TODO remove debug
////            System.out.println("Can harvest? " + (this.canHarvest(this.digger, this.curBlock))); // TODO remove debug
////        } else {
////            if (this.curBlock == null) {
////                System.out.println("Current block is null!"); // TODO remove debug
////            }
////        }
//    }
//
//    private boolean tryToDisableTask() {
////        System.out.println("Try to disable..."); // TODO remove debug
//        if (this.target != null) {
//            if (!this.target.isEntityAlive()) {
//                // Если цель моба-копателя умерла - задача выключается.
//                // Моб снова сможет копать, лишь когда вновь захочет настигнуть недосягаемую цель.
//                System.out.println("The target is dead, Disable task!"); // TODO remove debug
//                disableDigging();
//                return true;
//            }
//        }
//
////        System.out.println("False"); // TODO remove debug
//        return false;
//    }
//
//    private void pauseBeforeNextBreaking() {
//        this.shouldContinueCached = true; // Процесс копания приостановлен, однако задача не должна сбрасываться
//
//        this.curBlock = null;
//
//        this.digTick = 0;
//        this.timeout = 0;
//        this.pause = true;
//        this.updateBlockAfterPause = true;
//
////        // Совет ChatGPT в решении проблемы
////        if (this.suitableTarget()) {
////            // TODO контролировать, как часто вызывается поиск пути. Избегать чрезмерной нагрузки на ЦПУ.
////            this.digger.getNavigator().tryMoveToEntityLiving(this.target, this.digger.getAIMoveSpeed());
////        }
//    }
//
//    private void startBlockBreaking() {
//        // Начать копание нового блока
//
//        this.shouldContinueCached = true; // TODO нужно ли?
//
//        if (this.pause) {
//            // Перенос этого вызова чуть выше
//            if (this.digger.getNavigator().noPath()) {
//                // TODO вопрос - поместить этот вызов в 'startBlockBreaking()' или в 'pauseBeforeNextBreaking()'?
//                if (this.suitableTarget()) { // TODO излишняя проверка
//                    // TODO контролировать, как часто вызывается поиск пути. Избегать чрезмерной нагрузки на ЦПУ.
//                    this.digger.getNavigator().tryMoveToEntityLiving(this.target, this.digger.getAIMoveSpeed());
//                }
//            }
//
//            // Таймаут истёк, а значит пауза закончилась, и нужен новый 'curBlock'
//            this.processCurBlock();
//
////            // TODO вопрос - поместить этот вызов в 'startBlockBreaking()' или в 'pauseBeforeNextBreaking()'?
////            if (this.suitableTarget()) { // TODO излишняя проверка
////                // TODO контролировать, как часто вызывается поиск пути. Избегать чрезмерной нагрузки на ЦПУ.
////                this.digger.getNavigator().tryMoveToEntityLiving(this.target, this.digger.getAIMoveSpeed());
////            }
//        }
//
//        this.pause = false;
//        this.timeout = 0;
//    }
//
//    public void updateTask() {
////        System.out.println("update"); // TODO remove debug
//
//        lookAtBlock(); // TODO заменить уже имеющимся ИИ управления взглядом
//
//        if (this.pause)
//            this.timeout++;
//        if (this.pause && this.timeout < this.ticksBetweenBreak) {
//            return;
//        } else {
//            startBlockBreaking();
//        }
//
//        if (this.curBlock == null) {
//            System.err.println("Current block is still null!"); // TODO remove debug
//
//            return;
//        }
//
//        this.digTick++;
//
//        final float origHardness = getBlockHardness(this.digger, this.digger.world, this.curBlock) * (this.digTick + 1.0f);
//        final IBlockState state = this.digger.world.getBlockState(this.curBlock);
//        final float hardness = getMultipliedBlockHardness(origHardness, config, state, this.digger);
//        final ItemStack heldItem = this.digger.getHeldItem(EnumHand.MAIN_HAND);
//
//        if (this.digger.world.isAirBlock(this.curBlock)) {
////            this.resetTask();
//            this.pauseBeforeNextBreaking();
//
//        } else if (hardness >= 1.0f) {
//            final boolean canHarvest = state.getMaterial().isToolNotRequired() || canHarvest(this.digger, this.curBlock);
//            this.digger.world.destroyBlock(this.curBlock, false); // TODO drop block!
//            if (canHarvest && this.digger.world instanceof WorldServer) {
//                final FakePlayer player = FakePlayerFactory.getMinecraft((WorldServer)this.digger.world);
//                player.setHeldItem(EnumHand.MAIN_HAND, heldItem);
//                player.setHeldItem(EnumHand.OFF_HAND, this.digger.getHeldItem(EnumHand.OFF_HAND));
//                player.setPosition(this.digger.getPosition().getX(), this.digger.getPosition().getY(), this.digger.getPosition().getZ());
//                final @Nullable TileEntity tile = this.digger.world.getTileEntity(this.curBlock);
//                state.getBlock().harvestBlock(this.digger.world, player, this.curBlock, state, tile, heldItem);
//            }
//
//            // TODO цикл не завершен, моб будет копать всегда после первого разрешения!
////            if (this.digger.getNavigator().getNodeProcessor() instanceof BetterWalkNodeProcessor) {
////                ((BetterWalkNodeProcessor) this.digger.getNavigator().getNodeProcessor()).stopBreaking();
////            }
//
////            this.resetTask();
//            this.pauseBeforeNextBreaking();
//
//        } else if (this.digTick % 5 == 0) {
//            this.digger.world.playSound(
//                    null, this.curBlock,
//                    state.getBlock().getSoundType(
//                            state, this.digger.world, this.curBlock, this.digger
//                    ).getHitSound(), SoundCategory.BLOCKS,
//                    1.0f, 1.0f
//            );
//            this.digger.swingArm(EnumHand.MAIN_HAND);
//            this.digger.world.sendBlockBreakProgress(this.digger.getEntityId(), this.curBlock, (int) (hardness * 10.0f));
//        }
//
////        lookAtBlock(); // Бесполезный вызов. Или нет?
//    }
//
////    private void tryToReachTargetDirectly() {
////        if (!LawfulTarget.lawfulTarget(this.target)) {
////            return;
////        }
////
////        final Path directPath = this.digger.getNavigator().getPathToEntityLiving(this.target);
////        if (directPath != null) {
////            this.digger.getNavigator().setPath(
////                    directPath,
////                    this.digger.getNavigator().speed
////            );
////        }
////    }
//
//    private boolean useCurBlockCondition() {
//        return (this.curBlock != null
////                && this.digger.world.getBlockState(this.curBlock).getMaterial().blocksMovement() // TODO это правильная проверка? Может, нужна другая?
//                && this.digger.world.isAirBlock(this.curBlock)
//                && this.digger.getDistanceSq(this.curBlock) <= 16.0
//                && this.canHarvest(this.digger, this.curBlock)
//        );
//    }
//
//    private BlockPos getNextBlock() {
//        /*
//        Получить следующий блок (или первый), который нужно копать
//         */
////        : this.getNextBlock(this.digger, this.target, 2.0) // слишком маленькое расстояние?
////        return this.getNextBlock(this.digger, this.target, 5.0);
////        if (debug) { System.out.println("Next block is: " + result); } // TODO remove debug (or not?)
//        return this.getNextBlock(this.digger, this.target, 5.0);
//    }
//
//    private BlockPos getNextBlock(final EntityLiving entityLiving, final EntityLivingBase target, final double dist) {
//        final BlockPos result = getPosFromPath(entityLiving, target, dist);
//        if (result != null) {
//            return result;
//
//        } else {
//            return getPosFallbackRough(entityLiving);
//        }
//    }
//
//    private BlockPos getPosFallbackRough(final EntityLiving entityLiving) {
//        // TODO слишком частые проверки законности цели
////        if (!LawfulTarget.lawfulTarget(target)) {
////            System.err.println("Unexpected error: target is not lawful!");
////            if (CommonConfig.debugCrashGame) {
////                Crash.crashGame();
////            }
////            return null;
////        }
//
//        final Vec3d targetVec = new Vec3d(
//                target.posX,
////                target.posY + 1.5,
//                target.posY + 1.1,
//                target.posZ
//        );
//
//        double dx = Math.abs(target.posX - entityLiving.posX);
//        double dz = Math.abs(target.posZ - entityLiving.posZ);
//        boolean useXAsPrimary = dx > dz;
//
//        // Центр по второстепенной координате
//        double fixedCoord = useXAsPrimary ? entityLiving.posZ : entityLiving.posX;
//
//        // Основная ось: X или Z
//        List<Double> rayPointsPrimary = new ArrayList<>();
//        double offsetStart = useXAsPrimary ? entityLiving.posX : entityLiving.posZ;
//        offsetStart -= (entityLiving.width / 2.0);
//        double firstPoint = entityLiving.width - 0.5;
//        rayPointsPrimary.add(firstPoint + offsetStart);
//        if (firstPoint >= 1.0) {
//            short limit = (short) firstPoint;
//            for (short i = 0; i < limit; i++) {
//                double next = i + 0.5 + offsetStart;
//                rayPointsPrimary.add(next);
//            }
//        }
//
//        // Высота
//        final List<Double> rayPointsY = new ArrayList<>();
//        final double firstPointY = entityLiving.height - 0.5;
//        rayPointsY.add(firstPointY + entityLiving.posY);
//        if (firstPointY >= 1.0) {
//            short limit = (short) (firstPointY);
//            for (short i = 0; i < limit; i++) {
//                double nextPointY = i + 0.5 + entityLiving.posY;
//                rayPointsY.add(nextPointY);
//            }
//        }
//
//        final Set<Short> processedPrimary = new HashSet<>();
//        final Set<Short> processedY = new HashSet<>();
//
//        short iPrimary = (short) entityLiving.world.rand.nextInt(rayPointsPrimary.size());
//        while (!processedPrimary.contains(iPrimary)) {
//            processedPrimary.add(iPrimary);
//            processedY.clear();
//            final double pointPrimary = rayPointsPrimary.get(iPrimary);
//
//            short iY = (short) entityLiving.world.rand.nextInt(rayPointsY.size());
//            while (!processedY.contains(iY)) {
//                processedY.add(iY);
//                double pointY = rayPointsY.get(iY);
//
//                final Vec3d diggerPos = useXAsPrimary
//                        ? new Vec3d(pointPrimary, pointY, fixedCoord)
//                        : new Vec3d(fixedCoord, pointY, pointPrimary);
//
//                final RayTraceResult ray = entityLiving.world.rayTraceBlocks(
//                        diggerPos, targetVec,
//                        false, true, false
//                );
//                if (ray != null && ray.typeOfHit == RayTraceResult.Type.BLOCK) {
//                    final BlockPos rayPos = ray.getBlockPos();
//
//                    final RayTraceResult secondRay = entityLiving.world.rayTraceBlocks(
//                            diggerPos, new Vec3d(rayPos),
//                            false, true, false
//                    );
//                    if (secondRay == null) {
//                        continue;
//                    }
//
//                    if (secondRay.typeOfHit == RayTraceResult.Type.BLOCK && !secondRay.getBlockPos().equals(rayPos)) {
//                        // TODO в теории выглядит здорово, но один тест (игрок на вершине дерева, моб ломает листву и делает ступеньки) показал, что под конец моб застопоривается.
////                        continue;
//                        return secondRay.getBlockPos();
//                    }
//
//                    return rayPos;
//                }
//            }
//        }
//
//        return null;
//    }
//
//
//    private BlockPos getPosFromPath(final EntityLiving entityLiving, final EntityLivingBase target, final double dist) {
//        /*
//        Чем больше моб - тем просторнее нужен выкапываемый туннель
//         */
//        final int diggerWidth = MathHelper.ceil(entityLiving.width);
//        final int diggerHeight = MathHelper.ceil(entityLiving.height);
//        final int passMax = diggerWidth * diggerWidth * diggerHeight;
//        if (passMax <= 0) {
//            if (CommonConfig.debugCrashGame) {
//                Crash.crashGame();
//            }
//            return null;
//        }
//
//        /*
//        Следующий (или первый) блок на очереди для копания.
//        Определяет, какой блок на пути нужно ломать, на основании размера хитбокса моба.
//        Учитывается приоритет осей (сначала - высота, X и Z - потом).
//         */
//        final int y = this.scanTick % diggerHeight;
////        final int x = this.scanTick % (diggerWidth * diggerHeight) / diggerHeight;
//        final int x = (this.scanTick % (diggerWidth * diggerHeight)) / diggerHeight; // Совет ChatGPT - явно выделить приоритеты операций
//        final int z = this.scanTick / (diggerWidth * diggerHeight);
//        final double rayX = x + Math.floor(entityLiving.posX) + 0.5 - diggerWidth / 2.0F;
//        final double rayY = y + Math.floor(entityLiving.posY) + 0.5;
//        final double rayZ = z + Math.floor(entityLiving.posZ) + 0.5 - diggerWidth / 2.0F;
//
//        /*
//        Точка в пределах хитбокса моба, откуда будет запущен луч
//         */
//        final Vec3d rayOrigin = new Vec3d(rayX, rayY, rayZ);
////        if (debug) { System.out.println("Ray origin: " + rayOrigin); } // TODO remove debug
//
//        /*
//        Точка, куда моб хочет пойти - следующий узел пути из навигатора, с учётом положения глаз моба
//         */
//        Vec3d rayGoal = getRealGoal(entityLiving);
//        if (rayGoal == null) {
//            return null;
//        }
//
//        /*
//        Корректировка точки с учётом перебора блоков по размеру хитбокса
//         */
////        // TODO broken (не применяется)
////        rayGoal.add(new Vec3d(x - diggerWidth / 2.0, y, z - diggerWidth / 2.0));
//        rayGoal = rayGoal.add(new Vec3d(x - diggerWidth / 2.0, y, z - diggerWidth / 2.0));
//
//        /*
//        Направление из текущей точки к цели
//         */
//        final Vec3d direction = rayGoal.subtract(rayOrigin);
//        final double absX = Math.abs(direction.x);
//        final double absY = Math.abs(direction.y);
//        final double absZ = Math.abs(direction.z);
//
//        final Vec3d norm;
//        if (absY >= absX && absY >= absZ) {
//            // лестница вверх/вниз
//            norm = new Vec3d(
//                    Math.signum(direction.x) * 0.5,
//                    Math.signum(direction.y),
//                    Math.signum(direction.z) * 0.5
//            ).normalize();
//        } else {
//            // вперёд по XZ
//            norm = new Vec3d(
//                    Math.signum(direction.x),
//                    Math.signum(direction.y) * 0.5,
//                    Math.signum(direction.z)
//            ).normalize();
//        }
//        rayGoal = rayOrigin.add(norm.scale(dist));
//
//        // Правильное направление взгляда
////        this.lookPos = new BlockPosExact(rayGoal);
//        this.lookPos = rayGoal;
//
//        final RayTraceResult ray = entityLiving.world.rayTraceBlocks(
//                rayOrigin, rayGoal, false, true, false
//        );
//        this.scanTick = (this.scanTick + 1) % passMax; // Увеличивать счетчик только при удачном результате! Или нет...
//
//        if (ray != null && ray.typeOfHit == RayTraceResult.Type.BLOCK) {
////            this.scanTick = (this.scanTick + 1) % passMax; // ChatGPT сначала посоветовал добавить внутрь 'if', а потом посоветовал убрать...
//
//            final BlockPos pos = ray.getBlockPos();
//
//            if (BlockAboveAbyss.isBlockAboveAbyss( this.digger.world, pos, (short) Math.ceil(entityLiving.height) )) {
//                // Не нужно копать под себя, если внизу - пропасть
//                return null;
//            }
//
//            if (this.canHarvest(entityLiving, pos)) {
//                return pos;
//            }
//        }
//
//        return null;
//    }
//
//    private static boolean validPath(final Path path) { // TODO перенести в отдельный класс
//        return path != null && !path.isFinished();
//    }
//
//    private void updateCachedPath(final Path newPath) {
//        this.cachedPath = newPath;
//    }
//
//    private Vec3d getRealGoal(final EntityLiving entityLiving) {
//        final Path currentPath = this.digger.getNavigator().getPath();
//        final boolean validCurrentPath = validPath(currentPath);
//        final boolean validCachedPath = validPath(this.cachedPath);
//
//        // TODO remove debug
//        if (!validCurrentPath) {
//            System.out.println("Current path is null!");
//            Crash.crashGame();
//        }
//
//        if (validCurrentPath || validCachedPath) {
//
//            if (validCurrentPath && !validCachedPath) {
//                this.updateCachedPath(currentPath);
//            } else if (validCurrentPath && !this.cachedPath.isSamePath(currentPath)) {
//                this.updateCachedPath(currentPath);
//            }
//
//            return getRealGoal(entityLiving, validCurrentPath ? currentPath : this.cachedPath);
//
//        } else {
//            // TODO серьёзная проблема: по какой-то причине, иногда, во время копания, текущий путь моба становится null.
//            //  Это заставляет сбрасывать задачу, что со стороны игрока выглядит как неуместная пауза, во время которой моб ведёт себя странно.
//            if (debug) {
//                if (currentPath == null) {
//                    System.out.println("Path is null!");
//                } else if (currentPath.isFinished()) {
//                    System.out.println("Path is finished!");
//                }
//            }
//            return null;
//        }
//    }
//
//    private Vec3d getRealGoal(final EntityLiving entityLiving, final Path path) {
//        int currentIndex = path.getCurrentPathIndex();
//
//        final PathPoint next1 = path.getCurrentPathLength() > currentIndex + 1
//                ? path.getPathPointFromIndex(currentIndex + 1) : null;
//        if (next1 == null) {
//            return null;
//        }
//        if (this.digger.getDistance(next1.x, next1.y, next1.z) < 1.0D) {
//            return null;
//        }
//
////            rayGoal = new Vec3d(next1.x + 0.5, next1.y + 0.5, next1.z + 0.5);
//        return new Vec3d(next1.x + 0.5, next1.y + 0.45 + entityLiving.height / 2.0, next1.z + 0.5);
//    }
//
//    private boolean canHarvest(final EntityLiving entity, final BlockPos pos) {
//        return CanHarvest.canHarvest(entity, pos, this.config);
//    }
//
//    private void lookAtBlock() {
//        // TODO заменить уже имеющимся ИИ управления взглядом
//        if (this.lookPos != null) {
//            this.digger.getLookHelper().setLookPosition(
//                    this.lookPos.x,
//                    this.lookPos.y,
//                    this.lookPos.z,
//                    (float)this.digger.getHorizontalFaceSpeed(), (float)this.digger.getVerticalFaceSpeed()
//            );
//        }
//    }
//
//    public static void enableDiggingForMob(final EntityLiving mob) {
//        for (final EntityAITasks.EntityAITaskEntry entry : mob.tasks.taskEntries) {
//            if (entry.action instanceof Digging_OLD) {
//                ((Digging_OLD) entry.action).enableDigging();
//                break;
//            }
//        }
//    }
//}