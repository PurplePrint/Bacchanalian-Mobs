//package com.purplerupter.bacchanalianmobs.lords.network;
//
//import com.purplerupter.bacchanalianmobs.etc.utils.object.EntityKey;
//import com.purplerupter.bacchanalianmobs.lords.client.visualshield.RenderShield;
//import io.netty.buffer.ByteBuf;
//import net.minecraft.client.Minecraft;
//import net.minecraft.entity.Entity;
//import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
//import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
//import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
//
//public class ShieldInitPacket implements IMessage {
//    private short entityDimension;
//    private int entityId;
//
//    public ShieldInitPacket() { }
//
//    public ShieldInitPacket(EntityKey key) {
//        this.entityDimension = key.dimensionId;
//        this.entityId = key.entityId;
//    }
//
//    public ShieldInitPacket(short entityDimension, int entityId) {
//        this.entityDimension = entityDimension;
//        this.entityId = entityId;
//        System.out.println("ShieldInitPacket. Dimension: " + entityDimension + ", EntityID: " + entityId);
//    }
//
//    @Override
//    public void fromBytes(ByteBuf buf) {
//        entityDimension = buf.readShort();
//        entityId = buf.readInt();
//    }
//
//    @Override
//    public void toBytes(ByteBuf buf) {
//        buf.writeShort(entityDimension);
//        buf.writeInt(entityId);
//    }
//
//    public static class Handler implements IMessageHandler<ShieldInitPacket, IMessage> {
//        @Override
//        public IMessage onMessage(ShieldInitPacket message, MessageContext ctx) {
//            System.out.println("Handle!");
//            Minecraft.getMinecraft().addScheduledTask(() -> {
//                System.out.println("Start task");
//                if (Minecraft.getMinecraft().player != null) {
//                    System.out.println("Player is null");
//                    if (Minecraft.getMinecraft().player.dimension != message.entityDimension) {
//                        System.out.println("Wrong dimension: it must be " + message.entityDimension +
//                                " but it is: " + Minecraft.getMinecraft().player.dimension);
//                        return;
//                    }
//                }
//                Entity entity = Minecraft.getMinecraft().world.getEntityByID(message.entityId);
//                System.out.println("Entity: " + entity);
//                RenderShield.SHIELD_ENTITIES.add(message.entityId);
//                System.out.println("Entity eas added to the list");
//            });
//            System.out.println("End of task!");
//            return null;
//        }
//    }
//}
