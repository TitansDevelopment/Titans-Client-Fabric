package dev.lvstrng.argon.command.commands;

import dev.lvstrng.argon.TitansClient;
import dev.lvstrng.argon.command.Command;
import dev.lvstrng.argon.managers.CommandManager;

public class HelpCommand extends Command {

    public HelpCommand() {
        super("help", "Lists all commands.", "h", "commands");
    }

    @Override
    public void execute(String[] args) {
        CommandManager.sendMessage("§b--- Commands ---");
        for (Command cmd : TitansClient.INSTANCE.getCommandManager().getCommands()) {
            CommandManager.sendMessage("§7." + cmd.getName() + " - §f" + cmd.getDescription());
        }
        CommandManager.sendMessage("§b----------------");
    }
}
