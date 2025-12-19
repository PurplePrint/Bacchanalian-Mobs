package com.purplerupter.bacchanalianmobs.breakblocks.ai;

import com.purplerupter.bacchanalianmobs.aitemplate.EntityAITemplate;
import com.purplerupter.bacchanalianmobs.aiutils.main.AIConstants;
import com.purplerupter.bacchanalianmobs.aiutils.passability.ComplexFreeSpaceChecker;
import com.purplerupter.bacchanalianmobs.breakblocks.util.DiggingHelperMethods;
import com.purplerupter.bacchanalianmobs.etc.datastorage.CustomMobBreaking;
import com.purplerupter.bacchanalianmobs.pathfinding.ICustomNavigator;
import com.purplerupter.bacchanalianmobs.reaching.ai.AdvancedReachingAI;
import com.purplerupter.bacchanalianmobs.reaching.main.EnumReachTargetAI;
import com.purplerupter.bacchanalianmobs.reaching.main.IReachingMethod;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.ai.EntityAITasks;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.pathfinding.Path;
import net.minecraft.pathfinding.PathNavigate;
import net.minecraft.pathfinding.PathPoint;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

public class EntityAIDigging extends EntityAITemplate implements IReachingMethod {

    protected final CustomMobBreaking config;

    private final AdvancedReachingAI reachingLauncher;
    protected boolean forceStop = false;

    private boolean diggingInProcess = false;

    protected BlockPos selectedBlock;
    protected List<BlockPos> blocksForCurrentStep = new ArrayList<>(); // TODO использовать более оптимизированную структуру данных
    protected byte movingDirection;
    private int digTimer;

    private final PathNavigate navigator;
    private final ICustomNavigator customNavigator;

    protected int entityBoxHeight;
    protected int entityBoxWidth;
    // Хитбокс трёхмерный, однако поля Entity - это только 'width' и 'height', без отдельного 'depth'
    protected int entityBoxDepth;
    protected int entityStepHeight;

    private final IntArrayList selectedOrDestroyedX = new IntArrayList();
    private final IntArrayList selectedOrDestroyedY = new IntArrayList();
    private final IntArrayList selectedOrDestroyedZ = new IntArrayList();


    public EntityAIDigging(final EntityLiving entity, final AdvancedReachingAI reachingLauncher, final CustomMobBreaking config) {
        super(entity);
        this.reachingLauncher = reachingLauncher;
        this.config = config;
        this.navigator = entity.getNavigator();
        this.customNavigator = getNavigator(this.navigator);
        initData();
    }

    private ICustomNavigator getNavigator(final PathNavigate nav) {
        if (!(nav instanceof ICustomNavigator)) {
            return null;
        } else {
            return (ICustomNavigator) nav;
        }
    }

    private void initData() {
        this.entityBoxHeight = Math.max(1, MathHelper.ceil(this.entity.height));
        this.entityBoxWidth = Math.max(1, MathHelper.ceil(this.entity.width));
        this.entityBoxDepth = this.entityBoxWidth;
        this.entityStepHeight = Math.max(1, MathHelper.floor(this.entity.stepHeight));
    }


    public boolean isDiggingRightNow() {
//        return this.diggingInProcess;
//        return this.diggingInProcess && this.selectedBlock != null;
        return this.diggingInProcess && this.updateShouldContinue();
    }

    private void diggingStarted() {
        this.diggingInProcess = true;
    }

    private void diggingEnded() {
        this.diggingInProcess = false;
    }


    @Override
    public int getTaskPriority() {
        return 0;
    }

    @Override
    public int getMutexBit() {
        return 0;
//        return MutexConstants.BLOCK_MOVEMENT_VANILLA;
    }

    @Override
    public int shouldContinueUpdateInterval() {
        return 1;
    }

