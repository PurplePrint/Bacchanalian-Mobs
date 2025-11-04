package com.purplerupter.bacchanalianmobs.pathfinding.old2;

import com.purplerupter.bacchanalianmobs.aaa.NewWalkNodeProcessor;
import com.purplerupter.bacchanalianmobs.aaalib.provider.entity.EntityLivingDataProvider;
import com.purplerupter.bacchanalianmobs.pathfinding.CustomPathHeap;
import com.purplerupter.bacchanalianmobs.pathfinding.ExtendedPath;
import com.purplerupter.bacchanalianmobs.pathfinding.ExtendedPathPoint;
import com.purplerupter.bacchanalianmobs.pathfinding.newattempt.PurpleNavigateGround;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.pathfinding.Path;
import net.minecraft.pathfinding.PathFinder;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;

import javax.annotation.Nullable;

public class CustomPathFinder extends PathFinder {

    public final ExtendedPathPoint[] pathOptions = new ExtendedPathPoint[32];
    public final CustomPathHeap path = new CustomPathHeap();

//    private final CustomWalkNodeProcessor customWalkNodeProcessor;
    private final NewWalkNodeProcessor newWalkNodeProcessor;
    private final EntityLiving mob;

    private final short hashIndex;

    public EntityLiving getMob() {
        return this.mob;
    }

    public void disableDigging() {
        this.newWalkNodeProcessor.disableDigging();
    }

    public void enableDigging() {
        this.newWalkNodeProcessor.enableDigging();
    }

//    public CustomPathFinder(final PurpleNavigateGround navigateGround, final CustomWalkNodeProcessor nodeProcessor, final EntityLiving mob) {
    public CustomPathFinder(final PurpleNavigateGround navigateGround, final NewWalkNodeProcessor nodeProcessor, final EntityLiving mob) {
        super(nodeProcessor);

        this.newWalkNodeProcessor = nodeProcessor;
        this.mob = mob;

        this.hashIndex = navigateGround.getPathFinderIndex();
    }

//    public final CustomWalkNodeProcessor getActualNodeProcessor() {
    public final NewWalkNodeProcessor getActualNodeProcessor() {
        return this.newWalkNodeProcessor;
    }

    /**
     * Родительский метод
     */
    @Override
    @Nullable
//    @Deprecated
    public Path findPath(final IBlockAccess worldIn, final EntityLiving entitylivingIn, final Entity targetEntity, final float maxDistance)
    {
        return this.findPath(worldIn, entitylivingIn, targetEntity.posX, targetEntity.getEntityBoundingBox().minY, targetEntity.posZ, maxDistance);
    }

    /**
     * Родительский метод
     */
    @Override
    @Nullable
//    @Deprecated
    public Path findPath(final IBlockAccess worldIn, final EntityLiving entitylivingIn, final BlockPos targetPos, final float maxDistance)
    {
        return this.findPath(worldIn, entitylivingIn, (targetPos.getX() + 0.5F), (targetPos.getY() + 0.5F), (targetPos.getZ() + 0.5F), maxDistance);
    }

    /**
     * Родительский метод
     */
    // этот метод выполняется в многопотоке, но в нём используется настоящий Entity! Это критическая ошибка.
    @Override
    @Nullable
//    @Deprecated
    public Path findPath(
            final IBlockAccess worldIn, final EntityLiving entitylivingIn,
            final double x, final double y, final double z, final float maxDistance
    ) {
//        // TODO remove debug
//        System.out.println(this.getClass().getSimpleName() + " // " + this.nodeProcessor.getClass().getSimpleName());

        this.path.clearPath();
//        this.getActualNodeProcessor().init(worldIn, entitylivingIn);
        this.getActualNodeProcessor().init(worldIn, EntityLivingDataProvider.getProvider(entitylivingIn));
        final ExtendedPathPoint pathpoint = this.getActualNodeProcessor().getStart();
        final ExtendedPathPoint pathpoint1 = this.getActualNodeProcessor().getPathPointToCoords(x, y, z);
        final Path path = this.findPathAAA(pathpoint, pathpoint1, maxDistance);
        this.getActualNodeProcessor().postProcess();
        return path;

//        Crash.crashGame();
//        return null;
    }

    @Nullable
    public ExtendedPath findPath_Actual(final IBlockAccess worldIn, final EntityLivingDataProvider entitylivingIn, final Entity targetEntity, final float maxDistance)
    {
        return this.findPath_Actual(worldIn, entitylivingIn, targetEntity.posX, targetEntity.getEntityBoundingBox().minY, targetEntity.posZ, maxDistance);
    }

    @Nullable
    public ExtendedPath findPath_Actual(final IBlockAccess worldIn, final EntityLivingDataProvider entitylivingIn, final BlockPos targetPos, final float maxDistance)
    {
        return this.findPath_Actual(worldIn, entitylivingIn, (targetPos.getX() + 0.5F), (targetPos.getY() + 0.5F), (targetPos.getZ() + 0.5F), maxDistance);
    }

//    private final List<BlockPos> debugVisualisationList = new ArrayList<>();
//    private final Map<BlockPos, IBlockState> previousBlockState = new HashMap<>();

