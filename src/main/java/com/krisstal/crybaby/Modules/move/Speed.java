package com.krisstal.crybaby.Modules.move;

import com.krisstal.crybaby.Modules.Category;
import com.krisstal.crybaby.Modules.Module;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class Speed extends Module {

    public boolean state;
    public int save;
    public Speed(){
        super("Speed", Category.Player, 0);
    }

    @SubscribeEvent
    public void onPlayerTick(TickEvent e) {
        if (mc.level.isClientSide) {
            assert mc.player != null;
            if (mc.player.isSprinting() && !mc.player.isOnGround()) {
                for (Entity entity : mc.level.entitiesForRendering()) {
                    if (entity != mc.player) {
                        AxisAlignedBB playerBB = mc.player.getBoundingBox();
                        AxisAlignedBB entityBB = entity.getBoundingBox();
                        if (playerBB.intersects(entityBB)) {

                            mc.player.setDeltaMovement(mc.player.getDeltaMovement().x * 1.0030, mc.player.getDeltaMovement().y, mc.player.getDeltaMovement().z *1.0030);
                        }
                    }
                }
            }
        }
    }



}

