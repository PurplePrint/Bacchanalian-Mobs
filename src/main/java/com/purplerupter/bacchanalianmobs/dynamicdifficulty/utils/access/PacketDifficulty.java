//package com.purplerupter.bacchanalianmobs.dynamicdifficulty.utils.access;
//
//import com.purplerupter.bacchanalianmobs.dynamicdifficulty.hud.DifficultyHud;
//import io.netty.buffer.ByteBuf;
//import net.minecraft.client.Minecraft;
//import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
//import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
//import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
//
//public class PacketDifficulty implements IMessage {
//    private double difficultyPoints;
//    private double previousDifficultyPoints;
//    private boolean isPassive;
////    private float actionAmount;
//
//    public PacketDifficulty() {}
//
//    public PacketDifficulty(double difficultyPoints, double previousDifficultyPoints, boolean passive) {
//        this.difficultyPoints = difficultyPoints;
//        this.isPassive = passive;
//        this.previousDifficultyPoints = previousDifficultyPoints;
////        this.actionAmount = actionAmount;
//    }
//
//
//    @Override
//    public void fromBytes(ByteBuf buf) {
//        difficultyPoints = buf.readDouble();
//        previousDifficultyPoints = buf.readDouble();
//        isPassive = buf.readBoolean();
////        actionAmount = buf.readFloat();
//    }
//
//    @Override
//    public void toBytes(ByteBuf buf) {
//        buf.writeDouble(difficultyPoints);
//        buf.writeDouble(previousDifficultyPoints);
//        buf.writeBoolean(isPassive);
////        buf.writeFloat(actionAmount);
//    }
//
//    public static class Handler implements IMessageHandler<PacketDifficulty, IMessage> {
//        @Override
//        public IMessage onMessage(PacketDifficulty message, MessageContext ctx) {
//            Minecraft.getMinecraft().addScheduledTask(() -> {
////                DifficultyHud.INSTANCE.setDifficultyPoints(message.difficultyPoints, message.isPassive, message.actionAmount);
//                if (message.isPassive) {
//                    DifficultyHud.INSTANCE.updatePassivePoints(message.difficultyPoints, message.previousDifficultyPoints);
//                } else {
//                    DifficultyHud.INSTANCE.updateActionPoints(message.difficultyPoints);
//                }
//            });
//            return null;
//        }
//    }
//}