    @Nullable
    public ExtendedPath findPath_Actual(
            final IBlockAccess worldIn, final EntityLivingDataProvider entitylivingIn,
            final double x, final double y, final double z, final float maxDistance
    ) {
        this.path.clearPath();
        this.getActualNodeProcessor().init(worldIn, entitylivingIn);
        final ExtendedPathPoint pathpoint = this.getActualNodeProcessor().getStart();
        final ExtendedPathPoint pathpoint1 = this.getActualNodeProcessor().getPathPointToCoords(x, y, z);
        final ExtendedPath path = this.findPathAAA(pathpoint, pathpoint1, maxDistance);
        this.getActualNodeProcessor().postProcess();

        return path;
    }

    @Nullable
    public ExtendedPath findPathAAA(final ExtendedPathPoint startPoint, final ExtendedPathPoint goalPoint, final float maxDistance)
    {
        startPoint.totalPathDistance = 0.0F;
        startPoint.distanceToNext = startPoint.distanceManhattan(goalPoint);
        startPoint.distanceToTarget = startPoint.distanceToNext;
        this.path.clearPath();
        this.closedSet.clear(); // бесполезное поле
        this.path.addPoint(startPoint);
        ExtendedPathPoint closestSoFar = startPoint;
        int iterations = 0;

        while (!this.path.isPathEmpty())
        {
            ++iterations;

//            if (iterations >= 200) {
//            if (iterations >= 1200) {
            if (iterations >= 600) {
                break;
            }

            final ExtendedPathPoint current = this.path.dequeue();

            if (current.equals(goalPoint)) {
                closestSoFar = goalPoint;
                break;
            }

            if (current.distanceManhattan(goalPoint) < closestSoFar.distanceManhattan(goalPoint)) {
                closestSoFar = current;
            }

            current.visited = true;
            final int optionsCount = this.getActualNodeProcessor().findPathOptions(this.pathOptions, current, goalPoint, maxDistance);

//            // TODO remove debug
//            if (this.pathOptions.length > 0) {
////                System.out.println("Options count: " + this.pathOptions.length);
//                System.out.println("====  =====  =====");
//            }

            for (int k = 0; k < optionsCount; ++k) {
                final ExtendedPathPoint possibleStep = this.pathOptions[k];

                final float stepCost = current.distanceManhattan(possibleStep);
                possibleStep.distanceFromOrigin = current.distanceFromOrigin + stepCost;
                possibleStep.cost = stepCost + possibleStep.costMalus;
                final float tentativeG = current.totalPathDistance + possibleStep.cost;

//                // TODO remove debug
//                System.out.println("A path option {" + possibleStep.x + ", " + possibleStep.y + ", " + possibleStep.z + "}." +
//                        " costMalus: " + possibleStep.costMalus + " || cost: " + possibleStep.cost + " || block at this point: "
//                        + this.mob.world.getBlockState(new BlockPos(possibleStep.x, possibleStep.y, possibleStep.z)).getBlock().getRegistryName());

                if (possibleStep.distanceFromOrigin < maxDistance
                        && (!possibleStep.isAssigned() || tentativeG < possibleStep.totalPathDistance)) {

//                    // TODO remove debug
//                    System.out.println("A path option {" + possibleStep.x + ", " + possibleStep.y + ", " + possibleStep.z + "}." +
//                            " costMalus: " + possibleStep.costMalus + " || cost: " + possibleStep.cost + " || block at this point: "
//                            + this.mob.world.getBlockState(new BlockPos(possibleStep.x, possibleStep.y, possibleStep.z)).getBlock().getRegistryName());

                    possibleStep.setPreviousPoint(current);
                    possibleStep.totalPathDistance = tentativeG;
                    possibleStep.distanceToNext = possibleStep.distanceManhattan(goalPoint) + possibleStep.costMalus;

                    if (possibleStep.isAssigned()) {
                        this.path.changeDistance(possibleStep, possibleStep.totalPathDistance + possibleStep.distanceToNext);

                    } else {
                        possibleStep.distanceToTarget = possibleStep.totalPathDistance + possibleStep.distanceToNext;
                        this.path.addPoint(possibleStep);
                    }
                }
            }

//            // TODO remove debug
//            if (this.pathOptions.length > 0)
//                System.out.println("====  =====  =====");

        }

        if (closestSoFar == startPoint) {
            return null;

        } else {
            return this.createPath(startPoint, closestSoFar);
        }
    }

    public ExtendedPath createPath(final ExtendedPathPoint start, final ExtendedPathPoint end) {
        int i = 1;

        for (ExtendedPathPoint pathpoint = end; pathpoint.getPrevious() != null; pathpoint = pathpoint.getPrevious())
        {
            ++i;
        }

        ExtendedPathPoint[] apathpoint = new ExtendedPathPoint[i];
        ExtendedPathPoint pathpoint1 = end;
        --i;

        for (apathpoint[i] = end; pathpoint1.getPrevious() != null; apathpoint[i] = pathpoint1)
        {
            pathpoint1 = pathpoint1.getPrevious();
            --i;
        }

        return new ExtendedPath(apathpoint);
    }


    @Override
    public int hashCode() {
        return this.hashIndex;
    }

    @Override
    public boolean equals(final Object obj) {
        if (this == obj)
            return true;
        if (!(obj instanceof CustomPathFinder))
            return false;

        final CustomPathFinder that = (CustomPathFinder) obj;
        return this.getMob().getEntityId() == that.getMob().getEntityId(); // TODO костыль (но этот метод и не будет никогда вызван)
    }

}