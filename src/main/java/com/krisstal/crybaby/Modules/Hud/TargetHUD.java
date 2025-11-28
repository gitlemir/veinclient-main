package com.krisstal.crybaby.Modules.Hud;

import com.krisstal.crybaby.ClickGui.settings.ModeSetting;
import com.krisstal.crybaby.ExampleMod;
import com.krisstal.crybaby.Modules.Category;
import com.krisstal.crybaby.Modules.Module;
import com.krisstal.crybaby.utils.render.DrawHelper;
import com.krisstal.crybaby.utils.styled.StyledFontRenderer;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.potion.Effects;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.EntityRayTraceResult;
import net.minecraft.util.math.RayTraceResult;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.awt.*;
import java.util.HashMap;
import java.util.Map;

public class TargetHUD extends Module {
    // Настройка выбора изображения
    public final ModeSetting Kotusettings = new ModeSetting("Kotu", "Kot1", "Kot2", "Kot3", "Kot4", "Kot5","Kot6","Kot7","Kot8","Kot9","Kot10");

    // Ресурсы для изображений
    private static final Map<String, ResourceLocation> IMAGE_MAP = new HashMap<>();
    static {
        IMAGE_MAP.put("Kot1", new ResourceLocation("images/kot1.png"));
        IMAGE_MAP.put("Kot2", new ResourceLocation("images/kot2.png"));
        IMAGE_MAP.put("Kot3", new ResourceLocation("images/kot3.png"));
        IMAGE_MAP.put("Kot4", new ResourceLocation("images/kot4.png"));
        IMAGE_MAP.put("Kot5", new ResourceLocation("images/kot5.png"));
        IMAGE_MAP.put("Kot6", new ResourceLocation("images/kot6.png"));
        IMAGE_MAP.put("Kot7", new ResourceLocation("images/kot7.png"));
        IMAGE_MAP.put("Kot8", new ResourceLocation("images/kot8.png"));
        IMAGE_MAP.put("Kot9", new ResourceLocation("images/kot9.png"));
        IMAGE_MAP.put("Kot10", new ResourceLocation("images/kot10.png"));
    }

    private LivingEntity currentTarget = null;
    private long targetLostTime = 0;
    private final long DISPLAY_DURATION = 5000; // 5 секунд в миллисекундах
    private boolean wasInChat = false; // Флаг для отслеживания предыдущего состояния чата
    private int lastRenderedWidth = 100; // Последняя рассчитанная ширина фона
    private int lastRenderedHeight = 40; // Высота фона остается постоянной

    public TargetHUD(){
        super("TargetHud", Category.Hud, 0);
        this.addSetting(Kotusettings);
    }

    int x = 5;
    int y = 5;

    @SubscribeEvent
    public void onRenderGameOverlay(RenderGameOverlayEvent e) {
        if (e.getType() == RenderGameOverlayEvent.ElementType.TEXT) {
            assert mc.player != null;
            LivingEntity newTarget = null;
            boolean hasTarget = false;
            boolean isInChat = mc.screen instanceof ChatScreen;

            // Обработка выхода из чата
            if (wasInChat && !isInChat) {
                currentTarget = null;
                targetLostTime = 0;
            }
            wasInChat = isInChat;

            // Проверка двух случаев: в чате и при наведении на сущность
            if (isInChat) {
                // В чате всегда показываем игрока (если он жив)
                if (mc.player.isAlive()) {
                    renderHud(e, mc.player);
                    currentTarget = mc.player;
                    targetLostTime = 0;
                } else {
                    currentTarget = null;
                    targetLostTime = 0;
                }
                return;
            } else {
                try {
                    // Проверяем, наведено ли на живую сущность
                    if (mc.hitResult != null && mc.hitResult.getType() == RayTraceResult.Type.ENTITY) {
                        Entity entity = ((EntityRayTraceResult) mc.hitResult).getEntity();
                        if (entity instanceof LivingEntity) {
                            LivingEntity livingEntity = (LivingEntity) entity;
                            if (livingEntity.isAlive() && isEntityVisible(livingEntity)) {
                                newTarget = livingEntity;
                                hasTarget = true;
                            }
                        }}
                } catch (Exception ignored) {}
            }

            // Обработка новой цели
            if (hasTarget && newTarget != null) {
                // Если цель изменилась, обновляем
                if (currentTarget != newTarget) {
                    currentTarget = newTarget;
                    targetLostTime = 0; // Сброс таймера для новой цели
                }
                renderHud(e, newTarget);
            }
            // Если цель потеряна
            else {
                // Если была цель, но больше не наведено - устанавливаем время потери
                if (currentTarget != null && targetLostTime == 0) {
                    targetLostTime = System.currentTimeMillis();
                }

                // Если цель мертва - немедленно сбрасываем
                if (currentTarget != null && (!currentTarget.isAlive() || !isEntityVisible(currentTarget))) {
                    currentTarget = null;
                    targetLostTime = 0;
                }

                // Если прошло менее 5 секунд с момента потери цели и цель жива
                if (currentTarget != null && currentTarget.isAlive() && isEntityVisible(currentTarget) &&
                        (System.currentTimeMillis() - targetLostTime < DISPLAY_DURATION)) {
                    renderHud(e, currentTarget);
                }
                // Если прошло более 5 секунд или цель мертва, сбрасываем
                else {
                    currentTarget = null;
                    targetLostTime = 0;
                }
            }
        }
    }
    private boolean isEntityVisible(LivingEntity entity) {

        return !entity.isInvisible() && !entity.hasEffect(Effects.INVISIBILITY);
    }

