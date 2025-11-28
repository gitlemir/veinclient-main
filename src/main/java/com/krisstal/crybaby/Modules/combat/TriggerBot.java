package com.krisstal.crybaby.Modules.combat;

import com.krisstal.crybaby.Modules.Category;
import com.krisstal.crybaby.Modules.Module;
import net.minecraft.entity.Entity;
import net.minecraft.util.Hand;
import net.minecraft.util.math.EntityRayTraceResult;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class TriggerBot extends Module {
    boolean onlyCriticals = true;
    public TriggerBot(){
        super("TriggerBot", Category.Player, 0);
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

        if (onlyCriticals && mc.player.fallDistance < 0.1) return;

        if (mc.player.getAttackStrengthScale(1f) >= (onlyCriticals ? 0.899f : 1f)) {

            if (mc.player.isSprinting()) {
                mc.player.setSprinting(false);
            }

            mc.gameMode.attack(mc.player, entity);
            mc.player.swing(Hand.MAIN_HAND);
            mc.player.setSprinting(true);
        }
    }
}
