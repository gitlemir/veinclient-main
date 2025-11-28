package com.krisstal.crybaby.Modules.combat;

import com.krisstal.crybaby.Modules.Category;
import com.krisstal.crybaby.Modules.Module;
import net.minecraft.entity.Entity;
import net.minecraft.util.Hand;
import net.minecraft.util.math.EntityRayTraceResult;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class AutoClicker extends Module {
    boolean onlyCriticals = true;
    public AutoClicker(){
        super("AutoClicker", Category.Player, 0);
    }

    public static double size = 0.4;


    @SubscribeEvent
    public void Hit(TickEvent e) {
        if (mc.player == null || mc.crosshairPickEntity == null) return;

        Entity traceResult = ((EntityRayTraceResult) mc.hitResult).getEntity();

        if (traceResult == null){
            return;
        }

        Entity entity = mc.crosshairPickEntity;

        if (mc.player.getAttackStrengthScale(1f) >= 1) {
            mc.gameMode.attack(mc.player, entity);
            mc.player.swing(Hand.MAIN_HAND);
        }
    }
}
