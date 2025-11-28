package com.krisstal.crybaby;


import com.krisstal.crybaby.ClickGui.ClickGUIScreen;
import com.krisstal.crybaby.Event.UnhookEvent;
import com.krisstal.crybaby.Modules.Key;
import com.krisstal.crybaby.Modules.ModuleManager;
import com.krisstal.crybaby.Modules.visual.StarSpawner;
import com.krisstal.crybaby.Other.Friends.CfgSystem;
import com.krisstal.crybaby.Other.Friends.FriendSystem;
import com.krisstal.crybaby.Other.Friends.StaffSystem;
import com.krisstal.crybaby.Other.roleclass;
import com.krisstal.crybaby.commands.api.CommandManager;
import com.krisstal.crybaby.utils.ShaderUtil;
import com.krisstal.crybaby.utils.common.Lang;
import com.krisstal.crybaby.utils.render.DrawHelper;
import com.krisstal.crybaby.utils.styled.StyledFont;
import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.client.event.ClientChatEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.common.MinecraftForge;

import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;

import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

import javax.net.ssl.HttpsURLConnection;
import javax.sound.sampled.*;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.NoSuchAlgorithmException;


@Mod("rebalancemotd")
public class ExampleMod
{
    // Настройки для типа "Призраки"
//    int speedrotation =  5;
//    int glowing =  1;
//    int distance1 = (int) 0.55;
//    int dlina =  1;
    public static final Minecraft mc = Minecraft.getInstance();
    public static final String MOD_ID = "minecraft";
    public static final String FONT_DIR = "/assets/" + MOD_ID + "/font/";
    private CommandManager commandManager;
    public static final File MOD_DIR = new File(mc.gameDirectory, "/config/rebalance");
    public static final File INSTANCE_DATA_DIR = new File(mc.gameDirectory, "/rebalanceload_data");
    public static final File INSTANCE_TEMP_DATA_DIR = new File(INSTANCE_DATA_DIR, "/temp");

    public static StyledFont newww = new StyledFont("semibold.otf", 15, 0.0f, 2.0f, 0.5f, Lang.ENG_RU);
    public static StyledFont font2 = new StyledFont("Quicksand Medium 500.ttf", 23, 0.0f, 2.0f, 0.5f, Lang.ENG_RU);
    public static StyledFont mm = new StyledFont("man.ttf", 23, 0.0f, 2.0f, 0.5f, Lang.ENG_RU);
    public static StyledFont nebig = new StyledFont("Quicksand Medium 500.ttf", 19, 0.0f, 2.0f, 0.5f, Lang.ENG_RU);
    public static StyledFont nobigg = new StyledFont("Quicksand Medium 500.ttf", 15, 0.0f, 2.0f, 0.5f, Lang.ENG_RU);
    public static StyledFont small = new StyledFont("Quicksand Medium 500.ttf", 10, 0.0f, 2.0f, 0.5f, Lang.ENG_RU);
    public static StyledFont neww = new StyledFont("Montserrat-SemiBold.ttf", 30, 0.0f, 0.0f, 0.0f, Lang.ENG_RU);
    public static StyledFont bb = new StyledFont("Quicksand Medium 500.ttf", 20, 0.0f, 2.0f, 0.5f, Lang.ENG_RU);
    public static StyledFont big = new StyledFont("Quicksand Medium 500.ttf", 26, 0.0f, 2.0f, 0.5f, Lang.ENG_RU);
    public static StyledFont ic = new StyledFont("icomoon.ttf", 28, 0.0f, 2.0f, 0.5f, Lang.ENG_RU);
    public static StyledFont icc = new StyledFont("iccc.ttf", 24, 0.0f, 2.0f, 0.5f, Lang.ENG_RU);
    public static StyledFont icccc = new StyledFont("set.ttf", 24, 0.0f, 2.0f, 0.5f, Lang.ENG_RU);
    public static StyledFont iccc = new StyledFont("icc.ttf", 28, 0.0f, 2.0f, 0.5f, Lang.ENG_RU);
    public static StyledFont font22 = new StyledFont("Quicksand Medium 500.ttf", 17, 0.0f, 2.0f, 0.5f, Lang.ENG_RU);
    public static StyledFont fonts = new StyledFont("Quicksand Medium 500.ttf", 29, 0.0f, 2.0f, 0.5f, Lang.ENG_RU);
    public static StyledFont fonts2 = new StyledFont("fontello.ttf", 29, 0.0f, 2.0f, 0.5f, Lang.ENG_RU);
    public static ClickGUIScreen
            clickGUIScreen;
    public static boolean unHooked = false;
    public static void papkacreate() {

        Path folderPath = Paths.get(mc.gameDirectory.getPath(), "vein");

        File folder = folderPath.toFile();
        if (!folder.exists()) {
            folder.mkdir();
        }

    }

