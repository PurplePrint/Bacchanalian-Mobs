package com.purplerupter.bacchanalianmobs.breakblocks.ai.old3;

import com.purplerupter.bacchanalianmobs.aaalib.util.math.Square;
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
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAITasks;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.pathfinding.Path;
import net.minecraft.pathfinding.PathNavigate;
import net.minecraft.pathfinding.PathPoint;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.common.util.FakePlayer;

public class EntityAIBlockBreakingOLD extends EntityAIBase implements IReachingMethod {

//    private final IntOpenHashSet destroyedX = new IntOpenHashSet();
//    private final IntOpenHashSet destroyedY = new IntOpenHashSet();
//    private final IntOpenHashSet destroyedZ = new IntOpenHashSet();

    private final IntArrayList selectedOrDestroyedX = new IntArrayList();
    private final IntArrayList selectedOrDestroyedY = new IntArrayList();
    private final IntArrayList selectedOrDestroyedZ = new IntArrayList();

    private void resetSelectedOrDestroyedPoses() {
        // TODO remove debug
        System.out.println("resetSelectedOrDestroyedPoses!");

        this.selectedOrDestroyedX.clear();
        this.selectedOrDestroyedY.clear();
        this.selectedOrDestroyedZ.clear();
    }

    private void markBlockSelectedOrDestroyed(final BlockPos blockPos) {
        this.selectedOrDestroyedX.add(blockPos.getX());
        this.selectedOrDestroyedY.add(blockPos.getY());
        this.selectedOrDestroyedZ.add(blockPos.getZ());

        // TODO remove debug
        debugLists();
    }

    // TODO remove debug
    private void debugLists() {
        StringBuilder s = new StringBuilder();
        s.append("Update XYZ lists:  ");
        for (int i = 0; i < this.selectedOrDestroyedX.size(); i++) {
            s.append(" {")
                    .append(this.selectedOrDestroyedX.getInt(i)).append(", ")
                    .append(this.selectedOrDestroyedY.getInt(i)).append(", ")
                    .append(this.selectedOrDestroyedZ.getInt(i))
                    .append("} ");
        }
        System.out.println(s);
    }

    public boolean isSelectedOrDestroyedBlock(final PathPoint point) {
        return isSelectedOrDestroyedBlock(point.x, point.y, point.z);
    }

    public boolean isSelectedOrDestroyedBlock(final BlockPos pos) {
        return isSelectedOrDestroyedBlock(pos.getX(), pos.getY(), pos.getZ());
    }

    public boolean isSelectedOrDestroyedBlock(final int x, final int y, final int z) {
        // TODO remove debug
        debugLists();

        int index = Integer.MIN_VALUE;
        int counter = 0;
        for (final int i : this.selectedOrDestroyedX) {
            if (i == x) {
                index = counter;
                break;
            }
            counter++;
        }

        if (index == Integer.MIN_VALUE) {
            return false;
        }

        // Проверка X уже проведена выше
        return this.selectedOrDestroyedY.getInt(index) == y && this.selectedOrDestroyedZ.getInt(index) == z;
    }

    public static EntityAIBlockBreakingOLD getTask(EntityLiving mob) {
        for (final EntityAITasks.EntityAITaskEntry entry : mob.tasks.taskEntries) {
            if (entry.action instanceof EntityAIBlockBreakingOLD) {
                return (EntityAIBlockBreakingOLD) entry.action;
            }
        }

        return null;
    }

    private final EntityLiving entity;

    private EntityLivingBase target;
    private int scanIndex;
    private int scanIndexPrev = 0;
    private boolean priorityScanDone = false;  // флаг: уже сделали приоритетный проход?
    private BlockPos markedLoc;
    private BlockPos entityPos;
    private int digTimer;

    private boolean diggingInProcess = false;

    private final AdvancedReachingAI reachingLauncher;
    protected boolean forceStop = false; // TODO

    private final CustomMobBreaking config;

    private final PathNavigate navigator;
    private final ICustomNavigator customNavigator;

