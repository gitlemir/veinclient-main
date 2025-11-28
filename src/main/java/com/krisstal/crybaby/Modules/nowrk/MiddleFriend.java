package com.krisstal.crybaby.Modules.nowrk;

import com.krisstal.crybaby.Modules.Category;
import com.krisstal.crybaby.Modules.Module;
import com.krisstal.crybaby.Other.Friends.FriendSystem;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class MiddleFriend extends Module {
    public MiddleFriend(){
        super("MiddleFriend", Category.Player, 0);
    }



    @SubscribeEvent
    public void onMiddleClick(InputEvent.MouseInputEvent event) {
        if (event.getButton() == 2 && event.getAction() == 1&& mc.screen == null) {
            Minecraft mc = Minecraft.getInstance();
            if(mc.crosshairPickEntity != null){
                FriendSystem.toggleFriend(mc.crosshairPickEntity.getScoreboardName());
            }
        }
    }
}
