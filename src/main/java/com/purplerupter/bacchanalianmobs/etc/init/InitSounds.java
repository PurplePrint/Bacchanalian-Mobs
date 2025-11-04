package com.purplerupter.bacchanalianmobs.etc.init;

import com.purplerupter.bacchanalianmobs.Tags;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class InitSounds {
    public static final SoundEvent SOUND_PINGPONG = new SoundEvent(new ResourceLocation(Tags.MOD_ID, "sound_pingpong"))
            .setRegistryName(new ResourceLocation(Tags.MOD_ID, "sound_pingpong"));

    @SubscribeEvent
    public static void registerSounds(RegistryEvent.Register<SoundEvent> event) {
        event.getRegistry().register(SOUND_PINGPONG);
    }
}
