package com.purplerupter.bacchanalianmobs.breakblocks_new.new2;

import com.purplerupter.bacchanalianmobs.aaalib.exec.IAsyncExecutor;
import com.purplerupter.bacchanalianmobs.aitemplate.asequence.AsyncSequence;
import com.purplerupter.bacchanalianmobs.aitemplate.asequence.SequencedEntityAIReaching;
import com.purplerupter.bacchanalianmobs.aiutils.target.LawfulTarget;
import com.purplerupter.bacchanalianmobs.breakblocks.util.CanHarvest;
import com.purplerupter.bacchanalianmobs.etc.datastorage.CustomMobBreaking;
import com.purplerupter.bacchanalianmobs.pathfinding.ExtendedPath;
import com.purplerupter.bacchanalianmobs.pathfinding.ExtendedPathPoint;
import com.purplerupter.bacchanalianmobs.pathfinding.main.CustomNavigatorCheck;
import com.purplerupter.bacchanalianmobs.reaching.ai.AdvancedReachingAI;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.pathfinding.Path;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.common.util.FakePlayerFactory;

import javax.annotation.Nullable;
import java.util.Set;

import static com.purplerupter.bacchanalianmobs.breakblocks.util.BlockHardness.getBlockHardness;
import static com.purplerupter.bacchanalianmobs.breakblocks.util.MultipliedBlockHardness.getMultipliedBlockHardness;

public class SequencedDiggingAI extends SequencedEntityAIReaching {

    private final CustomMobBreaking breakingConfig;

    private @Nullable Path fullPathToTarget = null;
    private @Nullable Path pathToCurBlock = null;

    private BlockPos curBlock = null;
//    private boolean curBlockOutdated = false;
    private int scanTick;
    private int digTick;

    private boolean pause;
    private int timeout;
    private final int ticksBetweenBreak;

    public boolean isDiggingRightNow() {
        return !this.pause;
    }

    private static final int ticksBetweenBreakDefault = 20;
    private static final float timeMultiplierForLargeMobs = 0.85F;
    private static final float normalMobSize = 1.0F * 2.0F;

    public SequencedDiggingAI(
            final EntityLiving entity, final IAsyncExecutor executor, final boolean asyncMode,
            final AdvancedReachingAI reachingLauncher,
            final CustomMobBreaking breakingConfig
    ) {
        super(entity, executor, asyncMode, reachingLauncher);
        this.breakingConfig = breakingConfig;
//        this.ticksBetweenBreak = (int) (ticksBetweenBreakDefault / ((entity.width * entity.height / normalMobSize) * timeMultiplierForLargeMobs));
        this.ticksBetweenBreak = (int) (ticksBetweenBreakDefault / ((entity.width * entity.height / normalMobSize)));
    }

    @Override
    public int getTaskPriority() {
        return 1;
    }

    @Override
    public int getMutexBit() {
//        return MutexConstants.REACHING_AND_RELATED;
        return 0; // TODO debug test
    }

    @Override
    public int shouldContinueUpdateInterval() {
        return super.getDefaultShouldContinueInterval(); // TODO
    }

    @Override
    public boolean shouldExecuteCustom() {
        // TODO
//        if (!this.reachingLauncher.isUnreachable()) {
//            return false;
//        }

        if (!super.defaultShouldExecute()) {
            return false;
        }

        return true;
    }

    @Override
    public boolean updateShouldContinue() {
        return this.lawfulAttackTarget(); // TODO дополнительная логика
    }

    @Override
    protected void startExecutingCustom() {
        // TODO temporary messy code
        final AsyncDigSequence digSequence = (AsyncDigSequence) this.sequences.stream().findFirst().get();

        digSequence.run();

        updateFullPath();
    }

