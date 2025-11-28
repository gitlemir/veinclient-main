package com.krisstal.crybaby.Modules.combat;

import com.krisstal.crybaby.Modules.Category;
import com.krisstal.crybaby.Modules.Module;
import com.krisstal.crybaby.Other.Friends.FriendSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class NoPlayerDamage extends Module {
    public NoPlayerDamage(){
        super("FriendNoHit", Category.Player, 0);
    }




    @SubscribeEvent
    public void onRender(RenderPlayerEvent e) {
        e.getEntity().setGlowing(true);
        Entity player = e.getEntity();

        if (player != Minecraft.getInstance().player) {
            if (FriendSystem.isFriend(player.getScoreboardName())) {
                player.setBoundingBox(new AxisAlignedBB(player.getX() - 0, player.getBoundingBox().minY, player.getZ() - 0, player.getX() + 0, player.getBoundingBox().maxY, player.getZ() + 0));
            }
        }
    }
}
