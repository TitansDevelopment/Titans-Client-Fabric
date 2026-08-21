package dev.lvstrng.argon.command.commands;

import dev.lvstrng.argon.TitansClient;
import dev.lvstrng.argon.command.Command;
import dev.lvstrng.argon.managers.CommandManager;
import dev.lvstrng.argon.module.Module;
import dev.lvstrng.argon.utils.KeyboardUtils;

public class BindCommand extends Command {

    public BindCommand() {
        super("bind", "Binds a module to a key.", "b");
    }

    @Override
    public void execute(String[] args) {
        if (args.length != 2) {
            CommandManager.sendMessage("Usage: .bind <module> <key>");
            return;
        }

        String moduleName = args[0];
        String keyName = args[1].toUpperCase();

        Module module = TitansClient.INSTANCE.getModuleManager().getModuleByName(moduleName);
        if (module == null) {
            CommandManager.sendMessage("§cUnknown module: " + moduleName);
            return;
        }

        if (keyName.equalsIgnoreCase("none") || keyName.equalsIgnoreCase("unbind") || keyName.equalsIgnoreCase("delete")) {
            module.setKey(0); // Assuming 0 is unbound
            CommandManager.sendMessage("§aUnbound " + module.getName() + ".");
            TitansClient.INSTANCE.getProfileManager().saveProfile();
            return;
        }

        int key = KeyboardUtils.getKey(keyName);
        if (key == -1) {
            CommandManager.sendMessage("§cUnknown key: " + keyName);
            return;
        }

        module.setKey(key);
        CommandManager.sendMessage("§aBound " + module.getName() + " to " + keyName + ".");
        TitansClient.INSTANCE.getProfileManager().saveProfile();
    }
}
