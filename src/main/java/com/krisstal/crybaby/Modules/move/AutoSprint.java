package com.krisstal.crybaby.Modules.move;

import com.krisstal.crybaby.Modules.Category;
import com.krisstal.crybaby.Modules.Module;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class AutoSprint extends Module {
    public AutoSprint(){
        super("AutoSprint", Category.Player, 0);
    }

    @SubscribeEvent
    public void onTick(TickEvent e) {

            mc.options.keySprint.setDown(true);
    }
}
