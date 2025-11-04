package com.purplerupter.bacchanalianmobs.dynamicdifficulty.utils.access.message;

import com.purplerupter.bacchanalianmobs.dynamicdifficulty.hud.DifficultyHud;
import com.purplerupter.bacchanalianmobs.dynamicdifficulty.hud.DifficultyHudSimple;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class PacketDifficultyAction implements IMessage {
    private double difficultyPoints;
    private boolean hideChanges;
//    private double previousDifficultyPoints;

    public PacketDifficultyAction() {}

    public PacketDifficultyAction(double difficultyPoints) {
        this.difficultyPoints = difficultyPoints;
        this.hideChanges = false;
    }

    public PacketDifficultyAction(double difficultyPoints, boolean hideChanges) {
        this.difficultyPoints = difficultyPoints;
        this.hideChanges = hideChanges;
//        this.previousDifficultyPoints = previousDifficultyPoints;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        difficultyPoints = buf.readDouble();
        hideChanges = buf.readBoolean();
//        previousDifficultyPoints = buf.readDouble();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeDouble(difficultyPoints);
        buf.writeBoolean(hideChanges);
//        buf.writeDouble(previousDifficultyPoints);
    }

    public static class Handler implements IMessageHandler<PacketDifficultyAction, IMessage> {
        @Override
        public IMessage onMessage(PacketDifficultyAction message, MessageContext ctx) {
            if (!message.hideChanges) {
                Minecraft.getMinecraft().addScheduledTask(() -> {
                    DifficultyHud.INSTANCE.updateActionPoints(message.difficultyPoints);
                    DifficultyHudSimple.INSTANCE.updateActionPoints(message.difficultyPoints);
                });
            } else {
                Minecraft.getMinecraft().addScheduledTask(() -> {
                    DifficultyHud.INSTANCE.updateButNotRenderAction(message.difficultyPoints);
                    DifficultyHudSimple.INSTANCE.updateButNotRenderAction(message.difficultyPoints);
                });
            }
            return null;
        }
    }
}