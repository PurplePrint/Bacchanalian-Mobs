package com.purplerupter.bacchanalianmobs.dynamicdifficulty.utils.access.message;

import com.purplerupter.bacchanalianmobs.dynamicdifficulty.hud.DifficultyHud;
import com.purplerupter.bacchanalianmobs.dynamicdifficulty.hud.DifficultyHudSimple;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class PacketDifficultyPassive implements IMessage {
    private double difficultyPoints;
    private double previousDifficultyPoints;

    public PacketDifficultyPassive() {}

    public PacketDifficultyPassive(double difficultyPoints, double previousDifficultyPoints) {
        this.difficultyPoints = difficultyPoints;
        this.previousDifficultyPoints = previousDifficultyPoints;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        difficultyPoints = buf.readDouble();
        previousDifficultyPoints = buf.readDouble();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeDouble(difficultyPoints);
        buf.writeDouble(previousDifficultyPoints);
    }

    public static class Handler implements IMessageHandler<PacketDifficultyPassive, IMessage> {
        @Override
        public IMessage onMessage(PacketDifficultyPassive message, MessageContext ctx) {
            Minecraft.getMinecraft().addScheduledTask(() -> {
                DifficultyHud.INSTANCE.updatePassivePoints(message.difficultyPoints, message.previousDifficultyPoints);
                DifficultyHudSimple.INSTANCE.updatePassivePoints(message.difficultyPoints, message.previousDifficultyPoints);
            });
            return null;
        }
    }
}
