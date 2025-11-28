package com.krisstal.crybaby.Modules;



import com.krisstal.crybaby.ExampleMod;
import com.krisstal.crybaby.Modules.Hud.*;
import com.krisstal.crybaby.Modules.Hud.Theme;
import com.krisstal.crybaby.Modules.combat.LegitAura;
import com.krisstal.crybaby.Modules.nowrk.AutoRespawn;
import com.krisstal.crybaby.Modules.nowrk.MiddlePearl;
import com.krisstal.crybaby.Modules.player.*;
import com.krisstal.crybaby.Modules.visual.*;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;

import static com.krisstal.crybaby.Modules.Module.mc;

public class ModuleManager {
    public static ArrayList<Module> modules = new ArrayList<>();

    public static void list() {

//        add(new ChinaHat());Z
        add(new LegitAura());
        add(new CustomHitbox());
        add(new ViewModel());
        add(new SwingAnimation());
        add(new WorldTweaks());
        add(new HitParticles());
        add(new Crosshair());
        add(new StarSpawner());
        add(new HitBubble());
        add(new BuffHUD());
        add(new JumpCircle());
        add(new Gamma());
        add(new NoRender());
        add(new Theme());
        add(new Trails());
        add(new TargetHUD());
        add(new ArmorHUD());
        add(new hud());
        add(new PlayerInfo());
        add(new BigBoys());
        add(new TargestEsp());
        add(new GradientFog());
        add(new AutoRespawn());
        add(new MiddlePearl());
        add(new Unhook());
        //37
    }

    public static void add(Module m) {
        modules.add(m);
    }

    public static ArrayList<Module> getModules() {
        return modules;
    }

    public static void keyPressed(int key, int action) {
        if (action == 1) {
            for (Module m : getModules()) {
                if(mc.screen == null) {
                    if (m.getBinding() == key) {
                        m.toggle();
                    } else if (key == GLFW.GLFW_KEY_RIGHT_SHIFT) {
                        mc.setScreen(ExampleMod.clickGUIScreen);
                    }
                }
            }
        }
    }

    public static ArrayList<Module> getModulesInCategory(Category c) {
        ArrayList<Module> mods = new ArrayList<Module>();
        for (Module m : modules) {
            if (m.getCategory().name().equalsIgnoreCase(c.name())) {
                mods.add(m);
            }
        }
        return mods;
    }


    public static <T extends Module> T get(String name) {
        return modules.stream()
                .filter(module -> module.getName().equalsIgnoreCase(name))
                .map(module -> (T) module)
                .findAny()
                .orElse(null);
    }
}