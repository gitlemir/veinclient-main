package com.krisstal.crybaby.Modules.move;

import com.krisstal.crybaby.Modules.Category;
import com.krisstal.crybaby.Modules.Module;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class Sneak extends Module {

    public boolean state;
    public int save;
    public Sneak(){
        super("WaterSpeed", Category.Player, 0);
    }

    @SubscribeEvent
    public void fdf(TickEvent e){
        Vector3d move = mc.player.getDeltaMovement();
        float speedCustom = 1 + 0.002f;
        if (mc.player.isSwimming()) {
            mc.player.setSprinting(true);
            mc.player.setDeltaMovement(move.x * speedCustom,move.y,move.z * speedCustom);
            mc.player.setPos(mc.player.position().x,mc.player.position().y,mc.player.position().z);
        }
    }

}
