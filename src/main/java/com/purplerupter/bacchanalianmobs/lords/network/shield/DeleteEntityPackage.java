package com.purplerupter.bacchanalianmobs.lords.network.shield;

import com.purplerupter.bacchanalianmobs.lords.client.visualshield.RenderShield;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class DeleteEntityPackage implements IMessage {

    private int entityId;

    public DeleteEntityPackage() { }

    public DeleteEntityPackage(int entityId) {
        this.entityId = entityId;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.entityId = buf.readInt();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(entityId);
    }

    public static class Handler implements IMessageHandler<DeleteEntityPackage, IMessage> {
        @Override
        public IMessage onMessage(DeleteEntityPackage message, MessageContext ctx) {
            Minecraft.getMinecraft().addScheduledTask(() -> {

                RenderShield.SHIELD_ENTITIES.remove(message.entityId);
                return;

            });
            return null;
        }
    }

}
