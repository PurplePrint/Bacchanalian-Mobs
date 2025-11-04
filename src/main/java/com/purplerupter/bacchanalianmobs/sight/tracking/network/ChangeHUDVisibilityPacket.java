package com.purplerupter.bacchanalianmobs.sight.tracking.network;

import com.purplerupter.bacchanalianmobs.aaalib.util.enumutils.SerializableEnum;
import com.purplerupter.bacchanalianmobs.sight.client.SightHUD;
import com.purplerupter.bacchanalianmobs.sight.main.EnumXRayMode;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class ChangeHUDVisibilityPacket implements IMessage {
    private byte xRayMode;
    private boolean visibilityState;

    public ChangeHUDVisibilityPacket() { }

    public ChangeHUDVisibilityPacket(final byte xRayMode, final boolean visibilityState) {
        this.xRayMode = xRayMode;
        this.visibilityState = visibilityState;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        xRayMode = buf.readByte();
        visibilityState = buf.readBoolean();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeByte(xRayMode);
        buf.writeBoolean(visibilityState);
    }

//    public static class Handler implements IMessageHandler<ChangeHUDVisibilityPacket, IMessage> {
//        @Override
//        public IMessage onMessage(ChangeHUDVisibilityPacket message, MessageContext ctx) {
//            EnumXRayMode enumXRayMode = ByteSerializableEnum.fromByte(EnumXRayMode.class, message.xRayMode);
//
//            if (enumXRayMode == EnumXRayMode.CACHED) {
//                Minecraft.getMinecraft().addScheduledTask(() -> {
//                    SightHUD.changeIconCachedVisibility(message.visibilityState);
//                });
//
//            } else if (enumXRayMode == EnumXRayMode.EXACT) {
//                Minecraft.getMinecraft().addScheduledTask(() -> {
//                    SightHUD.changeIconExactVisibility(message.visibilityState);
//                });
//            }
//
//            return null;
//        }
//    }

    public static class Handler implements IMessageHandler<ChangeHUDVisibilityPacket, IMessage> {
        @Override
        public IMessage onMessage(ChangeHUDVisibilityPacket message, MessageContext ctx) {
            EnumXRayMode enumXRayMode = SerializableEnum.fromByte(EnumXRayMode.class, message.xRayMode);

            // Обрабатываем на клиенте
            Minecraft.getMinecraft().addScheduledTask(() -> {
                if (enumXRayMode == EnumXRayMode.CACHED) {
                    SightHUD.changeIconCachedVisibility(message.visibilityState);
                } else if (enumXRayMode == EnumXRayMode.EXACT) {
                    SightHUD.changeIconExactVisibility(message.visibilityState);
                }
            });

            return null;
        }
    }

}
