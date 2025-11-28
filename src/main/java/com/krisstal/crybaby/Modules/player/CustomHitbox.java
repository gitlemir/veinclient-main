package com.krisstal.crybaby.Modules.player;

import com.krisstal.crybaby.Modules.Category;
import com.krisstal.crybaby.Modules.Hud.Theme;
import com.krisstal.crybaby.Modules.Module;
import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class CustomHitbox extends Module {

    private final Minecraft mc = Minecraft.getInstance();

    public CustomHitbox() {
        super("CustomHitbox", Category.Player, 0);
    }

    @SubscribeEvent
    public void onRenderWorldLast(RenderWorldLastEvent event) {
        if (mc.level == null || mc.player == null) return;

        Vector3d view = mc.gameRenderer.getMainCamera().getPosition();
        double camX = view.x();
        double camY = view.y();
        double camZ = view.z();

        IRenderTypeBuffer.Impl buffer = mc.renderBuffers().bufferSource();
        int color = Theme.RectColor(0);

        RenderSystem.enableBlend();
        RenderSystem.lineWidth(1.0f);

        for (Entity entity : mc.level.entitiesForRendering()) {
            if (!(entity instanceof LivingEntity)) continue;
            if (entity == mc.player) continue;
            if (entity.distanceToSqr(mc.player) > 4096) continue;

            // Проверка на невидимость
            if (isEntityInvisible((LivingEntity) entity)) continue;

            renderEntityHitbox(event, entity, camX, camY, camZ, buffer, color);
        }

        buffer.endBatch();
        RenderSystem.disableBlend();
    }

    // Корректная проверка на эффект невидимости
    private boolean isEntityInvisible(LivingEntity entity) {
        // Проверяем основной флаг невидимости
        if (entity.isInvisible()) return true;

        // Проверяем наличие эффекта невидимости
        EffectInstance invisibility = entity.getEffect(Effects.INVISIBILITY);
        return invisibility != null && invisibility.getDuration() > 0;
    }

    private void renderEntityHitbox(RenderWorldLastEvent event, Entity entity,
                                    double camX, double camY, double camZ,
                                    IRenderTypeBuffer buffer, int color) {
        float r = (color >> 16 & 255) / 255.0F;
        float g = (color >> 8 & 255) / 255.0F;
        float b = (color & 255) / 255.0F;
        float a = (color >> 24 & 255) / 255.0F;

        AxisAlignedBB box = entity.getBoundingBox().move(-camX, -camY, -camZ);

        WorldRenderer.renderLineBox(
                event.getMatrixStack(),
                buffer.getBuffer(RenderType.lines()),
                box,
                r, g, b, a
        );
    }
}