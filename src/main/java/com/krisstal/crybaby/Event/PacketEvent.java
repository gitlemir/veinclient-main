package com.krisstal.crybaby.Event;


import com.krisstal.crybaby.ExampleMod;
import net.minecraft.network.IPacket;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ExampleMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.DEDICATED_SERVER)
public class PacketEvent extends Event {

        private IPacket<?> packet;

        public PacketEvent(IPacket<?> packet) {
            this.packet = packet;
        }

        public IPacket<?> getPacket() {
            return this.packet;
        }

        public void setPacket(IPacket<?> packet) {
            this.packet = packet;
        }

        public static class PostSend
                extends PacketEvent {
            public PostSend(IPacket<?> packet) {
                super(packet);
            }
        }

        public static class PostReceive
                extends PacketEvent {
            public PostReceive(IPacket<?> packet) {
                super(packet);
            }
        }

        public static class Send
                extends PacketEvent {
            public Send(IPacket<?> packet) {
                super(packet);
            }
        }

        public static class Receive
                extends PacketEvent {
            public Receive(IPacket<?> packet) {
                super(packet);
            }
        }
}