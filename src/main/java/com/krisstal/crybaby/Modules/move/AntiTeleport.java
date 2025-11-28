package com.krisstal.crybaby.Modules.move;

import com.krisstal.crybaby.Modules.Category;
import com.krisstal.crybaby.Modules.Module;
import net.minecraft.network.IPacket;
import net.minecraft.network.play.client.CConfirmTeleportPacket;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class AntiTeleport extends Module {

    public boolean state;
    public int save;
    public AntiTeleport(){
        super("AntiTeleport", Category.Player, 0);
    }


    @SubscribeEvent
    public void fdf(TickEvent e){
        mc.player.jumpFromGround();
        mc.player.setDeltaMovement(0, 0, 0);
    }
    @SubscribeEvent
    public void a(LivingDeathEvent e) {
      if(e.getEntity() == mc.player){
          IPacket packet = new CConfirmTeleportPacket();
          mc.player.connection.send(packet);
      }
    }

    @SubscribeEvent
    public void af(AttackEntityEvent e) {
      if(e.getTarget() == mc.player){
          IPacket packet = new CConfirmTeleportPacket();
          mc.player.connection.send(packet);
      }
    }
}

