package com.krisstal.crybaby.Modules.nowrk;

import com.krisstal.crybaby.Modules.Category;
import com.krisstal.crybaby.Modules.Module;
import com.krisstal.crybaby.utils.TimerUtil;
import com.krisstal.crybaby.utils.render.DrawHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.awt.*;

public class Nuker extends Module {
    public Nuker(){
        super("Nuker", Category.Player, 0);
    }
    private float  rangenuking = 3f;
    private float intervalnuking = 1900;
    private final TimerUtil timerUtil = new TimerUtil();
    private long lastBlockBreakTime = 0L;

    @SubscribeEvent
    public void onUpdate(RenderWorldLastEvent e) {
        int range = (int) rangenuking;
        long blockBreakInterval = (long) intervalnuking;
        Minecraft mc = Minecraft.getInstance();
        Vector3d playerPos = mc.player.position();
        Vector3d lookVec = mc.player.getLookAngle();
        if (System.currentTimeMillis() - this.lastBlockBreakTime >= blockBreakInterval) {
            mc.player.swing(Hand.MAIN_HAND, false);
            BlockPos targetPos = getRandomBlockPosInRange(playerPos, range);
            mc.gameMode.destroyBlock(targetPos);

            if (Math.random() < 0.5) {
                BlockPos targetPos2 = getRandomBlockPosInRange(playerPos, range);
                while (targetPos2.equals(targetPos)) {
                    targetPos2 = getRandomBlockPosInRange(playerPos, range);
                }
                DrawHelper.drawBox(e.getMatrixStack(), targetPos2, Color.cyan);
                mc.gameMode.destroyBlock(targetPos2);
                mc.gameMode.destroyBlock(targetPos2);
                mc.gameMode.destroyBlock(targetPos2);
                mc.gameMode.destroyBlock(targetPos2);
                mc.gameMode.destroyBlock(targetPos2);
                mc.gameMode.destroyBlock(targetPos2);
                mc.gameMode.destroyBlock(targetPos2);
                mc.gameMode.destroyBlock(targetPos2);
                mc.gameMode.destroyBlock(targetPos2);
                mc.gameMode.destroyBlock(targetPos2);
                mc.gameMode.destroyBlock(targetPos2);
                mc.gameMode.destroyBlock(targetPos2);
            }
        }
    }
    private BlockPos getRandomBlockPosInRange(Vector3d playerPos, int range) {
        int dx = (int) (Math.random() * (range * 2 + 1)) - range;
        int dy = (int) (Math.random() * (range + 1));
        int dz = (int) (Math.random() * (range * 2 + 1)) - range;
        return new BlockPos(playerPos.x + dx, playerPos.y + dy, playerPos.z + dz);
    }

}
