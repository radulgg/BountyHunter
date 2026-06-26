package main.bountyHunter.command;

import org.bukkit.command.CommandSender;

import java.util.List;

public abstract class AbstractSubCommand {

    public abstract String getName();
    public abstract String getDescription();
    public abstract String getSyntax();
    public abstract List<String> onTabComplete(CommandSender sender, String[] args);
    public abstract void execute(CommandSender sender, String[] args);

}
