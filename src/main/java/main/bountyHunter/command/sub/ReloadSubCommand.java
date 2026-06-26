package main.bountyHunter.command.sub;

import main.bountyHunter.BountyHunter;
import main.bountyHunter.command.AbstractSubCommand;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.Collections;
import java.util.List;

public class ReloadSubCommand extends AbstractSubCommand {

    private final BountyHunter plugin;

    public ReloadSubCommand(BountyHunter plugin) {
        this.plugin = plugin;
    }

    @Override
    public String getName() {
        return "reload";
    }

    @Override
    public String getDescription() {
        return "Перезагрузить конфиг плагина";
    }

    @Override
    public String getSyntax() {
        return "";
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, String[] args) {
        return Collections.emptyList();
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        FileConfiguration config = plugin.getConfig();
        if (!sender.hasPermission("bounty.admin")) {
            sender.sendMessage(config.getString("messages.no-permission"));
            return;
        }
        plugin.reloadConfig();
        sender.sendMessage("§6[BountyHunter] §aКонфигурация успешно перезагружена!");
    }
}
