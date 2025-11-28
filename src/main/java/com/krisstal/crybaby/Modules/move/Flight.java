package com.krisstal.crybaby.Modules.move;

import com.krisstal.crybaby.ClickGui.settings.ModeSetting;
import com.krisstal.crybaby.Modules.Category;
import com.krisstal.crybaby.Modules.Module;
import net.minecraft.util.Hand;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class Flight extends Module {

    public boolean state;
    public int save;
    public ModeSetting tip = new ModeSetting("\u0422\u0438\u043F","Jump", "Water FT");
    public Flight(){
        super("Flight", Category.Player, 0);
        addSetting(tip);
    }

    private long lastt = 0;

    private int timer = 0;
    @SubscribeEvent
    public void fdf(TickEvent e){
        if(tip.isMode("Jump")) {
            mc.player.jumpFromGround();
        }else {
            timer++;
            if (timer >= 12) {
                timer = 0;
                mc.gameMode.useItem(mc.player, mc.level, Hand.MAIN_HAND);
                mc.player.jumpFromGround();
            }
        }
 }

}

