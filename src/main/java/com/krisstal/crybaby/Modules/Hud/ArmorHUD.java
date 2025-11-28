package com.krisstal.crybaby.Modules.Hud;

import com.krisstal.crybaby.ExampleMod;
import com.krisstal.crybaby.Modules.Category;
import com.krisstal.crybaby.Modules.Module;
import com.krisstal.crybaby.utils.render.DrawHelper;
import com.krisstal.crybaby.utils.styled.StyledFontRenderer;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.lwjgl.opengl.GL11;

import java.awt.*;

public class ArmorHUD extends Module {

    public ArmorHUD() {
        super("ArmorHUD", Category.Hud, 0);
    }
    private int x = 30;
    private int y = 500;
    private final int slotSize = 24;
    private final int padding = 5;
    private final int slotSpacing = -3;
    private final int textPadding = 2;
    private int totalWidth;
    private int totalHeight;
    private boolean initialized = false;
    private int maxTextWidth;

    private void initialize() {
        if (!initialized) {
            maxTextWidth = (int) StyledFontRenderer.getWidth(ExampleMod.font2, "100%");
            totalWidth = padding + slotSize + textPadding + maxTextWidth + padding;
            totalHeight = padding * 1 + (4 * slotSize) + (3 * slotSpacing);
            initialized = true;
            clampToScreenBounds();
        }
    }

    @SubscribeEvent
    public void render(RenderGameOverlayEvent e) {
        if (e.getType() == RenderGameOverlayEvent.ElementType.TEXT && mc.player != null) {
            initialize();
            clampToScreenBounds();

            EquipmentSlotType[] slots = {
                    EquipmentSlotType.HEAD,
                    EquipmentSlotType.CHEST,
                    EquipmentSlotType.LEGS,
                    EquipmentSlotType.FEET
            };

            DrawHelper.ClientRect3(
                    x,
                    y+4,
                    totalWidth,
                    totalHeight,
                    new Color(0x76000000, true)
            );

            for (int i = 0; i < 4; i++) {
                int slotY = y + padding + i * (slotSize + slotSpacing);
                renderArmorSlot(e.getMatrixStack(), slots[i], x + padding, slotY);
            }
        }
    }

    private void renderArmorSlot(MatrixStack matrixStack, EquipmentSlotType slot, int xPos, int yPos) {
        ItemStack armorStack = mc.player.getItemBySlot(slot);
        if (!armorStack.isEmpty()) {
            // Отрисовка предмета брони
            GL11.glPushMatrix();
            GL11.glEnable(GL11.GL_BLEND);
            RenderHelper.turnBackOn();

            float scale = 1.5f;
            GL11.glTranslatef(xPos, yPos, 0);
            GL11.glScalef(scale, scale, 1);
            mc.getItemRenderer().renderAndDecorateItem(armorStack, 0, 0);

            GL11.glScalef(1/scale, 1/scale, 1);
            GL11.glTranslatef(-xPos, -yPos, 0);
            GL11.glPopMatrix();
            RenderHelper.turnOff();

            // Расчет прочности
            int maxDamage = armorStack.getMaxDamage();
            int currentDamage = armorStack.getDamageValue();
            int durability = maxDamage - currentDamage;
            float percentage = (durability * 100f) / maxDamage;

            String durabilityText = String.format("%d%%", (int) percentage);
            Color color = getDurabilityColor(percentage);

            // Новые настройки для текста под иконкой
            float textScale = 0.75f;
            int textHeight = (int) (mc.font.lineHeight * textScale);

            // Позиция текста под иконкой
            int textX = xPos + slotSize + 3;
            int textY = yPos + slotSize -7; // 2 пикселя под иконкой

            // Применение масштаба к тексту
            matrixStack.pushPose();
            matrixStack.translate(textX, textY, 0);
            matrixStack.scale(textScale, textScale, 1);
            StyledFontRenderer.drawString(
                    matrixStack,
                    ExampleMod.font2,
                    durabilityText,
                    0,
                    0,
                    color
            );
            matrixStack.popPose();
        }
    }

    private Color getDurabilityColor(float percentage) {
        if (percentage < 25) return Color.RED;
        if (percentage < 60) return Color.YELLOW;
        return Color.GREEN;
    }

    @SubscribeEvent
    public void onMouseDrag(GuiScreenEvent.MouseDragEvent e) {
        if (mc.screen instanceof ChatScreen) {
            initialize();

            if (e.getMouseX() >= x &&
                    e.getMouseX() <= x + totalWidth &&
                    e.getMouseY() >= y &&
                    e.getMouseY() <= y + totalHeight) {

                x = (int) (e.getMouseX() - totalWidth / 2);
                y = (int) (e.getMouseY() - totalHeight / 2);
                clampToScreenBounds();
            }
        }
    }

    private void clampToScreenBounds() {
        if (mc.getWindow() == null) return;

        int screenWidth = mc.getWindow().getGuiScaledWidth();
        int screenHeight = mc.getWindow().getGuiScaledHeight();

        if (x + totalWidth > screenWidth) {
            x = screenWidth - totalWidth;
        }
        if (x < 0) {
            x = 0;
        }
        if (y + totalHeight > screenHeight) {
            y = screenHeight - totalHeight;
        }
        if (y < 0) {
            y = 0;
        }
    }
}