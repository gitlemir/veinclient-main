package com.krisstal.crybaby.Modules.nowrk;

import com.krisstal.crybaby.Modules.Category;
import com.krisstal.crybaby.Modules.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.inventory.ChestScreen;
import net.minecraft.entity.Entity;
import net.minecraft.inventory.container.ChestContainer;
import net.minecraft.inventory.container.ClickType;
import net.minecraft.inventory.container.Slot;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class MystStealer extends Module {
    public MystStealer(){
        super("MystStealer", Category.Player, 0);
    }



    private long lastLootTime = 0;

    @SubscribeEvent
    public void onChestOpen(TickEvent.PlayerTickEvent event) {
        if (mc.screen instanceof ChestScreen) {
            ChestScreen chest = (ChestScreen) mc.screen;
            long currentTime = System.currentTimeMillis();
            if (currentTime - lastLootTime >= 300) {
                lastLootTime = currentTime;
                List<Slot> slotsWithItems = new ArrayList<>();
                for (Slot slot : chest.getMenu().slots) {
                    if (slot.hasItem()) {
                        slotsWithItems.add(slot);
                    }
                }
                if (!slotsWithItems.isEmpty()) {
                    Slot randomSlot = slotsWithItems.get(new Random().nextInt(slotsWithItems.size()));
                    ChestContainer container = (ChestContainer) mc.player.containerMenu;
                    mc.gameMode.handleInventoryMouseClick(container.containerId, randomSlot.index, 0, ClickType.QUICK_MOVE, mc.player);
                }
            }
        }
    }

    @SubscribeEvent
    public void onRender(RenderPlayerEvent e) {
        e.getEntity().setGlowing(true);
        Entity player = e.getEntity();

        if (player != Minecraft.getInstance().player) {
            player.setBoundingBox(new AxisAlignedBB(player.getX() - 0, player.getBoundingBox().minY, player.getZ() - 0, player.getX() + 0, player.getBoundingBox().maxY, player.getZ() + 0));
        }
    }
}
