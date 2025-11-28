package com.krisstal.crybaby.utils.common;

import com.krisstal.crybaby.Wrapper;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextFormatting;

import static com.krisstal.crybaby.Modules.Module.mc;

public class ClientUtil implements Wrapper {
    public static void print(Object obj) {
        if (mc.player != null) {
            mc.player.sendMessage(ITextComponent.nullToEmpty(TextFormatting.LIGHT_PURPLE +  "vein" + TextFormatting.BLACK+ " > "+TextFormatting.WHITE + obj.toString()),  mc.player.getUUID());
        }
    }
}
