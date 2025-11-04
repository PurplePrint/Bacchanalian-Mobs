package com.purplerupter.bacchanalianmobs.etc.utils.object;

import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;

// TODO копипаста Vec3d, удалить
public class BlockPosExact {
    private final double posX;
    private final double posY;
    private final double posZ;

    public BlockPosExact(double posX, double posY, double posZ) {
        this.posX = posX;
        this.posY = posY;
        this.posZ = posZ;
    }

    public BlockPosExact(Entity entity) {
        this.posX = entity.posX;
        this.posY = entity.posY;
        this.posZ = entity.posZ;
    }

    public BlockPosExact(Vec3d vec3d) {
        this.posX = vec3d.x;
        this.posY = vec3d.y;
        this.posZ = vec3d.z;
    }

    public double getPosX() {
        return this.posX;
    }

    public double getPosY() {
        return this.posY;
    }

    public double getPosZ() {
        return this.posZ;
    }
}
