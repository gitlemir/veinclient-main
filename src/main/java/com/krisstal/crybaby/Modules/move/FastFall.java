package com.krisstal.crybaby.Modules.move;

import com.krisstal.crybaby.Modules.Category;
import com.krisstal.crybaby.Modules.Module;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class FastFall extends Module {
    public FastFall(){
        super("FastFall", Category.Player, 0);
    }

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent e) {
        mc.player.setDeltaMovement(mc.player.getDeltaMovement().x,0,mc.player.getDeltaMovement().z);
    }

}
