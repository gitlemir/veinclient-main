package com.krisstal.crybaby.commands.impl;

import com.krisstal.crybaby.Other.Friends.CfgSystem;
import com.krisstal.crybaby.commands.api.Command;
import com.krisstal.crybaby.utils.common.ClientUtil;
import net.minecraft.util.text.TextFormatting;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;

import static com.krisstal.crybaby.ExampleMod.mc;

public class ConfigCommand extends Command {
    public ConfigCommand() {
        super("cfg","config system","cfg load,save");
    }
    @Override
    public void execute(String[] args) {
        if (args.length == 0) {
            System.out.println("Usage: cfg config");
            return;
        }
        String action = args[0];

        switch (action.toLowerCase()) {
            case "dir":
                try {
                    File veinDir = new File(mc.gameDirectory, "vein");
                    if (!veinDir.exists()) {
                        veinDir.mkdir();
                    }
                    Runtime.getRuntime().exec("explorer " + veinDir.getAbsolutePath());
                } catch (IOException e) {
                    //      logger.log(TextFormatting.WHITE + "Папка с конфигурациями не найдена!" + e.getMessage());
                }
                break;
            case "save":
                if (!(args.length == 2)) return;
                String value = args[1];
                CfgSystem.saveConfig(value);
                break;
            case "load":
                if (!(args.length == 2)) return;
                String value1 = args[1];
                CfgSystem.loadConfig(value1);
                ClientUtil.print("Конфиг " + value1 + " успешно загружен");
                break;

        }
        //System.out.println(Arrays.toString(args) + " " + args.length + " AC: " + action + " value: " + value);
    }
}
