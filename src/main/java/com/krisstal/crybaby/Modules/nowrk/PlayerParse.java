package com.krisstal.crybaby.Modules.nowrk;

import com.krisstal.crybaby.Modules.Category;
import com.krisstal.crybaby.Modules.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.client.network.play.NetworkPlayerInfo;
import net.minecraft.util.text.StringTextComponent;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.Collection;
import java.util.Objects;

public class PlayerParse extends Module {
    public PlayerParse(){
        super("PlayerParse", Category.Player, 0);
    }


    @Override
    public void onEnable() {
        File dir = new File(mc.gameDirectory, "playerparse.txt");

        Collection<NetworkPlayerInfo> players = Objects.requireNonNull(Minecraft.getInstance().getConnection()).getOnlinePlayers();

        players.forEach((loadedPlayer) -> {
            String name = loadedPlayer.getProfile().getName();

            if (!dir.exists()) {
                try {
                    dir.createNewFile();
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }

            try {
                Files.write(Paths.get(dir.getPath()), "\n".getBytes(), StandardOpenOption.APPEND);
                Files.write(Paths.get(dir.getPath()), name.getBytes(), StandardOpenOption.APPEND);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });

        Minecraft.getInstance().player.sendMessage(new StringTextComponent("\u0424\u0430\u0439\u043B \u0441 \u0438\u0433\u0440\u043E\u043A\u0430\u043C\u0438 \u0441\u043E\u0445\u0440\u0430\u043D\u0435\u043D \u0432: " + dir.getAbsolutePath()), Minecraft.getInstance().player.getUUID());
    }

    @Override
    public void onDisable() {}
}
