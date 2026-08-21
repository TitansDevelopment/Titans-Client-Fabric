package dev.lvstrng.argon.command.commands;

import dev.lvstrng.argon.TitansClient;
import dev.lvstrng.argon.command.Command;
import dev.lvstrng.argon.managers.CommandManager;
import dev.lvstrng.argon.module.Module;

public class ToggleCommand extends Command {

    public ToggleCommand() {
        super("toggle", "Toggles a module.", "t");
    }

    @Override
    public void execute(String[] args) {
        if (args.length != 1) {
            CommandManager.sendMessage("Usage: .toggle <module>");
            return;
        }

        String moduleName = args[0];
        Module module = TitansClient.INSTANCE.getModuleManager().getModuleByName(moduleName);
        
        if (module == null) {
            CommandManager.sendMessage("§cUnknown module: " + moduleName);
            return;
        }

        module.toggle();
        CommandManager.sendMessage(module.getName() + " is now " + (module.isEnabled() ? "§aEnabled" : "§cDisabled") + "§7.");
        TitansClient.INSTANCE.getProfileManager().saveProfile();
    }
}
