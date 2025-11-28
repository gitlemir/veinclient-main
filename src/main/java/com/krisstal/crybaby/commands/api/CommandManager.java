package com.krisstal.crybaby.commands.api;

import com.krisstal.crybaby.commands.impl.ConfigCommand;

import java.util.ArrayList;
import java.util.List;

public class CommandManager {
    private final List<Command> commands = new ArrayList<>();
    private String prefix = ".";

    public CommandManager() {
        register(new ConfigCommand());
    }

    private void register(Command command) {
        commands.add(command);
    }

    public void handleCommand(String input) {
     //   if (!input.startsWith(".")) return;
        String[] split = input.substring(1).split(" ");
        if (split.length == 0) return;

        String commandName = split[0];
        String[] args = new String[split.length - 1];
        System.arraycopy(split, 1, args, 0, args.length);

        for (Command cmd : commands) {
            if (cmd.getName().equalsIgnoreCase(commandName)) {
                try {
                    cmd.execute(args);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
                return;
            }
        }

     //   ChatUtility.addChatMessage("§cНеизвестная команда. Напиши §7.help §cдля списка.");
    }
    public String getPrefix() {
        return prefix;
    }
    public void setPrefix(String prefix) {
        this.prefix = prefix;
    }
    public List<Command> getCommands() {
        return commands;
    }
}
