package com.purplerupter.bacchanalianmobs.lords.network.shield;

import com.purplerupter.bacchanalianmobs.etc.utils.object.EntityKey;
import com.purplerupter.bacchanalianmobs.lords.client.visualshield.RenderShield;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class ResponseShieldState implements IMessage {

    private short dimension;
    private int entityId;
    private boolean shieldActive;

    public ResponseShieldState() { }

    public ResponseShieldState(short dimension, int entityId, boolean shieldActive) {
        this.dimension = dimension;
        this.entityId = entityId;
        this.shieldActive = shieldActive;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.dimension = buf.readShort();
        this.entityId = buf.readInt();
        this.shieldActive = buf.readBoolean();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeShort(dimension);
        buf.writeInt(entityId);
        buf.writeBoolean(shieldActive);
    }

    public static class Handler implements IMessageHandler<ResponseShieldState, IMessage> {
        @Override
            public IMessage onMessage(ResponseShieldState message, MessageContext ctx) {
            Minecraft.getMinecraft().addScheduledTask(() -> {

                RenderShield.SHIELD_ENTITIES.put(
                        new EntityKey(message.dimension, message.entityId),
                        message.shieldActive
                );
                return;

            });
            return null;
        }
    }

}