    @Override
    public boolean shouldExecuteCustom() {
        if (this.forceStop) {
//            // TODO remove debug
//            System.out.println("01");
            return false;
        }

        if (this.customNavigator == null || this.reachingLauncher == null) {
//            // TODO remove debug
//            System.out.println("02");
            return false;
        }

        if (this.navigator.getPath() == null) {
//            // TODO remove debug
//            System.out.println("03");
            return false;
        }

        if (!this.reachingLauncher.isThisReachingMethodAllowed(this)) {
//            // TODO remove debug
//            System.out.println("04");
            return false;
        }

        if (!lawfulAttackTarget(true)) {
//            // TODO remove debug
//            System.out.println("05");
            return false;
        }

//        return this.initialCheck();
        // Тротлинг, т.к. shouldExecute() будет вызываться очень часто
        if (this.entity.ticksExisted % 10 == 0) {
            return this.initialCheck();
        } else {
            return false;
        }
    }

    @Override
    public boolean updateShouldContinue() {
//        // TODO remove debug
//        if (this.entity == null || this.entity.isDead) {
//            System.out.println("should-01");
//        }
//        if (this.selectedBlock == null) {
//            System.out.println("should-02");
//        }
//        if (!lawfulAttackTarget(true)) {
//            System.out.println("should-03");
//        }
//        if (this.entity.getDistanceSq(this.attackTarget) <= 1D) {
//            System.out.println("should-04");
//        }
//        if (!(this.attackTarget.onGround || this.attackTarget instanceof FakePlayer || !this.entity.canEntityBeSeen(this.attackTarget))) {
//            System.out.println("should-05");
//        }

        return this.selectedBlock != null
                && this.entity != null && !this.entity.isDead
                && lawfulAttackTarget(true)
                && this.entity.getDistanceSq(this.attackTarget) > 1D
                // TODO смысл этой проверки?
//                && (this.attackTarget.onGround || this.attackTarget instanceof FakePlayer || !this.entity.canEntityBeSeen(this.attackTarget))
                ;
    }

    @Override
    protected void startExecutingCustom() {
        if (this.selectedBlock == null && this.blocksForCurrentStep != null && !this.blocksForCurrentStep.isEmpty()) {
            getNextBlockFromList();
        }
    }

    private void getNextBlockFromList() {
//        this.selectedBlock = this.blocksForCurrentStep.get(0);
//        this.blocksForCurrentStep.remove(0);

        BlockPos next = this.blocksForCurrentStep.get(0);
        if (isBlockValid(next)) {
            this.selectedBlock = this.blocksForCurrentStep.get(0);
            this.blocksForCurrentStep.remove(0);
        } else {
            this.selectedBlock = null;
        }
    }

    private boolean isBlockValid(final BlockPos pos) {
        RayTraceResult rayTrace = this.world.rayTraceBlocks(
                this.entity.getPositionEyes(1.0F),
                new Vec3d(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5),
                false, true, false
        );

        return rayTrace != null
                && rayTrace.typeOfHit == RayTraceResult.Type.BLOCK
                && rayTrace.getBlockPos().equals(pos);
    }

