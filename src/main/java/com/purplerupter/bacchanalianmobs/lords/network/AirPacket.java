package com.purplerupter.bacchanalianmobs.lords.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.proxy;
import static com.purplerupter.bacchanalianmobs.etc.proxy.ClientProxy.client;
import static com.purplerupter.bacchanalianmobs.etc.proxy.ClientProxy.clientN2;

public class AirPacket implements IMessage {
    private int air;

    public AirPacket() {}

    public AirPacket(int air) {
        this.air = air;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.air = buf.readInt();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(this.air);
    }


    public static class Handler implements IMessageHandler<AirPacket, IMessage> {
        @Override
        public IMessage onMessage(AirPacket message, MessageContext ctx) {
//            System.out.println("onMessage!");
            clientN2.addScheduledTask(() -> {
//                System.out.println("AirPacket handler");
                EntityPlayer player = clientN2.player;
                if (player != null) {
//                    player.setAir(message.air);
                    proxy.onAirPacket(message.air);
                } else {
                    System.err.println("Player is null!");
                }
            });
//            System.out.println("Scheduled task finished.");
            return null;
        }
    }

}
