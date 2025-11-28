package com.krisstal.crybaby.Modules;
import com.krisstal.crybaby.Event.UnhookEvent;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class Key {
    private final Minecraft mc = Minecraft.getInstance();
    @SubscribeEvent
    public void onUnhook(UnhookEvent e) {
        if (mc.player != null && mc.level != null) {
            MinecraftForge.EVENT_BUS.unregister(this);
        }
    }

    @SubscribeEvent
    public void onKeyPress(InputEvent.KeyInputEvent e) {
        if (mc.player != null && mc.level != null) {

            ModuleManager.keyPressed(e.getKey(), e.getAction());
        }
    }
}