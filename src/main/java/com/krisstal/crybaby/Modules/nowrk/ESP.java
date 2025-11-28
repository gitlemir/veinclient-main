package com.krisstal.crybaby.Modules.nowrk;

import com.krisstal.crybaby.Modules.Category;
import com.krisstal.crybaby.Modules.Module;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class ESP extends Module {
    public ESP() {
        super("GlowEsp", Category.Visual, 0);
    }


    @SubscribeEvent
    public void j(RenderPlayerEvent i) {
        if(isEnable()) {
            i.getPlayer().setGlowing(true);
        }else{
            i.getPlayer().setGlowing(false);
        }
    }




}
