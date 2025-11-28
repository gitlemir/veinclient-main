package com.krisstal.crybaby.Modules.nowrk;

import com.krisstal.crybaby.Modules.Category;
import com.krisstal.crybaby.Modules.Module;
import net.minecraft.util.Hand;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class FastEsp extends Module {
    public FastEsp(){
        super("FastExp", Category.Player, 0);
    }


    private int timer = 0;

    @SubscribeEvent
    public void onUpdate(TickEvent.PlayerTickEvent e) {
        timer++;
        if (timer >= 5) {
            timer = 0;
            mc.gameMode.useItem(mc.player,mc.level, Hand.MAIN_HAND);
        }
    }

}
