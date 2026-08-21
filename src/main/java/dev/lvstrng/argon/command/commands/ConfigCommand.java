package dev.lvstrng.argon.command.commands;

import dev.lvstrng.argon.TitansClient;
import dev.lvstrng.argon.command.Command;
import dev.lvstrng.argon.managers.CommandManager;
import java.util.List;

public class ConfigCommand extends Command {

    public ConfigCommand() {
        super("config", "Manage configurations.", "c", "profile");
    }

    @Override
    public void execute(String[] args) {
        if (args.length == 0) {
            CommandManager.sendMessage("Usage: .config <create|load|save|list> [name]");
            return;
        }

        String action = args[0].toLowerCase();
        
        if (action.equals("list")) {
            List<String> profiles = TitansClient.INSTANCE.getProfileManager().listProfiles();
            CommandManager.sendMessage("§b--- Configs (" + profiles.size() + ") ---");
            for (String p : profiles) {
                if (p.equals(TitansClient.INSTANCE.getProfileManager().getCurrentProfile())) {
                    CommandManager.sendMessage("§a- " + p + " (Active)");
                } else {
                    CommandManager.sendMessage("§7- " + p);
                }
            }
            CommandManager.sendMessage("§b-------------------");
            return;
        }

        if (args.length < 2) {
            CommandManager.sendMessage("Usage: .config " + action + " <name>");
            return;
        }

        String name = args[1];

        switch (action) {
            case "create":
            case "save":
                TitansClient.INSTANCE.getProfileManager().saveProfile(name);
                CommandManager.sendMessage("§aSuccessfully saved config: §f" + name);
                break;
            case "load":
                if (TitansClient.INSTANCE.getProfileManager().loadProfile(name)) {
                    CommandManager.sendMessage("§aSuccessfully loaded config: §f" + name);
                } else {
                    CommandManager.sendMessage("§cConfig not found: §f" + name);
                }
                break;
            default:
                CommandManager.sendMessage("Usage: .config <create|load|save|list> [name]");
                break;
        }
    }
}
