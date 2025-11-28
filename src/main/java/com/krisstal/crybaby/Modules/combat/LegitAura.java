package com.krisstal.crybaby.Modules.combat;

import com.krisstal.crybaby.ClickGui.settings.BooleanSetting;
import com.krisstal.crybaby.ClickGui.settings.ModeSetting;
import com.krisstal.crybaby.ClickGui.settings.NumberSetting;
import com.krisstal.crybaby.Modules.Category;
import com.krisstal.crybaby.Modules.Module;
import com.krisstal.crybaby.Other.Friends.FriendSystem;
import net.minecraft.client.entity.player.AbstractClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.EntityRayTraceResult;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.List;
import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;

public class LegitAura extends Module {
    public LegitAura(){
        super("HwAura", Category.Player, 0);
        addSetting(interpolate);
        addSetting(speedFactor);
        addSetting(dropSprint);
        addSetting(smoothFactor);
        addSetting(chatsttela);
    }
    public BooleanSetting speed = new BooleanSetting("Буст скорости", false);
    public BooleanSetting criticals2 = new BooleanSetting("ФлагКрит", false);
    public BooleanSetting interpolate = new BooleanSetting("Interpolate",true);
    public BooleanSetting dropSprint = new BooleanSetting("Drop Sprint",true);
    public NumberSetting speedFactor = new NumberSetting("SpeedFactor",0.1,1.0,0.1,0.1);
    public NumberSetting smoothFactor = new NumberSetting("SmoothFactor",0.1,1.0,0.1,0.1);
    public ModeSetting chatsttela = new ModeSetting("body","head","chest","legs","random");
    boolean onlyCriticals = true;
//    public float[] rotations(PlayerEntity target) {
//        double dx = target.getX() - mc.player.getX();
//        double dy = target.getY() - (mc.player.getY() + mc.player.getEyeHeight()) + 1.5;
//        double dz = target.getZ() - mc.player.getZ();
//        double distance = Math.sqrt(dx * dx + dz * dz);
//        float yaw = (float) Math.toDegrees(Math.atan2(dz, dx)) - 90.0F;
//        float pitch = (float) -Math.toDegrees(Math.atan2(dy, distance));
//
//        AxisAlignedBB hitbox = target.getBoundingBox();
//        float hitboxHeight = (float) (hitbox.maxY - hitbox.minY);
//        pitch += (float) (Math.random() - 0.5F) * hitboxHeight * 0.1F;
//
//        return new float[]{yaw, pitch};
//    }

    public float[] rotations(PlayerEntity target) {
        double dx = target.getX() - mc.player.getX();
        String mode =chatsttela.getMode();
        double bodyvalue = 0.0;
        switch (mode) {
            case "head":
                bodyvalue = 1.5;
                break;
            case "chest":
                bodyvalue = 0.9;
                break;
            case "legs":
                bodyvalue = 0.5;
                break;
            case "random": bodyvalue = ThreadLocalRandom.current().nextDouble(0.1,1.5); break;
        }
        double dy = target.getY() - (mc.player.getY() + mc.player.getEyeHeight()) + bodyvalue;
        double dz = target.getZ() - mc.player.getZ();
        double distance = Math.sqrt(dx * dx + dz * dz);
        float yaw = (float) Math.toDegrees(Math.atan2(dz, dx)) - 90.0F;
        float pitch = (float) -Math.toDegrees(Math.atan2(dy, distance));

        AxisAlignedBB hitbox = target.getBoundingBox();
        float hitboxHeight = (float) (hitbox.maxY - hitbox.minY);
        pitch += (float) (Math.random() - 0.5F) * hitboxHeight * 0.1F;

        return new float[]{yaw, pitch};
    }

    public static float interpolate(float current, float target, float speed, float smoothness) {
        float delta = target - current;
        if (Math.abs(delta) > 180.0F) {
            delta = (360.0F - Math.abs(delta)) * (delta > 0.0F ? -1.0F : 1.0F);
        }

        float step = delta * speed;
        float jitter = (float) (Math.random() - 0.5F) * 0.25F;
        return current + step * smoothness + jitter;
    }




