package com.krisstal.crybaby.Modules.nowrk;

import com.krisstal.crybaby.Modules.Category;
import com.krisstal.crybaby.Modules.Module;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class AutoRespawn extends Module {
    public AutoRespawn(){
        super("AutoRespawn", Category.Player, 0);
    }



    @SubscribeEvent
    public void onTick(TickEvent e) {
        if (mc.player != null && mc.level != null) {
            assert mc.player != null;
            if (mc.player.isDeadOrDying()) {
                try {
                    mc.player.respawn();
                } catch (Exception ex) {
                }

            }
        }
    }

}
