package com.krisstal.crybaby.Modules.nowrk;

import com.krisstal.crybaby.Modules.Category;
import com.krisstal.crybaby.Modules.Module;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class AntiAfk extends Module {
    public AntiAfk(){
        super("AntiAfk", Category.Player, 0);
    }


    private int timer = 0;

    @SubscribeEvent
    public void onUpdate(TickEvent.PlayerTickEvent e) {
        timer++;
        if (timer >= 1200) {
            timer = 0;
            if (mc.player.isOnGround() && !mc.player.input.hasForwardImpulse()) {
                mc.player.jumpFromGround();
                mc.player.xRot = mc.player.xRot + 50;
                mc.player.chat("/pp");
            }
        }
    }

}