    private void updateFullPath() {
        if (!LawfulTarget.lawfulTarget(this.entity.getAttackTarget())) {
            // TODO remove debug
            System.err.println("Attack target is not lawful: " + this.entity.getAttackTarget());
            return;
        }

        if (CustomNavigatorCheck.isDiggingAllowed(this.entity.getNavigator())) {

            final Path path = this.entity.getNavigator().getPath();
            if (path != null && !path.isFinished() && (path instanceof ExtendedPath)) {

                final ExtendedPath extendedPath = (ExtendedPath) path;
                final ExtendedPathPoint lastPoint = extendedPath.getFinalPathPoint_Extended();

                if (lastPoint == null) {
                    // TODO remove debug
                    System.err.println("The last " + ExtendedPathPoint.class.getSimpleName() + " is null!");
                    return;
                }

                if (isPathPointCloseEnough(lastPoint, this.entity.getAttackTarget())) {

                    this.fullPathToTarget = this.entity.getNavigator().getPath();

                    // TODO remove debug
                    System.out.println("Updated Full path to target: " + this.fullPathToTarget
                            + " || index/length: "
                            + this.fullPathToTarget.getCurrentPathIndex() + "/" + this.fullPathToTarget.getCurrentPathLength());

                }
                // TODO remove debug
                else {
                    System.err.println("The final " + ExtendedPathPoint.class.getSimpleName() + " is too far from the position of the target entity");
                }

            }
            // TODO remove debug
            else {
                System.err.println("Path is null or finished or not instanceof " + ExtendedPath.class.getSimpleName());
            }

        }
        // TODO remove debug
        else {
            System.err.println("Digging mode is not allowed for this entity's navigator! ("
                    + this.entity.getNavigator() + ")");
        }
    }

    private boolean isPathPointCloseEnough(final ExtendedPathPoint point, final EntityLivingBase target) {
        return isCloseEnough_Axis(point.x, target.posX)
                && isCloseEnough_Axis(point.y, target.posY)
                && isCloseEnough_Axis(point.z, target.posZ);
    }

    private static final double DEVIATION_THRESHOLD = 1.5; // TODO навести порядок (переместить переменную)

    private boolean isCloseEnough_Axis(final int a, final double b) {
        return Math.abs(a - b) <= DEVIATION_THRESHOLD;
    }

    /**
     * Если полного путь до цели не существует - создать
     */
    private void updateFullPathIfRequired() {
        if (this.fullPathToTarget == null || this.fullPathToTarget.isFinished()) {
            updateFullPath();
        }
    }

    private static final int FULL_PATH_UPDATE_INTERVAL = 200; // TODO навести порядок (переместить переменную)

    /**
     * Периодически обновлять полный путь до цели. Если создать его один раз и не трогать - он устареет,
     * если обновлять слишком часто - поведение моба будет слишком суетливым и дёрганным
     */
    private void updateFullPathIfOutdated() {
        if (this.tickTimerMain % FULL_PATH_UPDATE_INTERVAL != 0) { // Специально использую таймер ИИ задачи, а не возраст моба
            return;
        }

        updateFullPath();
    }

    @Override
    protected void updateTaskCustom() {
        // TODO temporary messy code
        final AsyncDigSequence digSequence = (AsyncDigSequence) this.sequences.stream().findFirst().get();

        if (this.curBlock == null) {
            updateCurBlock();
            return;
        }

        updateFullPathIfRequired();
        updateFullPathIfOutdated();

        moveToNextBlock();

        /*
        Не нужно выполнять дальнейший код (копание блоков), если Последовательность в процессе вычислений блока для копания
         */
        if (digSequence.isInProgress()) {
            return;
        }


        if (this.pause)
            this.timeout++;
        if (this.pause && this.timeout < this.ticksBetweenBreak) {
            return;
        } else {
            /*
            Срабатывает, если не пауза, ИЛИ, если пауза и прошло достаточно времени
             */
//            startBlockBreaking(); // TODO стоит убрать или нет?
        }

        this.digTick++;

        final float origHardness = getBlockHardness(this.entity, this.world, this.curBlock) * (this.digTick + 1.0f);
        final IBlockState state = this.entity.world.getBlockState(this.curBlock);
        final float hardness = getMultipliedBlockHardness(origHardness, breakingConfig, state, this.entity);
        final ItemStack heldItem = this.entity.getHeldItem(EnumHand.MAIN_HAND);

        if (this.world.isAirBlock(this.curBlock)) {
//            this.resetTask();
            this.pauseBeforeNextBreaking(); // TODO стоит убрать или нет?

        } else if (hardness >= 1.0f) {
            final boolean canHarvest = state.getMaterial().isToolNotRequired() || canHarvest(this.entity, this.curBlock);
            this.entity.world.destroyBlock(this.curBlock, false); // TODO drop block!
            if (canHarvest && this.entity.world instanceof WorldServer) {
                final FakePlayer player = FakePlayerFactory.getMinecraft((WorldServer)this.entity.world);
                player.setHeldItem(EnumHand.MAIN_HAND, heldItem);
                player.setHeldItem(EnumHand.OFF_HAND, this.entity.getHeldItem(EnumHand.OFF_HAND));
                player.setPosition(this.entity.getPosition().getX(), this.entity.getPosition().getY(), this.entity.getPosition().getZ());
                final @Nullable TileEntity tile = this.world.getTileEntity(this.curBlock);
                state.getBlock().harvestBlock(this.world, player, this.curBlock, state, tile, heldItem);
            }

            // TODO цикл не завершен, моб будет копать всегда после первого разрешения!
//            if (this.digger.getNavigator().getNodeProcessor() instanceof BetterWalkNodeProcessor) {
//                ((BetterWalkNodeProcessor) this.digger.getNavigator().getNodeProcessor()).stopBreaking();
//            }

//            this.resetTask();
//            this.pauseBeforeNextBreaking(); // TODO

        } else if (this.digTick % 5 == 0) {
            this.world.playSound(
                    null, this.curBlock,
                    state.getBlock().getSoundType(
                            state, this.world, this.curBlock, this.entity
                    ).getHitSound(), SoundCategory.BLOCKS,
                    1.0f, 1.0f
            );
            this.entity.swingArm(EnumHand.MAIN_HAND);
            this.world.sendBlockBreakProgress(this.entity.getEntityId(), this.curBlock, (int) (hardness * 10.0f));
        }
    }

