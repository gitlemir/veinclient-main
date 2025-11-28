package com.krisstal.crybaby.Modules.combat;

import com.krisstal.crybaby.Modules.Category;
import com.krisstal.crybaby.Modules.Module;
import net.minecraft.network.play.client.CEntityActionPacket;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class Repulsion extends Module {

    public Repulsion(){
        super("Repulsion+", Category.Player,0);
    }

    @SubscribeEvent
    public void onUpdate(AttackEntityEvent e) {
        mc.player.setSprinting(false);
        mc.player.connection.send(new CEntityActionPacket(mc.player, CEntityActionPacket.Action.STOP_SPRINTING));
        mc.player.setSprinting(true);
        mc.player.connection.send(new CEntityActionPacket(mc.player, CEntityActionPacket.Action.START_SPRINTING));
    }
}
