package com.krisstal.crybaby.Modules.nowrk;

import com.krisstal.crybaby.Modules.Category;
import com.krisstal.crybaby.Modules.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.util.text.StringTextComponent;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class DeathCoords extends Module {
    public DeathCoords(){
        super("DeathCoords", Category.Player, 0);
    }



    @SubscribeEvent
    public void onTick(RenderWorldLastEvent e) {
        if (mc.player.isDeadOrDying()) {
            Minecraft.getInstance().player.sendMessage(new StringTextComponent("\u0422\u044B \u0443\u043C\u0435\u0440 \u043D\u0430 \u043A\u043E\u043E\u0440\u0434\u0438\u043D\u0430\u0442\u0430\u0445 X: " + mc.player.getX() + " Y: " + mc.player.getY() + " Z: " + mc.player.getZ()), Minecraft.getInstance().player.getUUID());
        }
    }

}
