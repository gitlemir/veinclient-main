package com.krisstal.crybaby.Modules.nowrk;

import com.krisstal.crybaby.Modules.Category;
import com.krisstal.crybaby.Modules.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class AutoFireWork extends Module {
    public AutoFireWork(){
        super("AutoFire", Category.Player, 0);
    }



    @SubscribeEvent
    public void onMiddleClick(InputEvent.MouseInputEvent event) {
        if (event.getButton() == 2 && event.getAction() == 1) {
            Minecraft mc = Minecraft.getInstance();
            PlayerEntity player = mc.player;

            int hotbarSlot = player.inventory.selected;
            int pearlSlot = -1;

            for (int i = 0; i < 9; i++) {
                if (player.inventory.getItem(i).getItem() == Items.FIREWORK_ROCKET) {
                    pearlSlot = i;
                    break;
                }
            }

            if (pearlSlot != -1 && pearlSlot != hotbarSlot) {
                player.inventory.selected = pearlSlot;
                player.inventory.setChanged();

                mc.gameMode.useItem(player, mc.level, Hand.MAIN_HAND);

                player.inventory.selected = hotbarSlot;
                player.inventory.setChanged();
                toggle();
            }
        }
    }
}
