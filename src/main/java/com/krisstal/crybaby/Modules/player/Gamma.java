package com.krisstal.crybaby.Modules.player;

import com.krisstal.crybaby.Modules.Category;
import com.krisstal.crybaby.Modules.Module;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class Gamma extends Module {
    private boolean enabled = false;

    public Gamma() {
        super("Gamma", Category.Player, 0);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        enabled = true;
        applyNightVision();
    }

    @Override
    public void onDisable() {
        super.onDisable();
        enabled = false;
        removeNightVision();
    }

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.player == mc.player && enabled) {
            if (mc.player.getEffect(Effects.NIGHT_VISION) == null) {
                applyNightVision();
            }
        }
    }

    private void applyNightVision() {
        if (mc.player != null) {
            mc.player.addEffect(new EffectInstance(
                    Effects.NIGHT_VISION,
                    999999999,
                    0,
                    true,
                    false,
                    false
            ));
        }
    }

    private void removeNightVision() {
        if (mc.player != null && mc.player.hasEffect(Effects.NIGHT_VISION)) {
            mc.player.removeEffect(Effects.NIGHT_VISION);
        }
    }
}