package main.bountyHunter.command.sub;

import main.bountyHunter.BountyHunter;
import main.bountyHunter.command.AbstractSubCommand;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.util.StringUtil;

import java.util.*;

public class BAddSubCommand extends AbstractSubCommand {

    private final BountyHunter plugin;

    public BAddSubCommand(BountyHunter plugin) {
        this.plugin = plugin;
    }

    @Override
    public String getName() {
        return "add";
    }

    @Override
    public String getDescription() {
        return "Объявить награду за голову игрока";
    }

    @Override
    public String getSyntax() {
        return "<ник_игрока> <сумма>";
    }


    @Override
    public void execute(CommandSender sender, String[] args) {
        FileConfiguration config = plugin.getConfig();

        if (args.length < 2) {
            sender.sendMessage("§cНедостаточно аргументов! Используйте: /bounty " + getName() + " " + getSyntax());
            return;
        }

        Player target = Bukkit.getPlayerExact(args[0]);
        if (target == null) {
            sender.sendMessage(Objects.requireNonNull(config.getString("messages.target-offline")).replace("{target}", args[0]));
            return;
        }

        if (sender instanceof Player player) {
            if (player.getUniqueId().equals(target.getUniqueId())) {
                player.sendMessage(config.getString("messages.self-order"));
                return;
            }
        }

        if (plugin.getBountyManager().isBounty(target.getUniqueId())) {
            String alreadyLoadedMsg = Objects.requireNonNull(config.getString("messages.already-has-bounty"))
                    .replace("{target}", target.getName());
            sender.sendMessage(alreadyLoadedMsg);
            if (sender instanceof Player) {
                plugin.getCooldownManager().removeCooldown(((Player) sender).getUniqueId());
            }
            return;
        }

        int price;
        try {
            price = Integer.parseInt(args[1]);
        } catch (NumberFormatException e) {
            sender.sendMessage(config.getString("messages.invalid-amount"));
            return;
        }

        if (price <= 0) {
            sender.sendMessage(config.getString("messages.invalid-amount"));
            return;
        }

        if (sender instanceof Player player && plugin.isEconomyEnabled()) {
            Economy economy = plugin.getEconomy();
            if (!economy.has(player, price)) {
                String noMoneyMsg = Objects.requireNonNull(plugin.getConfig().getString("messages.not-enough-money"))
                        .replace("{price}", String.valueOf(price));
                player.sendMessage(noMoneyMsg);
                plugin.getCooldownManager().removeCooldown(player.getUniqueId());
                return;
            }
            economy.withdrawPlayer(player, price);
        }


        plugin.getBountyManager().hunterAddBounty(target.getUniqueId(), price);

        String amountStr = String.valueOf(price);
        sender.sendMessage(Objects.requireNonNull(config.getString("messages.successfully-order")).replace("{target}",
                target.getName()).replace("{price}", amountStr));
        Bukkit.broadcastMessage(Objects.requireNonNull(config.getString("messages.bounty-broadcast")).replace("{target}",
                target.getName()).replace("{price}", amountStr).replace("{player}", sender.getName()));

    }

    @Override
    public List<String> onTabComplete(CommandSender sender, String[] args) {
        if (args.length == 1) {
            List<String> playerNames = new ArrayList<>();
            for (Player player : Bukkit.getOnlinePlayers()) {
                playerNames.add(player.getName());
            }

            return StringUtil.copyPartialMatches(args[0], playerNames, new ArrayList<>());
        }
        return Collections.emptyList();
    }

}
