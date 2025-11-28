package com.krisstal.crybaby.Modules.combat;

import com.krisstal.crybaby.Modules.Category;
import com.krisstal.crybaby.Modules.Module;
import net.minecraft.network.play.client.CEntityActionPacket;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class AutoShift extends Module {

    public AutoShift(){
        super("AutoShift", Category.Player,0);
    }

    @SubscribeEvent
    public void onUpdate(AttackEntityEvent e) {
        mc.player.input.shiftKeyDown = true;
        mc.getConnection().send(new CEntityActionPacket(mc.player, CEntityActionPacket.Action.RELEASE_SHIFT_KEY));
        mc.getConnection().send(new CEntityActionPacket(mc.player, CEntityActionPacket.Action.PRESS_SHIFT_KEY));
    }
}