    @Override
    protected void updateTaskCustom() {
//        // TODO remove debug
//        System.out.println("tick-01");
        diggingStarted();
        if (this.selectedBlock == null || this.entity.world.getBlockState(this.selectedBlock).getMaterial() == Material.AIR) {
            this.digTimer = 0;
//            // TODO remove debug
//            System.out.println("tick-02");
            return;
        }
        IBlockState state = this.entity.world.getBlockState(this.selectedBlock);
        this.digTimer++;

        float blockStrength = DiggingHelperMethods.getBlockStrength(this.entity, state, this.entity.world, this.selectedBlock) * (this.digTimer + 1);
        if (blockStrength >= 1F) {
            this.digTimer = 0;
            ItemStack item = this.entity.getHeldItemMainhand();
            ItemStack itemOff = this.entity.getHeldItemOffhand();
            boolean canHarvest = DiggingHelperMethods.canHarvest(state, item) || DiggingHelperMethods.canHarvest(state, itemOff);

            this.entity.world.destroyBlock(this.selectedBlock, canHarvest);
            markBlockSelectedOrDestroyed(this.selectedBlock);

//            this.selectedBlock = null;
            if (this.blocksForCurrentStep == null || this.blocksForCurrentStep.isEmpty()) {
                this.selectedBlock = null;
            } else {
                getNextBlockFromList();
            }

            if (false) { // TODO есть подозрение что от этого действия моб перестаёт двигаться
                // TODO Вероятно, здесь кроется проблема с тем что во время копания моб использует пути без сокращения.
                //  Объяснение логичное: Пути сокращаются только сразу после построения один раз;
                //  'getPathToEntityLiving()' берёт старый путь, уже сокращённый, но сокращённый до точки,
                //  которая была перед копаемым блоком; после вскапывания блока путь больше не сокращается до тех пор
                //  пока не будет построен новый путь.
                this.entity.getNavigator().setPath(
                        this.customNavigator.shortenPathAfterDigging(
                                this.entity.getNavigator().getPathToEntityLiving(this.attackTarget)
                        ),
//                    1D // TODO speed source?
                        this.entity.getAIMoveSpeed()
                );
            }

        } else {
            if (this.digTimer % 5 == 0) {
                SoundType sound = state.getBlock().getSoundType(state, this.entity.world, this.selectedBlock, this.entity);
                if (false) { // TODO есть подозрение что от этого действия моб перестаёт двигаться
                    this.entity.getNavigator().setPath(
                            this.entity.getNavigator().getPathToPos(this.selectedBlock),
//                        1D // TODO speed source?
                            this.entity.getAIMoveSpeed()
                    );
                }
//                this.living.world.playSound(null, this.markedLoc, ConfigHandler.useBlockBreakSound ? sound.getBreakSound() : SoundEvents.BLOCK_NOTE_BASS, SoundCategory.BLOCKS, 2F, 0.5F);
                this.entity.world.playSound(null, this.selectedBlock, false ? sound.getBreakSound() : SoundEvents.BLOCK_NOTE_BASS, SoundCategory.BLOCKS, 2F, 0.5F);
                this.entity.swingArm(EnumHand.MAIN_HAND);
                this.entity.getLookHelper().setLookPosition(
                        this.selectedBlock.getX(),
                        this.selectedBlock.getY(),
                        this.selectedBlock.getZ(),
                        0.0F, 0.0F
                );
                this.entity.world.sendBlockBreakProgress(this.entity.getEntityId(), this.selectedBlock, (int) (blockStrength) * this.digTimer * 10);
            }
        }
    }

    @Override
    protected void resetTaskCustom() {
        this.forceStop = false;
        this.diggingInProcess = false;

        this.movingDirection = 0;
        this.digTimer = 0;

        if (this.selectedBlock != null) {
            this.entity.world.sendBlockBreakProgress(this.entity.getEntityId(), this.selectedBlock, -1);
        }

        this.blocksForCurrentStep = null;

        this.diggingEnded(); // TODO правильно ли вызывать это здесь?
    }


    private boolean initialCheck() {
//        this.selectedBlock = this.getBlockToDig();
        this.blocksForCurrentStep = this.getBlocksToDig();
//        return this.selectedBlock != null;
        return this.blocksForCurrentStep != null && !this.blocksForCurrentStep.isEmpty();
//                && this.blocksForCurrentStep.get(0) != null; // pointless
    }

    private int findActualFloorY(World world, int x, int y, int z, int maxDrop) {
        if (true) {
            return y;
        }

        BlockPos pos = new BlockPos(x, y, z);
        for (int i = 0; i <= maxDrop; i++) {
            BlockPos below = pos.down(i + 1);
            IBlockState state = world.getBlockState(below);
            if (!ComplexFreeSpaceChecker.isEmptyBlock(world, below, state, true, 0.95F, true)) {
                // ниже – твёрдый блок → значит pos.down(i) = пол
                return y - i;
            }
        }
        return y; // fallback
    }

    @Nullable
    private List<BlockPos> getBlocksToDig() {
        List<BlockPos> poses = this.getBlocksToDig(this.entity, this.navigator.getPath()); // Fake NPE warning
        if (poses != null && !poses.isEmpty()) {
            for (BlockPos pos : poses) {
                markBlockSelectedOrDestroyed(pos);
            }
        }
        return poses;
    }