    @SubscribeEvent
    public void Hit(TickEvent e) {
        if (mc.player == null || mc.crosshairPickEntity == null) return;

        Entity traceResult = ((EntityRayTraceResult) mc.hitResult).getEntity();

        if (traceResult == null){
            return;
        }

        Entity entity = mc.crosshairPickEntity;

        if (onlyCriticals && mc.player.fallDistance < 0.1) return;

        if (mc.player.getAttackStrengthScale(1f) >= (onlyCriticals ? 0.899f : 1f)) {
            if (!(entity instanceof PlayerEntity)) return;
            float[] rotations = rotations((PlayerEntity) entity);
            float yaw = mc.player.getViewYRot(0);
            float pitch = mc.player.getViewXRot(0);
            Random random = new Random();
            float speed = 0.21F + (random.nextFloat() * 0.08F);
            float smoothness = (float) smoothFactor.getValueFloat();

            yaw += (random.nextFloat() - 0.5F) * 7.0F;
            pitch += (random.nextFloat() - 0.5F) * 5.0F;
            yaw = interpolate(yaw, rotations[0], speed, smoothness);
            pitch = interpolate(pitch, rotations[1], speed, smoothness);
            //pitch = MathHelper.clamp(pitch,90,-90);
            float mouseSensitivity = (float) mc.options.sensitivity;
            float gcdFix = (float) (((mouseSensitivity * 0.6 + 0.2) * (mouseSensitivity * 0.6 + 0.2) * 8) * 0.15);
            yaw -= yaw % gcdFix;
            pitch -= pitch % gcdFix;
            mc.player.yRot = yaw;
            mc.player.xRot = pitch;

            if (mc.player.isSprinting() && dropSprint.isEnabled()) {
                mc.player.setSprinting(false);
            }

            mc.gameMode.attack(mc.player, entity);
            mc.player.swing(Hand.MAIN_HAND);
           if (dropSprint.isEnabled())  mc.player.setSprinting(true);
        }
    }

    public static void ro(){

    }

    @SubscribeEvent
    public void onUpdate(RenderWorldLastEvent event) {
        double range = 5;
        PlayerEntity player = mc.player;
        List<AbstractClientPlayerEntity> players = mc.level.players();

        PlayerEntity target = null;
        double closestDistance = Double.MAX_VALUE;
        float lowestHealth = Float.MAX_VALUE;

        for (PlayerEntity p : players) {
            if (p != player && mc.player.canSee(p) && !FriendSystem.isFriend(p.getScoreboardName())) {
                double distance = player.distanceTo(p);
                if (distance <= range && distance < closestDistance) {
                    closestDistance = distance;
                    target = p;
                    lowestHealth = p.getHealth();
                } else if (distance <= range && distance == closestDistance) {
                    if (p.getHealth() < lowestHealth) {
                        target = p;
                        lowestHealth = p.getHealth();
                    }
                }
            }

            if (target != null) {
                float[] rotations = rotations(target);
                float yaw = mc.player.getViewYRot(0);
                float pitch = mc.player.getViewXRot(0);
                Random random = new Random();
                float speed = (float) speedFactor.getValueFloat();//0.1f;//0.7F + (random.nextFloat() * 0.05F);
                float smoothness = (float) smoothFactor.getValueFloat();//0.9F;

                yaw += (random.nextFloat() - 0.5F) * 7.0F;
                pitch += (random.nextFloat() - 0.5F) * 4.0F;
                if (interpolate.isEnabled()) {
                    yaw = interpolate(yaw, rotations[0], speed, smoothness);
                    pitch = interpolate(pitch, rotations[1], speed, smoothness);
                }
                else {
                    yaw = rotations[0];
                    pitch = rotations[1];
                }

                float mouseSensitivity = (float) mc.options.sensitivity;
                float gcdFix = (float) (((mouseSensitivity * 0.6 + 0.2) * (mouseSensitivity * 0.6 + 0.2) * 8) * 0.15);
                yaw -= yaw % gcdFix;
                pitch -= pitch % gcdFix;
                mc.player.yRot = yaw;
                mc.player.xRot = pitch;
            }
        }
    }

    @SubscribeEvent
    public void onPlayerTick(TickEvent e) {
        if (mc.level == null) return;
        if (mc.level.isClientSide) {
            if(speed.isEnabled()) {
                assert mc.player != null;
                if (mc.player.isSprinting() && !mc.player.isOnGround()) {
                    for (Entity entity : mc.level.entitiesForRendering()) {
                        if (entity != mc.player) {
                            AxisAlignedBB playerBB = mc.player.getBoundingBox();
                            AxisAlignedBB entityBB = entity.getBoundingBox();
                            if (playerBB.intersects(entityBB)) {

                                mc.player.setDeltaMovement(mc.player.getDeltaMovement().x * 1.0030, mc.player.getDeltaMovement().y, mc.player.getDeltaMovement().z * 1.0030);
                            }
                        }
                    }
                }
            }
        }
    }

    @SubscribeEvent
    public void attck(AttackEntityEvent e) {
        if (e.getTarget() != mc.player && e.getEntity() == mc.player && criticals2.isEnabled()) {
            if (!mc.player.isOnGround()) {
                mc.player.setDeltaMovement(mc.player.getDeltaMovement().x, mc.player.getDeltaMovement().y - 5, mc.player.getDeltaMovement().z);
            }
        }
    }
}
