package com.krisstal.crybaby.Modules.nowrk;

import com.krisstal.crybaby.Modules.Category;
import com.krisstal.crybaby.Modules.Module;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class RemovePlayer extends Module {
    public RemovePlayer(){
        super("RemovePlayer", Category.Player, 0);
    }


    @SubscribeEvent
    public void RenderWorldLastEvent(RenderPlayerEvent e) {
       e.setCanceled(true);
    }



}
