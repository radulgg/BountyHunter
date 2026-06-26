package main.bountyHunter.command;

import main.bountyHunter.*;
import main.bountyHunter.command.sub.BAddSubCommand;
import main.bountyHunter.command.sub.BSellSubCommand;
import main.bountyHunter.command.sub.ReloadSubCommand;
import main.bountyHunter.manager.CooldownManager;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.util.StringUtil;

import java.util.*;

public class BountyCommand implements CommandExecutor, TabCompleter {

    private final BountyHunter plugin;
    private final Map<String, AbstractSubCommand> subCommands = new HashMap<>();

    public BountyCommand(BountyHunter plugin) {
        register(new BAddSubCommand(plugin));
        register(new BSellSubCommand(plugin));
        register(new ReloadSubCommand(plugin));
        this.plugin = plugin;
    }

    private void register(AbstractSubCommand command) {
        subCommands.put(command.getName().toLowerCase(), command);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        FileConfiguration config = plugin.getConfig();

        if (args.length == 0 || !subCommands.containsKey(args[0].toLowerCase())) {
            sendHelp(sender);
            return true;
        }

        if (sender instanceof Player player) {
            CooldownManager cm = plugin.getCooldownManager();
            if (cm.hasCooldown(player.getUniqueId())) {
                String time = String.format("%.1f", cm.getRemainingTime(player.getUniqueId()));
                player.sendMessage(Objects.requireNonNull(config.getString("messages.cooldown")).replace("{time}", time));
                return true;
            }
            cm.setCooldown(player.getUniqueId());
        }

        AbstractSubCommand subCommand = subCommands.get(args[0].toLowerCase());
        String[] subArgs = Arrays.copyOfRange(args, 1, args.length);
        subCommand.execute(sender, subArgs);

        return true;
    }

    private void sendHelp(CommandSender sender) {
        sender.sendMessage("§6--- §fСписок команд плагина BountyHunter §6---");
        for (AbstractSubCommand sub : subCommands.values()) {
            sender.sendMessage("§6/bounty §f" + sub.getName() + " " + sub.getSyntax() + " - " + sub.getDescription());
        }
        sender.sendMessage("§6----------------------------------------");
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 1) {
            return StringUtil.copyPartialMatches(args[0], subCommands.keySet(), new ArrayList<>());
        }
        if (args.length > 1) {
            String firstArg = args[0].toLowerCase();
            if (subCommands.containsKey(firstArg)) {
                AbstractSubCommand subCommand = subCommands.get(firstArg);
                    String[] subArgs = Arrays.copyOfRange(args, 1, args.length);
                    return subCommand.onTabComplete(sender, subArgs);
            }
        }
        return Collections.emptyList();
    }

}
