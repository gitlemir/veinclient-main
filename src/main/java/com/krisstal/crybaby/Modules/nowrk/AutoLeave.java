package com.krisstal.crybaby.Modules.nowrk;

import com.krisstal.crybaby.Modules.Category;
import com.krisstal.crybaby.Modules.Module;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class AutoLeave extends Module {
    public AutoLeave(){
        super("AutoLeave", Category.Player, 0);
    }



    @SubscribeEvent
    public void onUpdate(RenderPlayerEvent e) {
        if (mc.player.distanceTo(e.getEntity()) <= 15) {
            mc.player.chat("/hub");
        }
    }

}
