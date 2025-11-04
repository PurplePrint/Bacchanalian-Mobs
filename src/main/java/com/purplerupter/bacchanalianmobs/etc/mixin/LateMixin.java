package com.purplerupter.bacchanalianmobs.etc.mixin;

import zone.rong.mixinbooter.ILateMixinLoader;

import java.util.Arrays;
import java.util.List;

@net.minecraftforge.fml.common.Optional.Interface(modid = "mixinbooter", iface = "zone.rong.mixinbooter.ILateMixinLoader")
public class LateMixin implements ILateMixinLoader {

    @Override
    public List<String> getMixinConfigs() {
        return Arrays.asList("mixins.late.bacchanalianmobs.json");
    }
}