package com.krisstal.crybaby.Modules.player;

import com.krisstal.crybaby.Event.UnhookEvent;
import com.krisstal.crybaby.ExampleMod;
import com.krisstal.crybaby.Modules.Category;
import com.krisstal.crybaby.Modules.Module;
import com.krisstal.crybaby.Modules.ModuleManager;
import net.minecraftforge.common.MinecraftForge;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

public class Unhook extends Module {
    public Unhook() {
        super("unhook", Category.Player,0);
    }
    @Override
    public void onEnable() {
        super.onEnable();
        ExampleMod.unHooked = true;
        clearLogs();
        MinecraftForge.EVENT_BUS.post(new UnhookEvent());
        for (Module md : ModuleManager.getModules()) {
            md.setEnable(false);
        }
        ModuleManager.getModules().clear();
        clearMemory();
    }

    private void clearMemory() {
        try {
            System.gc();
            System.runFinalization();
            System.gc();
            Thread.sleep(100L);
            System.gc();
            System.runFinalization();
            Thread.sleep(200L);
            System.gc();
            System.runFinalization();
            Thread.sleep(300L);
            System.gc();
            System.runFinalization();
        }
        catch (InterruptedException interruptedException) {
            throw new RuntimeException(interruptedException);
        }
        System.gc();
    }

    private void clearLogs() {
        // Clean chat
        mc.gui.getChat().clearMessages(true);


        // Clean log
        try {
            File file = new File(mc.gameDirectory + File.separator + "logs" + File.separator + "latest.log");
            FileInputStream fis = new FileInputStream(file);
            BufferedReader reader = new BufferedReader(new InputStreamReader(fis, StandardCharsets.UTF_8));
            ArrayList<String> lines = new ArrayList<>();
            String line;
            while ((line = reader.readLine()) != null) {
                if(line.contains("vein") || line.contains("Vein") || line.contains("$$") || line.contains("\\______/")
                        || line.contains("By pan4ur, 06ED") || line.contains("\u26A1") || line.contains("com.krisstal"))
                    continue;
                lines.add(line);
            }
            fis.close();
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
                for (String s : lines)
                    writer.write(s + "\n");
            } catch (Exception ignored) {
            }

        } catch (IOException ignored) {

    }
    }

}