    // Метод для отрисовки HUD
    private void renderHud(RenderGameOverlayEvent e, LivingEntity target) {
        if (target == null || !target.isAlive() || !isEntityVisible(target)) return;

        // Получаем имя сущности
        String displayName;
        if (target instanceof PlayerEntity) {
            displayName = ((PlayerEntity) target).getScoreboardName();
        } else {
            displayName = target.getDisplayName().getString();
        }

        // Рассчитываем ширину элементов
        int nickWidth = (int) ExampleMod.nebig.getWidth(displayName);
        int health = (int) Math.min(target.getHealth(), 20);
        String healthText = "HP:" + Math.round(health);
        int hpTextWidth = (int) ExampleMod.nobigg.getWidth(healthText);
        String status = health > 10 ? "HIGH HP" : "LOW HP";
        int statusWidth = (int) ExampleMod.nobigg.getWidth(status);

        // Рассчитываем необходимую ширину фона
        int requiredWidth = Math.max(
                45 + nickWidth, // Ширина для ника (5+30+5+nickWidth+5)
                Math.max(
                        40 + hpTextWidth + 1 + statusWidth, // Ширина для текста здоровья и статуса
                        95 // Минимальная ширина для полоски здоровья (40+55)
                )
        ) + 5; // Добавляем отступ справа

        // Обновляем полоску здоровья
        int barWidth = requiredWidth - 45; // Ширина полоски = общая ширина - отступы (40+5)
        barWidth = Math.max(barWidth, 0); // Защита от отрицательных значений

        // Рисуем фон с рассчитанной шириной
        DrawHelper.ClientRect3(x, y, requiredWidth, lastRenderedHeight, new Color(0x76000000, true));
        lastRenderedWidth = requiredWidth; // Сохраняем текущую ширину

        // Отрисовка изображения
        String selectedTheme = Kotusettings.getValString();
        ResourceLocation currentImage = IMAGE_MAP.getOrDefault(selectedTheme, IMAGE_MAP.get("Kot2"));
        mc.getTextureManager().bind(currentImage);
        AbstractGui.blit(e.getMatrixStack(),
                x + 5,
                y + 5,
                0, 0,
                30, 30,
                30, 30);

        // Отображение имени сущности
        StyledFontRenderer.draws(e.getMatrixStack(), ExampleMod.nebig,
                displayName,
                x + 40,
                y + 7,
                new Color(0xFFBDBDBD, true));

        // Отображение здоровья
        StyledFontRenderer.draws(e.getMatrixStack(), ExampleMod.nobigg,
                healthText,
                x + 40,
                y + 18,
                new Color(0xD7625D5D, true));

        // Статус WIN/LOSE
        Color statusColor = health > 10 ?
                new Color(0xFF55FF55) : // Зеленый
                new Color(0xFFFF5555);   // Красный

        // Позиция статуса с учетом ширины текста здоровья
        int statusX = x + 40 + hpTextWidth + 1;

        // Ограничение позиции статуса в пределах фона
        int maxStatusX = x + requiredWidth - 5 - statusWidth;
        if (statusX > maxStatusX) {
            statusX = maxStatusX;
        }

        StyledFontRenderer.draws(e.getMatrixStack(), ExampleMod.nobigg,
                status,
                statusX,
                y + 18,
                statusColor);

        // Полоска здоровья
        int barHeight = 6;
        int barX = x + 40;
        int barY = y + 28;

        // Фон полоски
        DrawHelper.ClientRect(barX,
                barY,
                barWidth,
                barHeight,
                new Color(0x55FFFFFF, true));

        int filledWidth = (int) ((health / 20.0) * barWidth);
        filledWidth = Math.min(filledWidth, barWidth); // Защита от переполнения

        if (filledWidth > 0) {
            DrawHelper.ClientRect(barX,
                    barY,
                    filledWidth,
                    barHeight,
                    new Color(Theme.RectColor(0), true));
        }
    }

    @SubscribeEvent
    public void onMouseDrag(GuiScreenEvent.MouseDragEvent e) {
        if (mc.screen instanceof ChatScreen) {
            assert mc.player != null;
            // Область перетаскивания с учетом динамических размеров
            if (e.getMouseX() > x && e.getMouseX() < x + lastRenderedWidth &&
                    e.getMouseY() > y && e.getMouseY() < y + lastRenderedHeight) {
                // Центрирование по горизонтали относительно новой ширины
                x = (int) e.getMouseX() - (lastRenderedWidth / 2);
                y = (int) e.getMouseY() - 20;
            }
        }
    }

    // Сброс при отключении модуля
    @Override
    public void onDisable() {
        super.onDisable();
        currentTarget = null;
        targetLostTime = 0;
        wasInChat = false;
        lastRenderedWidth = 100; // Восстановление дефолтного размера
    }
}