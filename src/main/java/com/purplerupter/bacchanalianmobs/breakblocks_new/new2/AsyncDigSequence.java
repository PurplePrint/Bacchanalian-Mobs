package com.purplerupter.bacchanalianmobs.breakblocks_new.new2;

import com.purplerupter.bacchanalianmobs.aaalib.exec.IAsyncExecutor;
import com.purplerupter.bacchanalianmobs.aitemplate.asequence.AsyncSequenceEntityAI;
import com.purplerupter.bacchanalianmobs.aiutils.BlockAboveAbyss;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.pathfinding.Path;
import net.minecraft.pathfinding.PathPoint;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.text.TextComponentString;

public class AsyncDigSequence extends AsyncSequenceEntityAI<BlockPos> {

    private final EntityLivingBase target; // TODO 'target' is final!
    private BlockPos curBlock;
    private int scanTick = 0;

    public BlockPos getCurBlock() {
        return this.curBlock;
    }

    public AsyncDigSequence(
            final IAsyncExecutor executor, final boolean asyncMode,
            final EntityLiving digger, final EntityLivingBase target
    ) {
        super(executor, asyncMode, digger);
        this.target = target;
    }

    @Override
    protected void define() {

        // === Добавляем единственный асинхронный шаг ===
        ADD_STEP(ctx -> {
            BlockPos pos = processNextDigTarget();
            return ctx.returnValue(pos);
        });

        // === Задаём обработчик результата ===
        RETURN(blockPos -> {
            // TODO remove debug
            if (blockPos != null) {
                System.out.println("A digging block was found: " + blockPos);
                this.world.getMinecraftServer().addScheduledTask(() -> {
                    this.world.setBlockState(
                            blockPos,
                            Blocks.GLASS.getDefaultState()
                    );
                    for (EntityPlayer player : this.world.playerEntities) {
                        player.sendMessage(new TextComponentString("New digging block: " + blockPos));
                    }
                });
            } else {
                System.out.println("No matching block found");
            }
        });
    }

    // === Асинхронная логика ===
    private BlockPos processNextDigTarget() { // Аналог для метода 'processCurBlock()' из оригинала
        if (useCurBlockCondition()) {
            System.out.println("Use current block"); // TODO remove debug
            return this.curBlock;
        }

        BlockPos next = getNextBlock();
        this.curBlock = next;
        return next;
    }


    private boolean useCurBlockCondition() {
        return curBlock != null
                && entity.getDistanceSq(curBlock) <= 16.0
                && canHarvest(entity, curBlock)
                && (this.world.getBlockState(curBlock).getMaterial().blocksMovement()); // Чтобы моб не выбирал блоком для копания блок воздуха
    }

    private BlockPos getNextBlock() {
        BlockPos result = getPosFromPath(entity, target, 5.0);
//        if (result == null) {
        if (result == null && false) { // TODO for debug
            System.out.println("Fallback to roughly block selection"); // TODO remove debug
            result = getPosFallbackRough(entity);
        }
        return result;
    }

    private BlockPos getPosFromPath(EntityLiving entity, EntityLivingBase target, double dist) {
        // Этот метод теперь тоже выполняется асинхронно
        // можно безопасно делать rayTrace и математику

        System.out.println("Get pos from path"); // TODO remove debug

        final int diggerWidth = MathHelper.ceil(entity.width);
        final int diggerHeight = MathHelper.ceil(entity.height);
        final int passMax = diggerWidth * diggerWidth * diggerHeight;

        final int y = scanTick % diggerHeight;
        final int x = (scanTick % (diggerWidth * diggerHeight)) / diggerHeight;
        final int z = scanTick / (diggerWidth * diggerHeight);
        final double rayX = x + Math.floor(entity.posX) + 0.5 - diggerWidth / 2.0F;
        final double rayY = y + Math.floor(entity.posY) + 0.5;
        final double rayZ = z + Math.floor(entity.posZ) + 0.5 - diggerWidth / 2.0F;

        Vec3d rayOrigin = new Vec3d(rayX, rayY, rayZ);
        Vec3d rayGoal = getRealGoalFromPath(entity);
//        if (rayGoal == null)
//            return null;
        if (rayGoal == null) {
            System.err.println("Ray goal is null"); // TODO remove debug
            return null;
        }

        rayGoal = rayGoal.add(new Vec3d(x - diggerWidth / 2.0, y, z - diggerWidth / 2.0));

        Vec3d direction = rayGoal.subtract(rayOrigin);
        Vec3d norm = normalizeDirection(direction);
        rayGoal = rayOrigin.add(norm.scale(dist));

        RayTraceResult ray = world.rayTraceBlocks(rayOrigin, rayGoal, false, true, false);
        scanTick = (scanTick + 1) % passMax;

        if (ray != null && ray.typeOfHit == RayTraceResult.Type.BLOCK) {
            BlockPos pos = ray.getBlockPos();
//            if (BlockAboveAbyss.isBlockAboveAbyss(world, pos, (short) Math.ceil(entity.height)))
//                return null;
            if (BlockAboveAbyss.isBlockAboveAbyss(world, pos, (short) Math.ceil(entity.height))) {
                System.err.println("Block above abyss"); // TODO remove debug
                return null;
            }

//            if (canHarvest(entity, pos))
//                return pos;
            if (canHarvest(entity, pos)) {
                System.out.println("Can harvest, return this pos"); // TODO remove debug
                return pos;
            }
        }

        System.err.println("Null"); // TODO remove debug
        return null;
    }

