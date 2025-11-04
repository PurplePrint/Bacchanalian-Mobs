package com.purplerupter.bacchanalianmobs.aaalib.blockpos;

import com.google.common.collect.AbstractIterator;
import com.purplerupter.bacchanalianmobs.aaalib.provider.entity.EntityDataProvider;
import net.minecraft.entity.Entity;
import net.minecraft.pathfinding.PathPoint;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

import java.util.Deque;
import java.util.ArrayDeque;
import java.util.Iterator;

/**
 * Получить мутируемый объект BlockPos из пула вместо того, чтобы создавать 'new Object' каждый раз.
 * Оптимизирует количество мусора в ОЗУ, когда за одну секунду нужно обработать тысячи и миллионы BlockPos с разными координатами.
 */
public class AsyncBlockPosPool {

//    public static final int LIMIT = 100;
    public static final int LIMIT = 300;

    // Один пул на поток
    private static final ThreadLocal<Deque<AnotherPooledMutableBlockPos>> POOL = ThreadLocal.withInitial(ArrayDeque::new);

    public static AnotherPooledMutableBlockPos retain() {
        return retain(0, 0, 0);
    }

    public static AnotherPooledMutableBlockPos retain(final Entity entity) {
        return retain(EntityDataProvider.getProvider(entity));
    }

    public static AnotherPooledMutableBlockPos retain(final EntityDataProvider entity) {
        return retain(
                entity.getPosX(),
                entity.getPosY(),
                entity.getPosZ()
        );
    }

    public static AnotherPooledMutableBlockPos retain(final BlockPos blockPos) {
        return retain(
                blockPos.getX(),
                blockPos.getY(),
                blockPos.getZ()
        );
    }

    public static AnotherPooledMutableBlockPos retain(final Vec3d vec3d) {
        return retain(
                (int) vec3d.x,
                (int) vec3d.y,
                (int) vec3d.z
        );
    }

    public static AnotherPooledMutableBlockPos retain(final PathPoint point) {
        return retain(
                point.x,
                point.y,
                point.z
        );
    }

    public static AnotherPooledMutableBlockPos retain(final double x, final double y, final double z) {
        return retain(
                (int) x,
                (int) y,
                (int) z
        );
    }

    // Получить объект из пула, либо создать новый
    public static AnotherPooledMutableBlockPos retain(final int x, final int y, final int z) {
        Deque<AnotherPooledMutableBlockPos> deque = POOL.get();
        AnotherPooledMutableBlockPos pos = deque.pollFirst(); // достаём первый

        if (pos == null) {
            pos = new AnotherPooledMutableBlockPos();
        }

        pos.setPos(x, y, z);
        return pos;
    }

    // Вернуть объект в пул
    public static void release(final AnotherPooledMutableBlockPos pos) {
        if (POOL.get().size() < LIMIT) {
            POOL.get().offerFirst(pos);
        }
    }

    public static void release(final AnotherPooledMutableBlockPos... poses) {
        final Deque<AnotherPooledMutableBlockPos> deque = POOL.get();
        final int spaceLeft = LIMIT - deque.size();

        if (spaceLeft >= poses.length) {
            for (final AnotherPooledMutableBlockPos pos : poses) {
                deque.offerFirst(pos);
            }

        } else {
            for (int i = 0; i < spaceLeft; i++) {
                final AnotherPooledMutableBlockPos pos = poses[i];
                deque.offerFirst(pos);
            }
        }
    }

    // TODO сделать свою реализацию этого кода, с использованием пула
//    public static Iterable<BlockPos> getAllInBox(final int x1, final int y1, final int z1, final int x2, final int y2, final int z2) {
//        return new Iterable<BlockPos>() {
//            public Iterator<BlockPos> iterator() {
//                return new AbstractIterator<BlockPos>() {
//
//                    private boolean first = true;
//                    private int lastPosX;
//                    private int lastPosY;
//                    private int lastPosZ;
//                    protected BlockPos computeNext()
//                    {
//                        if (this.first)
//                        {
//                            this.first = false;
//                            this.lastPosX = x1;
//                            this.lastPosY = y1;
//                            this.lastPosZ = z1;
//                            return new BlockPos(x1, y1, z1);
//                        }
//                        else if (this.lastPosX == x2 && this.lastPosY == y2 && this.lastPosZ == z2)
//                        {
//                            return (BlockPos)this.endOfData();
//                        }
//                        else
//                        {
//                            if (this.lastPosX < x2)
//                            {
//                                ++this.lastPosX;
//                            }
//                            else if (this.lastPosY < y2)
//                            {
//                                this.lastPosX = x1;
//                                ++this.lastPosY;
//                            }
//                            else if (this.lastPosZ < z2)
//                            {
//                                this.lastPosX = x1;
//                                this.lastPosY = y1;
//                                ++this.lastPosZ;
//                            }
//
//                            return new BlockPos(this.lastPosX, this.lastPosY, this.lastPosZ);
//                        }
//                    }
//
//                };
//            }
//        };
//    }

    /**
     * Аналог для
     * public static final class PooledMutableBlockPos extends BlockPos.MutableBlockPos
     */
    public static final class AnotherPooledMutableBlockPos extends BlockPos.MutableBlockPos {
        public AnotherPooledMutableBlockPos() {
            super(0, 0, 0);
        }
    }
}