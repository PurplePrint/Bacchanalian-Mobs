//package com.purplerupter.bacchanalianmobs.etc.mixin;
//
//import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
//import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
//import matteroverdrive.world.MOWorldGen;
//import net.minecraft.world.World;
//import org.spongepowered.asm.mixin.Mixin;
//import org.spongepowered.asm.mixin.injection.At;
//
//@Mixin(value = MOWorldGen.class, remap = false)
//public class MOWorldGenMixin {
//    @WrapOperation(
//            method = "generateGravitationalAnomalies",
//            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;getSeaLevel()I", remap = true))
//    private int anomaliesFix(World instance, Operation<Integer> original) {
//        // There's a random.nextInt(Math.min(255 - y, 60)), so if y == 255 it crashes
//        return Math.min(250, original.call(instance));
//    }
//}