    private Vec3d normalizeDirection(Vec3d dir) {
        double absX = Math.abs(dir.x);
        double absY = Math.abs(dir.y);
        double absZ = Math.abs(dir.z);
        if (absY >= absX && absY >= absZ) {
            return new Vec3d(
                    Math.signum(dir.x) * 0.5,
                    Math.signum(dir.y),
                    Math.signum(dir.z) * 0.5
            ).normalize();
        } else {
            return new Vec3d(
                    Math.signum(dir.x),
                    Math.signum(dir.y) * 0.5,
                    Math.signum(dir.z)
            ).normalize();
        }
    }

//    private Vec3d getRealGoalFromPath(EntityLiving entity) {
//        Path path = entity.getNavigator().getPath();
////        if (path == null || path.isFinished())
////            return null;
//        if (path == null || path.isFinished()) {
//            System.err.println("Path is null or finished"); // TODO remove debug
//            return null;
//        }
//
//        // TODO remove debug
//        // TODO important debug
//        System.out.println("Path: " + path + " || index/length: " + path.getCurrentPathIndex() + "/" + path.getCurrentPathLength());
//
//        int currentIndex = path.getCurrentPathIndex();
//        PathPoint next1 = path.getCurrentPathLength() > currentIndex + 1
//                ? path.getPathPointFromIndex(currentIndex + 1)
//                : null;
//
////        if (next1 == null)
////            return null;
////        if (entity.getDistance(next1.x, next1.y, next1.z) < 1.0D)
////            return null;
//        if (next1 == null) {
//            System.err.println("The 'next1' is null"); // TODO remove debug
//            return null;
//        }
////        if (entity.getDistance(next1.x, next1.y, next1.z) < 1.0D) {
////            System.err.println("Too close distance"); // TODO remove debug
////            return null;
////        }
//
//        return new Vec3d(next1.x + 0.5, next1.y + 0.45 + entity.height / 2.0, next1.z + 0.5);
//    }

    private Vec3d getRealGoalFromPath(EntityLiving entity) {
        Path path = entity.getNavigator().getPath();
        if (path == null || path.getCurrentPathLength() == 0) {
            // TODO remove debug
            System.err.println("Path is null or empty");
            return null;
        }

        int currentIndex = Math.min(path.getCurrentPathIndex(), path.getCurrentPathLength() - 1);
        PathPoint current = path.getPathPointFromIndex(currentIndex);

        // Если есть следующая точка — отлично
        PathPoint next = (currentIndex + 1 < path.getCurrentPathLength())
                ? path.getPathPointFromIndex(currentIndex + 1)
                : current; // <-- fallback: берём текущую

        return new Vec3d(
                next.x + 0.5,
                next.y + 0.45 + entity.height / 2.0,
                next.z + 0.5
        );
    }

    private boolean canHarvest(EntityLiving entity, BlockPos pos) {
        // Проверка допустимости ломки блока (пример)
        return true;
    }

    private BlockPos getPosFallbackRough(EntityLiving entity) {
        // Простейший fallback — блок под ногами
        return new BlockPos(entity);
    }
}