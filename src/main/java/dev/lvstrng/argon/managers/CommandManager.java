package dev.lvstrng.argon.managers;

import dev.lvstrng.argon.command.Command;
import dev.lvstrng.argon.command.commands.BindCommand;
import dev.lvstrng.argon.command.commands.ConfigCommand;
import dev.lvstrng.argon.command.commands.HelpCommand;
import dev.lvstrng.argon.command.commands.ToggleCommand;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

public class CommandManager {
    private final List<Command> commands = new ArrayList<>();
    private String prefix = ".";

    public CommandManager() {
        commands.add(new BindCommand());
        commands.add(new ToggleCommand());
        commands.add(new HelpCommand());
        commands.add(new ConfigCommand());
    }

    public boolean processCommand(String message) {
        if (!message.startsWith(prefix)) return false;

        String[] split = message.substring(prefix.length()).trim().split(" ");
        if (split.length == 0 || split[0].isEmpty()) return true;

        String commandName = split[0];
        String[] args = new String[split.length - 1];
        System.arraycopy(split, 1, args, 0, split.length - 1);

        for (Command cmd : commands) {
            if (cmd.getName().equalsIgnoreCase(commandName)) {
                try {
                    cmd.execute(args);
                } catch (Exception e) {
                    sendMessage("§cError executing command.");
                    e.printStackTrace();
                }
                return true;
            }
            for (String alias : cmd.getAliases()) {
                if (alias.equalsIgnoreCase(commandName)) {
                    try {
                        cmd.execute(args);
                    } catch (Exception e) {
                        sendMessage("§cError executing command.");
                        e.printStackTrace();
                    }
                    return true;
                }
            }
        }
        
        sendMessage("§cUnknown command. Type " + prefix + "help for a list of commands.");
        return true;
    }

    public List<Command> getCommands() {
        return commands;
    }

    public String getPrefix() {
        return prefix;
    }

    public void setPrefix(String prefix) {
        this.prefix = prefix;
    }

    public static void sendMessage(String message) {
        if (MinecraftClient.getInstance().player != null) {
            MinecraftClient.getInstance().player.sendMessage(Text.literal("§8[§bTitans§8] §7" + message), false);
        }
    }
}
