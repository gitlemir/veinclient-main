package com.krisstal.crybaby.Other.Friends;

import com.google.gson.*;
import com.krisstal.crybaby.ClickGui.settings.*;
import com.krisstal.crybaby.Modules.Module;
import com.krisstal.crybaby.Modules.ModuleManager;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Base64;
import java.util.Map;

import static com.krisstal.crybaby.ExampleMod.mc;

public class CfgSystem {
    private static final Gson gson = new GsonBuilder().setPrettyPrinting().create();
//    public static void saveConfig(String filename) {
//        try (FileWriter writer = new FileWriter(getConfigFile(filename))) {
//            for (Module m : ModuleManager.modules) {
//                writer.write(m.getName() + " {\n");
//                writer.write("  binding=" + m.getBinding() + "\n");
//                writer.write("  enable=" + m.isEnable() + "\n");
//                writer.write("}\n\n");
//            }
//        } catch (IOException e) {
//        }
//    }
//
//    public static void loadConfig(String filename) {
//        File file = getConfigFile(filename);
//        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
//            String line;
//            Module currentModule = null;
//            while ((line = reader.readLine()) != null) {
//                if (line.trim().isEmpty() || line.startsWith("//")) {
//                    continue;
//                }
//                if (line.endsWith(" {")) {
//                    String moduleName = line.substring(0, line.length() - 2);
//                    for (Module m : ModuleManager.modules) {
//                        if (m.getName().equals(moduleName)) {
//                            currentModule = m;
//                            break;
//                        }
//                    }
//                    if (currentModule == null) {
//                        continue;
//                    }
//                } else if (currentModule != null) {
//                    String[] parts = line.split("=");
//                    if (parts.length == 2) {
//                        String key = parts[0].trim();
//                        String value = parts[1].trim();
//                        if (key.equals("binding")) {
//                            currentModule.setBinding(Integer.parseInt(value));
//                        } else if (key.equals("enable")) {
//                            currentModule.setEnable(Boolean.parseBoolean(value));
//                        }
//                    }
//                }
//            }
//        } catch (IOException e) {
//        }
//    }

    public static void saveConfig(String filename) {
        JsonObject root = new JsonObject();

        for (Module module : ModuleManager.getModules()) {
            JsonObject moduleData = new JsonObject();
            moduleData.addProperty("enabled", module.isEnable());
            moduleData.addProperty("key", module.getBinding());

            JsonObject settingsObj = new JsonObject();
            for (Setting setting : module.settingList) {
                if (setting instanceof BooleanSetting ) {
                    BooleanSetting s = (BooleanSetting) setting;
                    settingsObj.addProperty(s.getName(), s.isEnabled());
                }else if (setting instanceof ColorSetting) {
                    ColorSetting s = (ColorSetting) setting;
                    settingsObj.addProperty(s.getName(), s.getColor());
                } else if (setting instanceof ModeSetting) {
                    ModeSetting s = (ModeSetting) setting;
                    settingsObj.addProperty(s.getName(), s.getMode());
                } else if (setting instanceof NumberSetting) {
                    NumberSetting s = (NumberSetting) setting;
                    settingsObj.addProperty(s.getName(), s.getValue());
                }
            }

            moduleData.add("settings", settingsObj);
            root.add(module.getName(), moduleData);
        }

        try {
            try (Writer writer = new FileWriter(getConfigFile(filename))) {
                String cryptedjson = gson.toJson(root);
                String json = Base64.getEncoder().encodeToString(cryptedjson.getBytes(StandardCharsets.UTF_8));// gson.toJson(root);
                writer.write(json);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
//        try (FileWriter writer = new FileWriter(getConfigFile(filename))) {
//            for (Module m : ModuleManager.modules) {
//                writer.write(m.getName() + " {\n");
//                writer.write("  binding=" + m.getBinding() + "\n");
//                writer.write("  enable=" + m.isEnable() + "\n");
//                writer.write("}\n\n");
//            }
//        } catch (IOException e) {
//        }
    }

    public static void loadConfig(String filename) {
        File file = getConfigFile(filename);
        if (!file.exists()) return;
     //   try (Reader reader = new FileReader(file)) {
            JsonParser aa = new JsonParser();
        String configString;
        try (FileReader reader = new FileReader(file)) {
            StringBuilder content = new StringBuilder();
            char[] buffer = new char[1024];
            int bytesRead;
            while ((bytesRead = reader.read(buffer)) != -1) {
                content.append(buffer, 0, bytesRead);
            }
            configString = content.toString();
            String decripted = new String(Base64.getDecoder().decode(configString));


        JsonObject root = aa.parse(decripted).getAsJsonObject();

            for (Map.Entry<String, JsonElement> entry : root.entrySet()) {
                Module module = ModuleManager.get(entry.getKey());
                if (module == null) continue;

                JsonObject moduleData = entry.getValue().getAsJsonObject();
                if (moduleData.has("key")) {
                    module.setBinding(moduleData.get("key").getAsInt());
                }
                if (moduleData.has("enabled")) {
                    module.setEnable(moduleData.get("enabled").getAsBoolean());
                }

                JsonObject settings = moduleData.getAsJsonObject("settings");
                for (Setting setting : module.settingList) {
                    if (!settings.has(setting.getName())) continue;

                    JsonElement settingElement = settings.get(setting.getName());

                    if (setting instanceof BooleanSetting ) {
                        BooleanSetting s = (BooleanSetting) setting;
                        s.setEnabled(settingElement.getAsBoolean());
                    }  else if (setting instanceof ColorSetting) {
                        ColorSetting s = (ColorSetting) setting;
                        s.setColor(settingElement.getAsInt());
                    } else if (setting instanceof ModeSetting) {
                        ModeSetting s = (ModeSetting) setting;
                        s.setMode(settingElement.getAsString());
                    } else if (setting instanceof NumberSetting ) {
                        NumberSetting s = (NumberSetting) setting;
                        s.setValue(settingElement.getAsDouble());
                    }
                }
            }
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

//        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
//            String line;
//            Module currentModule = null;
//            while ((line = reader.readLine()) != null) {
//                if (line.trim().isEmpty() || line.startsWith("//")) {
//                    continue;
//                }
//                if (line.endsWith(" {")) {
//                    String moduleName = line.substring(0, line.length() - 2);
//                    for (Module m : ModuleManager.modules) {
//                        if (m.getName().equals(moduleName)) {
//                            currentModule = m;
//                            break;
//                        }
//                    }
//                    if (currentModule == null) {
//                        continue;
//                    }
//                } else if (currentModule != null) {
//                    String[] parts = line.split("=");
//                    if (parts.length == 2) {
//                        String key = parts[0].trim();
//                        String value = parts[1].trim();
//                        if (key.equals("binding")) {
//                            currentModule.setBinding(Integer.parseInt(value));
//                        } else if (key.equals("enable")) {
//                            currentModule.setEnable(Boolean.parseBoolean(value));
//                        }
//                    }
//                }
//            }
//        } catch (IOException e) {
//        }
    }


    private static File getConfigFile(String filename) {
            File azensDir = new File(mc.gameDirectory, "vein");
            if (!azensDir.exists()) {
                azensDir.mkdirs();
            }
            return new File(azensDir,filename + ".venvs");
        }

}