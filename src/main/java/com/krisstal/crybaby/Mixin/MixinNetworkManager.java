package com.krisstal.crybaby.Mixin;

import com.krisstal.crybaby.Event.PacketEvent;
import io.netty.channel.ChannelHandlerContext;
import net.minecraft.network.IPacket;
import net.minecraft.network.NetworkManager;
import net.minecraftforge.common.MinecraftForge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(NetworkManager.class)
public class MixinNetworkManager {
//
//    @Inject(method = "sendPacket(Lnet/minecraft/network/Packet;)V", at = @At("HEAD"), cancellable = true)
//    private void onSendPacket(IPacket<?> packet, CallbackInfo callbackInfo) {
//        PacketEvent packetEvent = new PacketEvent.Send(packet);
//        MinecraftForge.EVENT_BUS.post(packetEvent);
//
//        if (packetEvent.isCanceled()) {
//            callbackInfo.cancel();
//        }
//    }
    @Inject(method = "send(Lnet/minecraft/network/IPacket;)V", at = @At("HEAD"), cancellable = true)
    private void onSendPacket(IPacket<?> packet, CallbackInfo callbackInfo) {
        PacketEvent packetEvent = new PacketEvent.Send(packet);
        MinecraftForge.EVENT_BUS.post(packetEvent);

        if (packetEvent.isCanceled()) {
            callbackInfo.cancel();
        }
    }

    @Inject(method = "channelRead0", at = @At("HEAD"), cancellable = true)
    private void onChannelRead(ChannelHandlerContext channelHandlerContext, IPacket<?> packet, CallbackInfo callbackInfo) {
        PacketEvent packetEvent = new PacketEvent.Receive(packet);
        MinecraftForge.EVENT_BUS.post(packetEvent);

        if (packetEvent.isCanceled()) {
            callbackInfo.cancel();
        }
    }
}