    public EntityAIBlockBreakingOLD(final EntityLiving entity, final AdvancedReachingAI reachingLauncher, final CustomMobBreaking config) {
        this.entity = entity;
        this.navigator = entity.getNavigator();
        this.customNavigator = getNavigator(this.navigator);
        this.reachingLauncher = reachingLauncher;
        this.config = config;
    }

    private ICustomNavigator getNavigator(final PathNavigate nav) {
        if (!(nav instanceof ICustomNavigator)) {
            return null;
        } else {
            return (ICustomNavigator) nav;
        }
    }

    public boolean isDiggingRightNow() {
        return this.diggingInProcess;
    }

    private void diggingStarted() {
        this.diggingInProcess = true;
    }

    private void diggingEnded() {
        this.diggingInProcess = false;
    }

    @Override
    public boolean shouldExecute() {
        // TODO remove debug
        System.out.println("Attack target: " + this.entity.getAttackTarget());

        if (this.customNavigator == null || this.reachingLauncher == null) {
            // TODO remove debug
            System.out.println("01");
            return false;
        }

        if (this.forceStop) {
            // TODO remove debug
            System.out.println("force stop");
            return false;
        }

        if (!this.reachingLauncher.isThisReachingMethodAllowed(this)) { // отдельные проверки для каждого вида досягаемости, вместо общего 'unreachable'
            diggingEnded();
            // TODO remove debug
            System.out.println("02");
            return false;
        }

        this.target = this.entity.getAttackTarget();

        /*
        Не сработает, если моб прыгает (потому что следующий узел пути находится выше, но в стене, которую нужно копать)
         */
        if (this.entity.ticksExisted % 10 == 0
                && this.target != null && this.entity.getDistanceSq(this.target) > 1D
//                && (this.entity.onGround || this.entity.world.getBlockState(new BlockPos(this.entity.posX, this.entity.posY - 1, this.entity.posZ)).getMaterial().blocksMovement())
                && (this.entity.onGround || true) // TODO придумать условие по-надёжнее
        ) {

            BlockPos blockPos = this.getBlock(this.entity);

            if (blockPos == null) {
                // TODO remove debug
                System.out.println("03");
                diggingEnded();
                return false;
            }

            ItemStack item = this.entity.getHeldItemMainhand();
            ItemStack itemOffhand = this.entity.getHeldItemOffhand();
            IBlockState block = this.entity.world.getBlockState(blockPos);

            if (DiggingHelperMethods.canHarvest(block, item) || DiggingHelperMethods.canHarvest(block, itemOffhand)) {
                this.markedLoc = blockPos;
                this.entityPos = this.entity.getPosition();
                diggingStarted();
                // TODO remove debug
                System.out.println("04");
                return true;

            } else {
                diggingEnded();
                // TODO remove debug
                System.out.println("05");
                return false;
            }
        }

        // TODO remove debug
        System.out.println("06");
        diggingEnded();
        return false;
    }

    @Override
    public boolean shouldContinueExecuting() {
        // TODO remove debug
        if (this.target == null) {
            System.out.println("should-01");
        }
        if (this.entity == null) {
            System.out.println("should-02");
        }
        if (!this.target.isEntityAlive()) {
            System.out.println("should-03");
        }
        if (!this.entity.isEntityAlive()) {
            System.out.println("should-04");
        }
        if (this.markedLoc == null) {
            System.out.println("should-05");
        }
        if (this.entityPos == null) {
            System.out.println("should-06");
        }
        if (!this.entityPos.equals(this.entity.getPosition())) {
            System.out.println("should-07-hmm"); // here
        }
        if (!(this.entity.getDistanceSq(this.target) > 1D)) {
            System.out.println("should-08");
        }
        if (!(this.target.onGround || this.target instanceof FakePlayer || !this.entity.canEntityBeSeen(this.target))) {
            System.out.println("should-09");
        }

        return this.target != null && this.entity != null && this.target.isEntityAlive() && this.entity.isEntityAlive()
//                && this.markedLoc != null && this.entityPos != null && this.entityPos.equals(this.entity.getPosition())
//                && this.markedLoc != null && this.entityPos != null && (this.entityPos.equals(this.entity.getPosition()) || !this.entity.onGround) // В прыжке, а прыжок происходит, когда следующий узел пути выше текущей позиции моба (когда лестница наверх)
                && this.markedLoc != null && this.entityPos != null
                && this.entity.getDistanceSq(this.target) > 1D
//                && (this.target.onGround || !this.entity.canEntityBeSeen(this.target));
//                && this.target.onGround;
                && (this.target.onGround || this.target instanceof FakePlayer || !this.entity.canEntityBeSeen(this.target));
    }

