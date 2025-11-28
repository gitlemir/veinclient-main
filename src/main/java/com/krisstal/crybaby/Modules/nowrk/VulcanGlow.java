package com.krisstal.crybaby.Modules.nowrk;

import com.krisstal.crybaby.Modules.Category;
import com.krisstal.crybaby.Modules.Module;
import net.minecraft.entity.item.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.world.World;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.List;

public class VulcanGlow extends Module {
    public VulcanGlow(){
        super("VulcanGlow",  Category.Visual,0);
    }

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            PlayerEntity player = event.player;
            World world = player.level;
            AxisAlignedBB searchArea = new AxisAlignedBB(player.position().x - 50, player.position().y - 50, player.position().z - 50,
                    player.position().x + 50, player.position().y + 50, player.position().z + 50);
            List<ItemEntity> items = world.getEntitiesOfClass(ItemEntity.class, searchArea);

            for (ItemEntity itemEntity : items) {
                ItemStack itemStack = itemEntity.getItem();
                if (itemStack.getItem() == Items.TOTEM_OF_UNDYING ||
                itemStack.getItem() == Items.PLAYER_HEAD ||
                itemStack.getItem() == Items.TRIPWIRE_HOOK) {
                    itemEntity.setGlowing(true);
                }
            }
        }
    }


}