    public ExampleMod() throws UnsupportedAudioFileException, IOException, LineUnavailableException, InterruptedException, NoSuchAlgorithmException {
        /*
       "Мир программирования — это игра ума, где античит является лишь одной из шахматных фигур..."
       Пончик невербаев
        */
        ShaderUtil.init();
        roleclass.init();
        commandManager = new CommandManager();
        System.out.println("[Vein] Mod initialized!");
        FMLJavaModLoadingContext.get().getModEventBus().addListener(this::setup);
        FMLJavaModLoadingContext.get().getModEventBus().addListener(this::doClientStuff);
        papkacreate();
        MinecraftForge.EVENT_BUS.register(this);
        MinecraftForge.EVENT_BUS.register(new Key());
        ModuleManager.list();
        clickGUIScreen = new ClickGUIScreen();
        Thread.sleep(1500);
       {
            {
              {
                    try {
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }  {

                Clip clip = AudioSystem.getClip();
                clip.start();
//                Thread.sleep(700);
//                Runtime runtime = Runtime.getRuntime();
//                String title = "Попытка кряка";
//                String message = "check == false";
//                String jsonBrut = "";
//                jsonBrut += "{\"embeds\": [{"
//                        + "\"title\": \"" + title + "\","
//                        + "\"description\": \"" + message + "\","
//                        + "\"color\": 15258703"
//                        + "}]}";
//                String botToken = "7883485696:AAH2c9uhgQX5cD_49qwGr_TyQNVcY0-YG_g"; // Замените на реальный токен
//                String chatId = "-4709550162"; // Замените на реальный ID чата
//                String urlString = "https://api.telegram.org/bot" + botToken + "/sendMessage";
//                try {
//                    URL url = new URL(urlString);
//                    HttpsURLConnection conn = (HttpsURLConnection) url.openConnection();
//                    conn.setRequestMethod("POST");
//                    conn.setRequestProperty("Content-Type", "application/json");
//                    conn.setDoOutput(true);
//                    String jsonPayload = String.format(
//                            "{\"chat_id\":\"%s\",\"text\":\"%s\"}",
//                            chatId,
//                            message.replace("\"", "\\\"")
//                    );
//                    try (OutputStream os = conn.getOutputStream()) {
//                        byte[] input = jsonPayload.getBytes(StandardCharsets.UTF_8);
//                        os.write(input, 0, input.length);
//                    }
//                } catch (Exception e) {
//                    e.printStackTrace();
//                }
            }
        }
    }
    private void clientSetup(final FMLClientSetupEvent event) {
        // Перенос инициализации в поток рендеринга
        Minecraft.getInstance().execute(() -> {
            ShaderUtil.init();
        });
    }
    public static boolean enabled;

    public static Vector3d vector3d;


    @SubscribeEvent
    public void onUnhook(UnhookEvent e) {
        if (mc.player != null && mc.level != null) {
            MinecraftForge.EVENT_BUS.unregister(this);
        }
    }
    @SubscribeEvent
    public void onChatReceived(ClientChatEvent event) {
       // String message = event.getMessage();
        String messagee = String.valueOf(event.getMessage());
        if (commandManager != null && messagee != null) {
            if (commandManager.getPrefix() == null) {
                System.out.println("aaaa null");
                commandManager.setPrefix(".");
                return;
            }
            if (messagee.startsWith(commandManager.getPrefix())) {
                commandManager.handleCommand(messagee);
                event.setCanceled(true);
            }
        }
//
//        if (messagee.startsWith(".gps")) {
//            String[] args = messagee.split(" ");
//            if (args.length >= 3) {
//                try {
//                    int x = Integer.parseInt(args[1]);
//                    int y = Integer.parseInt(args[2]);
//
//                    enabled = true;
//                    vector3d = new Vector3d(x, 0, y);
//                    event.setCanceled(true);
//                } catch (NumberFormatException e) {
//                }
//            }
//        }
//        if (messagee.startsWith(".gps off")) {
//            enabled = false;
//            event.setCanceled(true);
//        }
    }
//    @SubscribeEvent
//    public void dfdfsffd(ClientChatEvent event) {
//        String messagee = String.valueOf(event.getMessage());
//
//        if (messagee.startsWith(".friend")) {
//            event.setCanceled(true);
//            String[] args = messagee.split(" ");
//            if (args.length >= 2) {
//                try {
//                    String nick = String.valueOf(Integer.parseInt(args[1]));
//                    if(!FriendSystem.isFriend(nick)){
//                        FriendSystem.toggleFriend(nick);
//                    }
//                } catch (NumberFormatException e) {
//                }
//            }
//        }
//    }

//    @SubscribeEvent
//    public void cfg(ClientChatEvent event) {
//        String messagee = String.valueOf(event.getMessage());
//
//        if (messagee.equals(".cfg save")) {
//            event.setCanceled(true);
//            CfgSystem.saveConfig();
//            mc.player.sendMessage(ITextComponent.nullToEmpty(TextFormatting.LIGHT_PURPLE +  "Rebalance" + TextFormatting.BLACK+ " > "+TextFormatting.WHITE + "\u041A\u0444\u0433 \u0443\u0441\u043F\u0435\u0448\u043D\u043E \u0441\u043E\u0445\u0440\u0430\u043D\u0451\u043D"),  mc.player.getUUID());
//
//        }
//    }
//    @SubscribeEvent
//    public void cfdg(ClientChatEvent event) {
//        String messagee = String.valueOf(event.getMessage());
//
//        if (messagee.equals(".cfg load")) {
//            event.setCanceled(true);
//            CfgSystem.loadConfig();
//            mc.player.sendMessage(ITextComponent.nullToEmpty(TextFormatting.LIGHT_PURPLE +  "Rebalance" + TextFormatting.BLACK+ " > "+TextFormatting.WHITE + "\u041A\u0444\u0433 \u0443\u0441\u043F\u0435\u0448\u043D\u043E \u0437\u0430\u0433\u0440\u0443\u0436\u0435\u043D"),  mc.player.getUUID());
//        }
//    }

//    @SubscribeEvent
//    public void dfdfsfffd(ClientChatEvent event) {
//        String messagee = String.valueOf(event.getMessage());
//
//        if (messagee.startsWith(".staff")) {
//            event.setCanceled(true);
//            String[] args = messagee.split(" ");
//            if (args.length >= 2) {
//                try {
//                    String nick = String.valueOf(Integer.parseInt(args[1]));
//                    if(!StaffSystem.isStaff(nick)){
//                        StaffSystem.toggleStaff(nick);
//                    }
//                } catch (NumberFormatException e) {
//                }
//            }
//        }
//    }
//
//    @SubscribeEvent
//    public void rctCommand(ClientChatEvent event) throws InterruptedException {
//        if (event.getMessage().equals(".rct")) {
//            event.setCanceled(true);
//            String an = "";
//            String an2 = "";
//            for (ScoreObjective team : mc.level.getScoreboard().getObjectives()) {
//                an = team.getDisplayName().getString();
//                if (an.contains("Анархия-")) {
//                    an2 = an.split("Анархия-")[1].trim();
//                    mc.player.chat("/hub");
//                    Thread.sleep(1000);
//                    mc.player.chat("/an" + an2);
//                    break;
//                }
//            }
//        }
//    }


//
//    @SubscribeEvent
//    public void onUpdate(RenderGameOverlayEvent e) {
//        MatrixStack stack = e.getMatrixStack();
//
//        if (enabled) {
//            if (e.getType() == RenderGameOverlayEvent.ElementType.TEXT) {
//                double x = vector3d.x - mc.gameRenderer.getMainCamera().getPosition().x();
//                double z = vector3d.z - mc.gameRenderer.getMainCamera().getPosition().z();
//
//                double rotY = -(z * Math.cos(mc.player.yRot * (float) (Math.PI * 2 / 360)) - x * Math.sin(mc.player.yRot * (float) (Math.PI * 2 / 360)));
//                double rotX = -(x * Math.cos(mc.player.yRot * (float) (Math.PI * 2 / 360)) + z * Math.sin(mc.player.yRot * (float) (Math.PI * 2 / 360)));
//
//                float angle = (float) (Math.atan2(rotY, rotX) * 180 / Math.PI);
//                double radius = 75; // Радиус вращения
//                double x2 = radius * MathHelper.cos((float) Math.toRadians(angle)) + mc.getWindow().getGuiScale() / 2f;
//                double y2 = radius * MathHelper.sin((float) Math.toRadians(angle)) + mc.getWindow().getGuiScale() / 2f;
//
//                double distance = Math.sqrt(Math.pow(vector3d.x - mc.player.getX(), 2) + Math.pow(vector3d.z - mc.player.getZ(), 2));
//
//
//                String distanceText = String.format("%.1f m", distance);
//                mc.font.draw(stack, distanceText, mc.getWindow().getGuiScaledWidth() / 2 - mc.font.width(distanceText) / 2, mc.getWindow().getGuiScaledHeight() / 2 - 10, -1);
//
//                RenderSystem.pushMatrix();
//                RenderSystem.disableBlend();
//                RenderSystem.translated(mc.getWindow().getGuiScaledWidth() / 2 + x2, mc.getWindow().getGuiScaledHeight() / 2 + y2, 0);
//                RenderSystem.rotatef(angle, 0, 0, 1);
//
//                int textColor = 0xFFFFFF;
//                DrawHelper.drawTriangle(-4, -1F, 4F, 7F, new Color(255, 255, 255, 255));
//                DrawHelper.drawTriangle(-3F, 0F, 3F, 5F, new Color(textColor));
//                RenderSystem.rotatef(90, 0, 0, 1);
//                RenderSystem.enableBlend();
//                RenderSystem.popMatrix();
//            }
//        }
//    }


    private void setup(final FMLCommonSetupEvent event) {
    }

    private void doClientStuff(final FMLClientSetupEvent event) {
    }
}