    @Override
    public void resetTask() {
        // TODO remove debug
        System.out.println("resetTask");
        this.digTimer = 0;
        if (this.markedLoc != null) {
            this.entity.world.sendBlockBreakProgress(this.entity.getEntityId(), this.markedLoc, -1);
        }
        this.markedLoc = null;
        diggingEnded();
        this.forceStop = false;
//        resetSelectedOrDestroyedPoses();
        resetScanIndex();
    }

    private void resetScanIndex() {
        this.scanIndexPrev = this.scanIndex;
        this.scanIndex = 0;
    }

    @Override
    public void updateTask() {
        // TODO remove debug
        System.out.println("tick-01");
        diggingStarted();
        if (this.markedLoc == null || this.entity.world.getBlockState(this.markedLoc).getMaterial() == Material.AIR) {
            this.digTimer = 0;
            // TODO remove debug
            System.out.println("tick-02");
            return;
        }
        IBlockState state = this.entity.world.getBlockState(this.markedLoc);
        this.digTimer++;

        float blockStrength = DiggingHelperMethods.getBlockStrength(this.entity, state, this.entity.world, this.markedLoc) * (this.digTimer + 1);
        if (blockStrength >= 1F) {
            this.digTimer = 0;
            ItemStack item = this.entity.getHeldItemMainhand();
            ItemStack itemOff = this.entity.getHeldItemOffhand();
            boolean canHarvest = DiggingHelperMethods.canHarvest(state, item) || DiggingHelperMethods.canHarvest(state, itemOff);
////            if(ConfigHandler.useCoroUtil)
//            if(false)
////                TileEntityRepairingBlock.replaceBlockAndBackup(this.living.world, this.markedLoc, ConfigHandler.repairTick);
//                System.out.println();
//            else
//                this.living.world.destroyBlock(this.markedLoc, canHarvest);
            this.entity.world.destroyBlock(this.markedLoc, canHarvest);
            markBlockSelectedOrDestroyed(this.markedLoc);
            this.markedLoc = null;
            // TODO Вероятно, здесь кроется проблема с тем что во время копания моб использует пути без сокращения.
            //  Объяснение логичное: Пути сокращаются только сразу после построения один раз;
            //  'getPathToEntityLiving()' берёт старый путь, уже сокращённый, но сокращённый до точки,
            //  которая была перед копаемым блоком; после вскапывания блока путь больше не сокращается до тех пор
            //  пока не будет построен новый путь.
            this.navigator.setPath(
                    this.customNavigator.shortenPathAfterDigging(
                            this.entity.getNavigator().getPathToEntityLiving(this.target)
                    ),
//                    1D // TODO speed source?
                    this.entity.getAIMoveSpeed()
            );

            // TODO remove debug
            System.out.println("tick-03");

        } else {
            if (this.digTimer % 5 == 0) {
                SoundType sound = state.getBlock().getSoundType(state, this.entity.world, this.markedLoc, this.entity);
                this.entity.getNavigator().setPath(
                        this.entity.getNavigator().getPathToPos(this.markedLoc),
//                        1D // TODO speed source?
                        this.entity.getAIMoveSpeed()
                );
//                this.living.world.playSound(null, this.markedLoc, ConfigHandler.useBlockBreakSound ? sound.getBreakSound() : SoundEvents.BLOCK_NOTE_BASS, SoundCategory.BLOCKS, 2F, 0.5F);
                this.entity.world.playSound(null, this.markedLoc, false ? sound.getBreakSound() : SoundEvents.BLOCK_NOTE_BASS, SoundCategory.BLOCKS, 2F, 0.5F);
                this.entity.swingArm(EnumHand.MAIN_HAND);
                this.entity.getLookHelper().setLookPosition(
                        this.markedLoc.getX(),
                        this.markedLoc.getY(),
                        this.markedLoc.getZ(),
                        0.0F, 0.0F
                );
                this.entity.world.sendBlockBreakProgress(this.entity.getEntityId(), this.markedLoc, (int) (blockStrength) * this.digTimer * 10);
                // TODO remove debug
                System.out.println("tick-04");
            }
            // TODO remove debug
            System.out.println("tick-05");
        }
    }

//    public BlockPos getBlock(EntityLiving entityLiving) {
//        BlockPos entityPos = entityLiving.getPosition();
//
//        Path path = entityLiving.getNavigator().getPath();
//        boolean goingUp = false;
//        boolean goingDown = false;
//        EnumFacing facingToTarget = entityLiving.getHorizontalFacing(); // fallback
//
//        if (path != null && path.getCurrentPathIndex() + 1 < path.getCurrentPathLength()) {
//
//            PathPoint next = path.getPathPointFromIndex(path.getCurrentPathIndex() + 1);
////            if (this.entity.getDistanceSq(next.x, this.entity.posY, next.z) <= 4.0D) {
//            if (this.entity.getDistanceSq(next.x, this.entity.posY, next.z) <= Square.square(MathHelper.ceil(1.0F + this.entity.width))) {
//
//                double dx = next.x - entityLiving.posX;
//                double dy = next.y - entityLiving.posY;
//                double dz = next.z - entityLiving.posZ;
//
//                goingUp   = dy > 0.6;                // поднимаемся минимум на блок
//                goingDown = dy < -0.6;               // спускаемся минимум на блок
//
//                // Определяем основное горизонтальное направление к следующей точке
//                if (Math.abs(dx) >= Math.abs(dz)) {
//                    facingToTarget = dx > 0 ? EnumFacing.EAST : EnumFacing.WEST;
//                } else {
//                    facingToTarget = dz > 0 ? EnumFacing.SOUTH : EnumFacing.NORTH;
//                }
//            }
//        }
//
//        BlockPos frontCheck = entityLiving.getPosition().offset(facingToTarget);
//
//        int digWidth = Math.max(1, MathHelper.ceil(entityLiving.width));
//        int digHeight = Math.max(1, MathHelper.ceil(entityLiving.height));
//
////        int passMax = digWidth * digWidth * digHeight;
////        int x = this.scanIndex % digWidth - (digWidth / 2);
////        int y = this.scanIndex / (digWidth * digWidth);
////        int z = (this.scanIndex % (digWidth * digWidth)) / digWidth - (digWidth / 2);
//
//        int layerSize = digWidth * digWidth;
//        int effectiveHeight = digHeight;
//        if (goingUp || goingDown) {
//            effectiveHeight += Math.max(1, MathHelper.ceil(this.entity.stepHeight));
//        }
//        int passMax = layerSize * effectiveHeight;
//
//        // Теперь координаты (заменяем старые строки):
//        int x = this.scanIndex % digWidth - (digWidth / 2);
//        int z_rel = (this.scanIndex % layerSize) / digWidth;
//        int z = z_rel - (digWidth / 2);
//        int y_rel = this.scanIndex / layerSize;
//
//        int y;
//        if (goingDown) {
//            if (y_rel < digHeight) {
//                y = digHeight - 1 - y_rel;  // туловище: сверху вниз
//            } else {
//                y = -1;  // яма последней
//            }
//        } else {
//            y = y_rel;  // плоский/подъём: снизу вверх
//        }
//
//        IBlockState notFull = entityLiving.world.getBlockState(entityPos.add(x, y, z));
//        IBlockState block = entityLiving.world.getBlockState(frontCheck.add(x, y, z));
//        ItemStack item = entityLiving.getHeldItemMainhand();
//        ItemStack itemOff = entityLiving.getHeldItemOffhand();
//
////        if(ConfigHandler.breakableBlocks.canBreak(notFull) && (GeneralHelperMethods.canHarvest(notFull, item) || GeneralHelperMethods.canHarvest(notFull, itemOff))){
//        if (canBreak(notFull) && (DiggingHelperMethods.canHarvest(notFull, item) || DiggingHelperMethods.canHarvest(notFull, itemOff))) {
//            this.scanIndex = 0;
//            BlockPos pos = new BlockPos(entityPos.getX() + x, entityPos.getY() + y, frontCheck.getZ() + z);
//            markBlockSelectedOrDestroyed(pos);
//            return pos;
//
////        }else if(ConfigHandler.breakableBlocks.canBreak(block) && (GeneralHelperMethods.canHarvest(block, item) || GeneralHelperMethods.canHarvest(block, itemOff))){
//        } else if (canBreak(block) && (DiggingHelperMethods.canHarvest(block, item) || DiggingHelperMethods.canHarvest(block, itemOff))){
//            this.scanIndex = 0;
//            BlockPos pos = new BlockPos(frontCheck.getX() + x, frontCheck.getY() + y, frontCheck.getZ() + z);
//            markBlockSelectedOrDestroyed(pos);
//            return pos;
//        }
//
//        if (this.scanIndexPrev != 0) {
//
//            int scanIndexTemp = this.scanIndex;
//            this.scanIndex = this.scanIndexPrev;
//            // TODO твой выход
//
//        }
//
//        this.scanIndex = (this.scanIndex + 1) % passMax;
//        return null;
//    }