    // TODO Возникнет ли проблема, если хитбокс моба шириной ровно 2 блока?
    @Nullable
    public List<BlockPos> getBlocksToDig(EntityLiving entity, Path path) {
        final List<BlockPos> list = new ArrayList<>();

        int index = path.getCurrentPathIndex();
        int length = path.getCurrentPathLength();

        if (index >= length - 1) {
//            // TODO remove debug
//            System.out.println("Index is too close to the end of this Path");
            return null;
        }

//        int nextDigIndex = index + 1;
        int nextDigIndex = getEffectivePathIndex(entity, path);
        PathPoint next = path.getPathPointFromIndex(nextDigIndex);

//        // TODO remove debug
//        System.out.println("Next PathPoint is: " + next + " at index " + nextDigIndex);

        // координаты блока, куда моб должен войти
        int blockX = next.x;
        int blockZ = next.z;
//        int blockY = next.y;
        int blockY = findActualFloorY(this.world, blockX, next.y, blockZ, 2);

        int prevBlockY;
        try {
//            PathPoint current = path.getPathPointFromIndex(index);
            PathPoint current = path.getPathPointFromIndex(nextDigIndex - 1);
            prevBlockY = findActualFloorY(this.world, current.x, current.y, current.z, 2);
        } catch (Exception e) {
            prevBlockY = MathHelper.floor(
                    ((float) entity.getEntityBoundingBox().minY + AIConstants.ENTITY_MIN_Y_RESERVE_F)
            );
        }

        final int height = Math.max(1, MathHelper.ceil(entity.height));
        final int width = Math.max(1, MathHelper.ceil(entity.width));
        final int stepHeight = Math.max(1, MathHelper.floor(entity.stepHeight));

//        final float diffY = blockY - (float) entity.posY;
//        final float diffY = blockY - ((float) entity.getEntityBoundingBox().minY + AIConstants.ENTITY_MIN_Y_RESERVE_F);
//        final float diffY = blockY - prevBlockY;
        final int diffY = blockY - prevBlockY;
//        if (diffY > stepHeight * 1.05F) { // с небольшим запасом
        if (diffY > stepHeight) {
            // путь просит слишком высокий подъём – его нельзя копать
            return null;
        }

        final byte verticalDirection;
//        if (diffY < 0 - AIConstants.VERTICAL_DIRECTION_THRESHOLD_F)
        if (diffY < 0)
            verticalDirection = -1;
//        else if (diffY > 0 + AIConstants.VERTICAL_DIRECTION_THRESHOLD_F)
        else if (diffY > 0)
            verticalDirection = 1;
        else
            verticalDirection = 0;

        int extraY = verticalDirection != 0 ? stepHeight : 0;

        // height-1 так как PathPoint уже даёт высоту на уровне ног
        int useHeight = height - 1;
        // Копает массив блоков по порядку сверху вниз
        for (int dy = useHeight; dy >= 0; dy--) {
            // TODO solve copy-paste (see below)
            for (int dx = 0; dx < width; dx++) {
                for (int dz = 0; dz < width; dz++) {

                    BlockPos pos = new BlockPos(blockX + dx, blockY + dy, blockZ + dz);
                    IBlockState state = this.world.getBlockState(pos);

                    // если воздух — нам это не мешает, идём дальше
////                    if (state.getMaterial().isReplaceable()) {
//                    if (FreeSpaceChecker.isEmptyBlock(
//                            this.world, pos, state,
//                            true, false, false)
//                    ) {
                    if (!canBreak(state, pos)) {
                        continue;
                    }

                    // нашли твёрдый блок — его и копаем
//                    return pos;
                    list.add(pos);

                }
            }
        }

        // Отдельно проверяем extraY после цикла, так как это диагональ в воксельной сетке,
        // к ней можно "протянуть руки" только когда основной объём выкопан (иначе соседние блоки перекроют доступ)
        if (extraY > 0) {

            // Разные направления перебора для подъёма и спуска: Можно копать только те блоки, до которых дотягиваются руки
            // (скрытые за другими блоками копать нельзя)
            if (verticalDirection > 0) {
                for (int dy = useHeight + 1; dy <= useHeight + extraY; dy++) {

                    // TODO solve copy-paste
                    for (int dx = 0; dx < width; dx++) {
                        for (int dz = 0; dz < width; dz++) {

                            BlockPos pos = new BlockPos(blockX + dx, blockY + dy, blockZ + dz);
                            IBlockState state = this.world.getBlockState(pos);

                            // если воздух — нам это не мешает, идём дальше
////                            if (state.getMaterial().isReplaceable())
//                            if (FreeSpaceChecker.isEmptyBlock(
//                                    this.world, pos, state,
//                                    true, false, false)
//                            ) {
                            if (!canBreak(state, pos)) {
                                continue;
                            }

                            // нашли твёрдый блок — его и копаем
//                            return pos;
                            list.add(pos);

                        }
                    }
                }

            } else if (verticalDirection < 0) {
                for (int dy = -1; dy >= -extraY; dy--) {

                    // TODO solve copy-paste
                    for (int dx = 0; dx < width; dx++) {
                        for (int dz = 0; dz < width; dz++) {

                            BlockPos pos = new BlockPos(blockX + dx, blockY + dy, blockZ + dz);
                            IBlockState state = this.world.getBlockState(pos);

                            // если воздух — нам это не мешает, идём дальше
////                            if (state.getMaterial().isReplaceable())
//                            if (FreeSpaceChecker.isEmptyBlock(
//                                    this.world, pos, state,
//                                    true, false, false)
//                            ) {
                            if (!canBreak(state, pos)) {
                                continue;
                            }

                            // нашли твёрдый блок — его и копаем
//                            return pos;
                            list.add(pos);

                        }
                    }
                }
            }
        }

//        // твёрдых блоков нет — копать нечего
//        return null;
        return list;
    }

