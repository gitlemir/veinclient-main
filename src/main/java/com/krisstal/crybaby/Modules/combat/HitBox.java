package com.krisstal.crybaby.Modules.combat;

import com.krisstal.crybaby.Modules.Category;
import com.krisstal.crybaby.Modules.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class HitBox extends Module {
    public HitBox(){
        super("HitBox", Category.Player, 0);
    }

    public static double size = 0.4;

    @SubscribeEvent
    public void onUpdate(RenderPlayerEvent e) {
        Entity player = e.getEntity();

        if (player != Minecraft.getInstance().player) {
            player.setBoundingBox(new AxisAlignedBB(
                            player.getX() - size,
                            player.getBoundingBox().minY,
                            player.getZ() - size,
                            player.getX() + size,
                            player.getBoundingBox().maxY,
                            player.getZ() + size
                    )
            );
        }
    }
}
