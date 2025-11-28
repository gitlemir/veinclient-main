package com.krisstal.crybaby.Modules.player;

import com.krisstal.crybaby.Modules.Category;
import com.krisstal.crybaby.Modules.Module;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.RenderBlockOverlayEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class NoRender extends Module {
    public NoRender() {
        super("NoRender", Category.Player, 0);
    }

    @SubscribeEvent
    public void onRenderOverlay(RenderGameOverlayEvent.Pre event) {
        if (Minecraft.getInstance().player == null) return;

        if (event.getType() == RenderGameOverlayEvent.ElementType.PLAYER_LIST) {
         //   event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void RenderWorldLastEvent(RenderWorldLastEvent e) {
        if (mc.level != null & mc.player != null) return;
        {
            mc.level.setRainLevel(0.0f);
        }
    }

    @SubscribeEvent
    public void onRenderBlockOverlay(RenderBlockOverlayEvent event) {
        if (mc.player != null && mc.level != null) {
            if (event.getOverlayType() == RenderBlockOverlayEvent.OverlayType.FIRE) {
                event.setCanceled(true);
            }
        }
    }

    @SubscribeEvent
    public void onPlayerTick(final TickEvent.PlayerTickEvent event) {
        if (mc.player != null && mc.level != null) {
            mc.player.hurtTime = 0;
            mc.player.hurtDuration = 0;
            mc.player.hurtMarked = false;
            mc.player.hurtDir = 0.0f;
        }
    }
}