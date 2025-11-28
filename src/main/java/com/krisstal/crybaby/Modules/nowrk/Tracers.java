package com.krisstal.crybaby.Modules.nowrk;

import com.krisstal.crybaby.Modules.Category;
import com.krisstal.crybaby.Modules.Module;
import com.krisstal.crybaby.Other.Friends.FriendSystem;
import com.krisstal.crybaby.utils.render.DrawHelper;
import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.awt.*;

public class Tracers extends Module {
    public Tracers(){
        super("Arrows",  Category.Visual,0);
    }


    @SubscribeEvent
    public void onUpdate(RenderGameOverlayEvent e) {
        MatrixStack stack = e.getMatrixStack();

            for (PlayerEntity player : mc.level.players()) {
                if (player != mc.player) {
                    double x = player.position().x - mc.gameRenderer.getMainCamera().getPosition().x();
                    double z = player.position().z - mc.gameRenderer.getMainCamera().getPosition().z();

                    double rotY = -(z * Math.cos(mc.player.yRot * (float) (Math.PI * 2 / 360)) - x * Math.sin(mc.player.yRot * (float) (Math.PI * 2 / 360)));
                    double rotX = -(x * Math.cos(mc.player.yRot * (float) (Math.PI * 2 / 360)) + z * Math.sin(mc.player.yRot * (float) (Math.PI * 2 / 360)));

                    float angle = (float) (Math.atan2(rotY, rotX) * 180 / Math.PI);
                    double radius = 75;
                    double x2 = radius * MathHelper.cos((float) Math.toRadians(angle)) + mc.getWindow().getGuiScale() / 2f;
                    double y2 = radius * MathHelper.sin((float) Math.toRadians(angle)) + mc.getWindow().getGuiScale() / 2f;

                    RenderSystem.pushMatrix();
                    RenderSystem.disableBlend();
                    RenderSystem.translated(mc.getWindow().getGuiScaledWidth() / 2 + x2, mc.getWindow().getGuiScaledHeight() / 2 + y2, 0);
                    RenderSystem.rotatef(angle, 0, 0, 1);

                    int textColor = 0xFFFFFF;
                    if(FriendSystem.isFriend(player.getScoreboardName())) {
                        DrawHelper.drawTriangle(-4, -1F, 4F, 7F, new Color(67, 231, 45, 255));
                        DrawHelper.drawTriangle(-3F, 0F, 3F, 5F, new Color(67, 231, 45, 255));
                    }else{
                        DrawHelper.drawTriangle(-4, -1F, 4F, 7F, new Color(255, 255, 255, 255));
                        DrawHelper.drawTriangle(-3F, 0F, 3F, 5F, new Color(textColor));
                    }
                    RenderSystem.rotatef(90, 0, 0, 1);
                    RenderSystem.enableBlend();
                    RenderSystem.popMatrix();
                }
            }
        }
    }