    private int getEffectivePathIndex(EntityLiving entity, Path path) {
        int idx = path.getCurrentPathIndex();
//        int idx = getInitialIndexWithReserve(path);
        int max = path.getCurrentPathLength() - 1;

        // пока следующий узел существует
        while (idx < max) {
            PathPoint next = path.getPathPointFromIndex(idx + 1);

            if (!needsDigging(entity, next)) {
                // узел не требует копания — пропускаем его
                idx++;
            } else {
                break;
            }
        }

        return idx;
    }

    private static final int PATH_START_INDEX_RESERVE = 2; // TODO from config

//    private int getInitialIndexWithReserve(final Path path) {
//        for (int shiftBehind = -PATH_START_INDEX_RESERVE; shiftBehind <= 0; shiftBehind++) {
//            if (path.getCurrentPathIndex() + shiftBehind < 0) {
//                continue;
//            }
//            return path.getCurrentPathIndex() + shiftBehind;
//        }
//
//        return path.getCurrentPathIndex();
//    }

    private boolean needsDigging(EntityLiving entity, PathPoint point) {
        final int width = Math.max(1, MathHelper.ceil(entity.width));
        // height-1 так как PathPoint уже даёт высоту на уровне ног
        final int height = Math.max(1, MathHelper.ceil(entity.height) - 1);

        for (int dy = height; dy >= 0; dy--) {
            // TODO solve copy-paste
            for (int dx = 0; dx < width; dx++) {
                for (int dz = 0; dz < width; dz++) {

//                    BlockPos pos = new BlockPos(point.x + dx, point.y + dy, point.z + dz);
                    int blockY = findActualFloorY(this.world, point.x, point.y, point.z, 2);
                    BlockPos pos = new BlockPos(point.x + dx, blockY + dy, point.z + dz);
                    IBlockState state = this.world.getBlockState(pos);

                    // если воздух — нам это не мешает, идём дальше
////                    if (state.getMaterial().isReplaceable()) {
//                    if (FreeSpaceChecker.isEmptyBlock(
//                            this.world, pos, state,
//                            true, false, false)
//                    ) {
                    if (!canBreak(state, pos)) {
                        continue;
                    }

                    // нашли твёрдый блок — его и копаем
                    return true;

                }
            }
        }

        return false;
    }


//    private void getMovingDirection(int goalY) {
////        float diffY = goalY - (float) this.entity.posY;
//        float diffY = goalY - (float) this.entity.getEntityBoundingBox().minY + AIConstants.ENTITY_MIN_Y_RESERVE_F;
//        if (diffY == 0)
//            this.movingDirection = (byte) 0;
//        else if (diffY > 0)
//            this.movingDirection = (byte) 1;
//        else if (diffY < 0)
//            this.movingDirection = (byte) -1;
//    }