    public BlockPos getBlock(EntityLiving entityLiving) {
        BlockPos entityPos = entityLiving.getPosition();
        EnumFacing facingToTarget = entityLiving.getHorizontalFacing(); // fallback

        Path path = entityLiving.getNavigator().getPath();
        boolean goingUp = false;
        boolean goingDown = false;

        if (path != null && path.getCurrentPathIndex() + 1 < path.getCurrentPathLength()) {

            PathPoint next = path.getPathPointFromIndex(path.getCurrentPathIndex() + 1);
            if (this.entity.getDistanceSq(next.x, this.entity.posY, next.z) <= Square.of(MathHelper.ceil(1.0F + this.entity.width))) {

                double dx = next.x - entityLiving.posX;
                double dy = next.y - entityLiving.posY;
                double dz = next.z - entityLiving.posZ;

                goingUp = dy > 0.6;
                goingDown = dy < -0.6;
                if (Math.abs(dx) >= Math.abs(dz)) {
                    facingToTarget = dx > 0 ? EnumFacing.EAST : EnumFacing.WEST;
                } else {
                    facingToTarget = dz > 0 ? EnumFacing.SOUTH : EnumFacing.NORTH;
                }
            }
        }

        BlockPos frontCheck = entityPos.offset(facingToTarget);
        int digWidth = Math.max(1, MathHelper.ceil(entityLiving.width));
        int digHeight = Math.max(1, MathHelper.ceil(entityLiving.height));
        int layerSize = digWidth * digWidth;
        int extraStep = goingUp || goingDown ? Math.max(1, MathHelper.ceil(this.entity.stepHeight)) : 0;
        int effectiveHeight = digHeight + extraStep;
        int passMax = layerSize * effectiveHeight;

        // === Приоритетное сканирование центра (самое важное!) ===
        if (!this.priorityScanDone && this.scanIndexPrev != 0) {
            // Восстанавливаем предыдущий (успешный) индекс — это почти всегда центр
            int priorityIndex = this.scanIndexPrev;
            int px = priorityIndex % digWidth - (digWidth / 2);
            int pz_rel = (priorityIndex % layerSize) / digWidth;
            int pz = pz_rel - (digWidth / 2);
            int py_rel = priorityIndex / layerSize;
            int py = goingDown && py_rel < digHeight ? digHeight - 1 - py_rel : py_rel;

            BlockPos priorityPos = frontCheck.add(px, py, pz);
            IBlockState state = entityLiving.world.getBlockState(priorityPos);

            if (canBreak(state) && (DiggingHelperMethods.canHarvest(state, entityLiving.getHeldItemMainhand()) ||
                    DiggingHelperMethods.canHarvest(state, entityLiving.getHeldItemOffhand()))) {
                this.scanIndex = 0;
                this.priorityScanDone = true;  // на следующем тике начнём с 0
                markBlockSelectedOrDestroyed(priorityPos);
                return priorityPos;
            }
        }

        // === Обычное последовательное сканирование ===
        int x = this.scanIndex % digWidth - (digWidth / 2);
        int z_rel = (this.scanIndex % layerSize) / digWidth;
        int z = z_rel - (digWidth / 2);
        int y_rel = this.scanIndex / layerSize;
        int y = goingDown && y_rel < digHeight ? digHeight - 1 - y_rel : y_rel;

        IBlockState notFull = entityLiving.world.getBlockState(entityPos.add(x, y, z));
        IBlockState block = entityLiving.world.getBlockState(frontCheck.add(x, y, z));
        ItemStack item = entityLiving.getHeldItemMainhand();
        ItemStack itemOff = entityLiving.getHeldItemOffhand();

        if (canBreak(notFull) && (DiggingHelperMethods.canHarvest(notFull, item) || DiggingHelperMethods.canHarvest(notFull, itemOff))) {
            this.scanIndex = 0;
            this.scanIndexPrev = this.scanIndex;  // запоминаем центр как приоритет
            this.priorityScanDone = false;
            BlockPos pos = entityPos.add(x, y, z);
            markBlockSelectedOrDestroyed(pos);
            return pos;

        } else if (canBreak(block) && (DiggingHelperMethods.canHarvest(block, item) || DiggingHelperMethods.canHarvest(block, itemOff))) {
            this.scanIndex = 0;
            this.scanIndexPrev = this.scanIndex;  // ← вот тут запоминаем успешный индекс!
            this.priorityScanDone = false;
            BlockPos pos = frontCheck.add(x, y, z);
            markBlockSelectedOrDestroyed(pos);
            return pos;
        }

        // Ничего не нашли — переходим к следующему
        this.scanIndex++;
        if (this.scanIndex >= passMax) {
            this.scanIndex = 0;
            this.priorityScanDone = false;  // на следующем полном проходе снова попробуем приоритет
        }

        return null;
    }

//    public BlockPos getBlock(EntityLiving entityLiving) {
//        BlockPos entityPos = entityLiving.getPosition();
//
//        // Определяем, идёт ли моб вверх по текущему пути
//        boolean goingUp = false;
//        boolean goingDown = false;
//        Path path = entityLiving.getNavigator().getPath();
//        if (path != null && path.getCurrentPathIndex() + 1 < path.getCurrentPathLength()) {
//            PathPoint next = path.getPathPointFromIndex(path.getCurrentPathIndex() + 1);
//            double dy = next.y - entityLiving.posY;
//            goingUp = dy > 0.4;      // небольшая погрешность на случай дробного posY
//            goingDown = dy < -0.8;
//        }
//
//        final int digWidth = Math.max(1, MathHelper.ceil(entityLiving.width));
//        final int digHeight;
//        if (goingUp) {
//            digHeight = MathHelper.ceil(entityLiving.height) + Math.max(1, MathHelper.floor(entityLiving.stepHeight));
//        } else if (goingDown) {
//            // TODO
//            digHeight = MathHelper.ceil(entityLiving.height);
//        } else {
//            digHeight = MathHelper.ceil(entityLiving.height);
//        }
//
//        int layerSize = digWidth * digWidth;
//        int passMax = layerSize * digHeight;
//
//        int layerIndex = this.scanIndex / layerSize;
//        int inLayerIndex = this.scanIndex % layerSize;
//
//        // Если идёт вверх — сканируем с верхнего слоя вниз (приоритет потолку)
//        int layer = goingUp ? (digHeight - 1 - layerIndex) : layerIndex;
//
//        int yCenter = goingUp ? 1 : (goingDown ? -1 : 0);
//        int y = layer + yCenter - 1; // goingUp → y = 2,1,0 / обычный режим → y = -1,0,1 или 0,1,2
//
//        int half = digWidth / 2;
//        int x = inLayerIndex % digWidth - half;
//        int z = (inLayerIndex / digWidth) - half;
//
//        BlockPos frontPos = entityPos.offset(entityLiving.getHorizontalFacing()).add(x, y, z);
//        BlockPos selfPos = entityPos.add(x, y, z);
//
//        IBlockState frontState = entityLiving.world.getBlockState(frontPos);
//        IBlockState selfState = entityLiving.world.getBlockState(selfPos);
//
//        ItemStack main = entityLiving.getHeldItemMainhand();
//        ItemStack off = entityLiving.getHeldItemOffhand();
//
//        // Сначала проверяем блок впереди (front-first — правильнее, чем current-first)
//        if (canBreak(frontState) && canHarvest(frontState, main, off)) {
//            this.scanIndex = 0;
//            return frontPos;
//        }
//
//        // Свои блоки копаем только если y ≥ 0 (не роем под собой пол)
//        if (y >= 0 && canBreak(selfState) && canHarvest(selfState, main, off)) {
//            this.scanIndex = 0;
//            return selfPos;
//        }
//
//        this.scanIndex = (this.scanIndex + 1) % passMax;
//        return null;
//    }

//    public BlockPos getBlock(EntityLiving entityLiving) {
//        BlockPos entityPos = entityLiving.getPosition();
//
//        // === Динамический расчёт размеров туннеля под любой размер моба ===
//        int mobHeightBlocks = Math.max(1, MathHelper.ceil(entityLiving.height));              // сколько блоков занимает моб по высоте (1.95 → 2
//        int mobWidthBlocks  = Math.max(1, MathHelper.ceil(entityLiving.width));               // обычно 1 (0.6–1.0 ширины)
//
//        int stepHeight = Math.min(1, MathHelper.floor(entityLiving.stepHeight));
//
//        // Просвет, в котором моб гарантированно не застревает:
//        // - по высоте всегда +1 блок запаса сверху (иначе прыгает на месте при подъёме)
//        // - по ширине +1..2 блока запаса (чтобы не тёрся об углы при поворотах)
//        final int clearHeight = mobHeightBlocks + stepHeight;                             // 3 для гуманоидов, 2 для маленьких мобов
////        final int clearWidth  = Math.max(2, mobWidthBlocks + 1);                 // минимум 2, чтобы туннель был удобным
//
//        // === Определяем направление движения по пути (а не только facing) ===
//        Path path = entityLiving.getNavigator().getPath();
//        boolean goingUp = false;
//        boolean goingDown = false;
//        EnumFacing primaryFacing = entityLiving.getHorizontalFacing(); // fallback
//
//        if (path != null && path.getCurrentPathIndex() + 1 < path.getCurrentPathLength()) {
//            PathPoint next = path.getPathPointFromIndex(path.getCurrentPathIndex() + 1);
//
//            double dx = next.x - entityLiving.posX;
//            double dy = next.y - entityLiving.posY;
//            double dz = next.z - entityLiving.posZ;
//
//            goingUp   = dy > 0.6;                // поднимаемся минимум на блок
//            goingDown = dy < -0.6;               // спускаемся минимум на блок
//
//            // Определяем основное горизонтальное направление к следующей точке
//            if (Math.abs(dx) >= Math.abs(dz)) {
//                primaryFacing = dx > 0 ? EnumFacing.EAST : EnumFacing.WEST;
//            } else {
//                primaryFacing = dz > 0 ? EnumFacing.SOUTH : EnumFacing.NORTH;
//            }
//        }
//
//        final int layerSize = mobWidthBlocks * mobWidthBlocks;
//        final int totalLayers = clearHeight;
//        final int passMax = layerSize * totalLayers;
//
//        int currentLayer = this.scanIndex / layerSize;           // 0..clearHeight-1
//        int inLayerIndex = this.scanIndex % layerSize;
//
//        // === Порядок сканирования слоёв по высоте ===
//        // Подъём    → сначала верхние слои (потолок)
//        // Спуск     → сначала нижние слои (пол)
//        // Горизонталь → от ног вверх (сначала пол/ноги, потом голова)
//        int scanLayer;
//        if (goingUp) {
//            scanLayer = clearHeight - 1 - currentLayer;      // 2,1,0 для clearHeight=3
//        } else if (goingDown) {
//            scanLayer = currentLayer;                        // 0,1,2 — сначала пол
//        } else {
//            scanLayer = currentLayer + mobHeightBlocks - 1; // начинаем примерно с уровня ног моба и идём вверх
//            scanLayer = MathHelper.clamp(scanLayer, 0, clearHeight - 1);
//        }
//
//        // Относительная высота блока (y = 0 — уровень ног моба)
////        int y = scanLayer - (mobHeightBlocks - 1);               // для обычного моба y начинается с -1 или 0
//        int y = Math.min(1, scanLayer - (mobHeightBlocks - 1));               // для обычного моба y начинается с -1 или 0
//
//        // === Координаты внутри слоя ===
////        int half = mobWidthBlocks / 2;
//        int half = Math.min(1, mobWidthBlocks / 2);
////        int x = (inLayerIndex % mobWidthBlocks) - half;
//        int x = Math.min(1, (inLayerIndex % mobWidthBlocks) - half);
////        int z = (inLayerIndex / mobWidthBlocks) - half;
//        int z = Math.min(1, (inLayerIndex / mobWidthBlocks) - half);
//
//        // Позиция впереди моба (по направлению пути)
//        BlockPos frontOffset = new BlockPos(x, y, z);
//        BlockPos frontPos = entityPos.offset(primaryFacing).add(frontOffset);
//
//        // Позиция в теле/над мобом
//        BlockPos selfPos = entityPos.add(frontOffset);
//
//        IBlockState frontState = entityLiving.world.getBlockState(frontPos);
//        IBlockState selfState  = entityLiving.world.getBlockState(selfPos);
//
//        ItemStack main = entityLiving.getHeldItemMainhand();
//        ItemStack off  = entityLiving.getHeldItemOffhand();
//
//        boolean canHarvestFront = canBreak(frontState) && canHarvest(frontState, main, off);
//        boolean canHarvestSelf  = canBreak(selfState)  && canHarvest(selfState,  main, off);
//
//        // === Приоритеты копания ===
//        // 1. Всегда сначала блок впереди (чтобы не застревать)
//        if (canHarvestFront) {
//            this.scanIndex = 0;
//            markBlockSelectedOrDestroyed(frontPos);
//            return frontPos;
//        }
//
//        // 2. Свои блоки копаем только если они не ниже ног (y >= 0),
//        //    кроме случая спуска — тогда разрешаем копать пол под собой тоже
//        if (canHarvestSelf && (y >= 0 || goingDown)) {
//            this.scanIndex = 0;
//            markBlockSelectedOrDestroyed(selfPos);
//            return selfPos;
//        }
//
//        // Если ничего не нашли — следующий индекс
//        this.scanIndex = (this.scanIndex + 1) % passMax;
//        return null;
//    }

    private boolean canHarvest(IBlockState state, ItemStack main, ItemStack off) {
        return DiggingHelperMethods.canHarvest(state, main) || DiggingHelperMethods.canHarvest(state, off);
    }

    public boolean canBreak(IBlockState state) {
        if (state.getMaterial() == Material.AIR || false) {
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
//        // TODO remove debug
//        System.out.println("stopAdvancedReaching");

        this.forceStop = true;
        this.reachingLauncher.markMethodAsTurnedOff(this);

        this.customNavigator.disableDiggingMode();

        this.resetSelectedOrDestroyedPoses();
    }
}