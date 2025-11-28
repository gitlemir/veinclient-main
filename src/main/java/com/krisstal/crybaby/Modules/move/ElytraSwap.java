package com.krisstal.crybaby.Modules.move;

import com.krisstal.crybaby.Modules.Category;
import com.krisstal.crybaby.Modules.Module;
import com.krisstal.crybaby.utils.FindItemUtil;
import net.minecraft.inventory.container.ClickType;
import net.minecraft.item.Items;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class ElytraSwap extends Module {

    public boolean state;
    public int save;
    public ElytraSwap(){
        super("ElytraSwap", Category.Player, 0);
    }

    @SubscribeEvent
    public void fdf(TickEvent e){
    int elytra = FindItemUtil.findItem36(Items.ELYTRA);
    state = !state;

        assert mc.player != null;
        assert mc.gameMode != null;
        if (state) {
        if (elytra <= 8) {
            elytra += 36;
        }
        if (elytra >= 0) {


            mc.gameMode.handleInventoryMouseClick(0, elytra, 0, ClickType.PICKUP, mc.player);
            mc.gameMode.handleInventoryMouseClick(0, 6, 0, ClickType.PICKUP, mc.player);
            mc.gameMode.handleInventoryMouseClick(0, elytra, 0, ClickType.PICKUP, mc.player);

        }
        save = elytra;
    } else {
        if (save >= 0) {
            mc.gameMode.handleInventoryMouseClick(0, save, 0, ClickType.PICKUP, mc.player);
            mc.gameMode.handleInventoryMouseClick(0, 6, 0, ClickType.PICKUP, mc.player);
            mc.gameMode.handleInventoryMouseClick(0, save, 0, ClickType.PICKUP, mc.player);
        }
        save = -1;
    }
    toggle();
}

}
