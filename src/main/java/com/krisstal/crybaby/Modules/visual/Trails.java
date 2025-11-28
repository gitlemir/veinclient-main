package com.krisstal.crybaby.Modules.visual;

import java.util.ArrayList;
import java.util.List;

import com.krisstal.crybaby.Modules.Category;
import com.krisstal.crybaby.Modules.Module;
import com.krisstal.crybaby.utils.ColorUtil;
import com.krisstal.crybaby.utils.MathUtils;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.player.ClientPlayerEntity;
import net.minecraft.client.settings.PointOfView;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.apache.commons.lang3.time.StopWatch;
import org.lwjgl.opengl.GL11;
import com.mojang.blaze3d.systems.RenderSystem;

public class Trails extends Module {
    private int delay = 5;
    private final List<Point> points = new ArrayList<>(); // Хранит точки только для игрока
    private final Minecraft mc = Minecraft.getInstance();

    public Trails() {
        super("Trails", Category.Visual, 0);
    }

    @SubscribeEvent
    public void onRender(RenderWorldLastEvent event) {
        if (mc.level == null || mc.player == null) return;
        if (points.isEmpty()) return; // Не рендерить, если нет точек

        MatrixStack matrixStack = event.getMatrixStack();
        Vector3d projection = mc.gameRenderer.getMainCamera().getPosition();

        RenderSystem.pushMatrix();
        RenderSystem.multMatrix(matrixStack.last().pose());
        RenderSystem.translated(-projection.x(), -projection.y(), -projection.z());

        RenderSystem.enableBlend();
        RenderSystem.disableCull();
        RenderSystem.disableTexture();
        RenderSystem.blendFunc(770, 771);
        RenderSystem.shadeModel(7425);
        RenderSystem.disableAlphaTest();
        RenderSystem.depthMask(false);
        RenderSystem.lineWidth(3);
        GL11.glEnable(GL11.GL_LINE_SMOOTH);
        GL11.glHint(GL11.GL_LINE_SMOOTH_HINT, GL11.GL_NICEST);

        // Рендер только для игрока
        ClientPlayerEntity player = mc.player;
        float dynamicHeight = player.getBbHeight();

        // Render quad strip
        GL11.glBegin(GL11.GL_QUAD_STRIP);
        for (Point point : points) {
            float alpha = (float) points.indexOf(point) / points.size();
            ColorUtil.setAlphaColor(ColorUtil.getColor(points.indexOf(point)), alpha * 0.5f);
            GL11.glVertex3d(point.position.x, point.position.y, point.position.z);
            GL11.glVertex3d(point.position.x, point.position.y + dynamicHeight, point.position.z);
        }
        GL11.glEnd();

        // Render bottom line
        GL11.glBegin(GL11.GL_LINE_STRIP);
        for (Point point : points) {
            float alpha = (float) points.indexOf(point) / points.size();
            ColorUtil.setAlphaColor(ColorUtil.getColor(points.indexOf(point)), alpha);
            GL11.glVertex3d(point.position.x, point.position.y, point.position.z);
        }
        GL11.glEnd();

        // Render top line
        GL11.glBegin(GL11.GL_LINE_STRIP);
        for (Point point : points) {
            float alpha = (float) points.indexOf(point) / points.size();
            ColorUtil.setAlphaColor(ColorUtil.getColor(points.indexOf(point)), alpha);
            GL11.glVertex3d(point.position.x, point.position.y + dynamicHeight, point.position.z);
        }
        GL11.glEnd();

        GL11.glHint(GL11.GL_LINE_SMOOTH_HINT, GL11.GL_DONT_CARE);
        GL11.glDisable(GL11.GL_LINE_SMOOTH);

        RenderSystem.enableTexture();
        RenderSystem.enableBlend();
        RenderSystem.enableAlphaTest();
        RenderSystem.enableCull();
        RenderSystem.shadeModel(7424);
        RenderSystem.depthMask(true);
        RenderSystem.popMatrix();
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (mc.level == null || mc.player == null) return;
        if (mc.options.getCameraType() == PointOfView.FIRST_PERSON) return; // Не собирать в 1-м лице

        // Удаляем старые точки
        points.removeIf(p -> p.time.getTime() > delay * 100L);

        // Добавляем новую точку для игрока
        Vector3d playerPos = new Vector3d(
                MathUtils.interpolate(mc.player.xo, mc.player.getX(), mc.getFrameTime()),
                MathUtils.interpolate(mc.player.yo, mc.player.getY(), mc.getFrameTime()),
                MathUtils.interpolate(mc.player.zo, mc.player.getZ(), mc.getFrameTime())
        );

        Point newPoint = new Point(playerPos);
        if (!points.contains(newPoint)) {
            points.add(newPoint);
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        points.clear();
    }

    public static class Point {
        public final Vector3d position;
        private final StopWatch time = StopWatch.createStarted();

        public Point(Vector3d position) {
            this.position = position;
        }
    }
}