    public boolean canBreak(IBlockState state, BlockPos pos) {
//        if (state.getMaterial() == Material.AIR) {
//            return false;
//        }
        if (ComplexFreeSpaceChecker.isEmptyBlock(
                this.world, pos, state,
                true, false, false)
        ) {
            return false;
        }

        if (!this.config.breakTileEntities && state.getBlock().hasTileEntity(state)) {
            return false;
        }

        return true;
    }


    @Override
    public EnumReachTargetAI getVariant() {
        return EnumReachTargetAI.DIGGING;
    }

    @Override
    public void stopAdvancedReaching() {
        this.forceStop = true;
        this.reachingLauncher.markMethodAsTurnedOff(this);

        this.customNavigator.disableDiggingMode();

        this.resetSelectedOrDestroyedPoses();

        this.diggingEnded(); // TODO правильно ли вызывать это здесь?
    }


    private void resetSelectedOrDestroyedPoses() {
        this.selectedOrDestroyedX.clear();
        this.selectedOrDestroyedY.clear();
        this.selectedOrDestroyedZ.clear();
    }

    private void markBlockSelectedOrDestroyed(final BlockPos blockPos) {
        this.selectedOrDestroyedX.add(blockPos.getX());
        this.selectedOrDestroyedY.add(blockPos.getY());
        this.selectedOrDestroyedZ.add(blockPos.getZ());
    }

    public boolean isSelectedOrDestroyedBlock(final PathPoint point) {
//        return isSelectedOrDestroyedBlock(point.x, point.y, point.z);
        return isSelectedOrDestroyedBlock(point.x, findActualFloorY(this.world, point.x, point.y, point.z, 2), point.z);
    }

    public boolean isSelectedOrDestroyedBlock(final BlockPos pos) {
        // TODO remove debug
        System.out.println("Check... " + pos);
        return isSelectedOrDestroyedBlock(pos.getX(), pos.getY(), pos.getZ());
    }

    public boolean isSelectedOrDestroyedBlock(final int x, final int y, final int z) {
        int index = 0;
        while (index <= this.selectedOrDestroyedX.size() - 1) {
            int storedX = this.selectedOrDestroyedX.getInt(index);
            if (storedX != x) {
                index++;
                continue;
            }

            if (this.selectedOrDestroyedY.getInt(index) == y && this.selectedOrDestroyedZ.getInt(index) == z) {
                // TODO remove debug
                System.out.println("Is selected or destroyed!");
                return true;

            } else {
                index++;
                continue;
            }
        }

//        // TODO remove debug
//        System.out.println("False!");
        printLists();

        return false;
    }

    // TODO remove debug
    private void printLists() {
        for (StackTraceElement element : Thread.currentThread().getStackTrace()) {
            if (element.getClassName().contains("PathFinder")) {
                return;
            }
        }
        // TODO remove debug
        System.out.println("Not selected or destroyed!");
        StringBuilder string = new StringBuilder();
        for (int i = 0; i < this.selectedOrDestroyedX.size(); i++) {
            string.append(" {")
                    .append(this.selectedOrDestroyedX.getInt(i))
                    .append(", ").append(this.selectedOrDestroyedY.getInt(i))
                    .append(", ").append(this.selectedOrDestroyedZ.getInt(i))
                    .append("} ");
        }
        System.out.println(string.toString());
    }


    public static EntityAIDigging getTask(EntityLiving mob) {
        for (final EntityAITasks.EntityAITaskEntry entry : mob.tasks.taskEntries) {
            if (entry.action instanceof EntityAIDigging) {
                return (EntityAIDigging) entry.action;
            }
        }

        return null;
    }
}