    private void moveToNextBlock() {
//        // TODO debug test
//        if (true) {
//            return;
//        }

        if (this.curBlock == null) {
            return;
        }

//        this.entity.getNavigator().tryMoveToXYZ(
//                this.curBlock.getX(), this.curBlock.getY(), this.curBlock.getZ(),
//                this.entity.getNavigator().speed
//        );

        if (false) { // TODO
            this.entity.getNavigator().setPath(
                    this.entity.getNavigator().getPathToPos(
                            getPosToStandNearCurBlock()
                    ),
                    this.entity.getAIMoveSpeed()
            );
        }
    }

    private BlockPos getPosToStandNearCurBlock() {
        // TODO
        return null;
    }

    private static final int CURRENT_BLOCK_UPDATE_INTERVAL = 4; // TODO навести порядок (переместить переменную)

    private void updateCurBlock() {
        if (this.tickTimerMain % CURRENT_BLOCK_UPDATE_INTERVAL != 0) {
            return;
        }

        // TODO temporary messy code
        final AsyncDigSequence digSequence = (AsyncDigSequence) this.sequences.stream().findFirst().get();

        this.curBlock = digSequence.getCurBlock();

        if (this.curBlock == null) {
            /*
            Если и в самой Sequence, current block тоже null - значит,
            нужно запустить Последовательность кода и обновить его.
             */
            digSequence.run();
        }
    }

    private void pauseBeforeNextBreaking() {
//        // TODO debug test
//        if (true) {
//            return;
//        }

//        this.shouldContinueCached = true; // Процесс копания приостановлен, однако задача не должна сбрасываться

        this.curBlock = null;

        this.digTick = 0;
        this.timeout = 0;
        this.pause = true;
//        this.updateBlockAfterPause = true;

//        // Совет ChatGPT в решении проблемы
//        if (this.suitableTarget()) {
//            // TODO контролировать, как часто вызывается поиск пути. Избегать чрезмерной нагрузки на ЦПУ.
//            this.digger.getNavigator().tryMoveToEntityLiving(this.target, this.digger.getAIMoveSpeed());
//        }

        // TODO hmmm
        this.entity.getNavigator().setPath(this.fullPathToTarget, this.entity.getAIMoveSpeed());
    }

    @Override
    protected void resetTaskCustom() {

    }

    @Override
    protected void initSequences(final Set<AsyncSequence<?>> sequences) {
        sequences.add(new AsyncDigSequence(
                this.executor, this.asyncMode, this.entity, this.entity.getAttackTarget() // TODO 'target' is final!
        ));
    }


    private boolean canHarvest(final EntityLiving entity, final BlockPos pos) {
        return CanHarvest.canHarvest(entity, pos, this.breakingConfig);
    }
}