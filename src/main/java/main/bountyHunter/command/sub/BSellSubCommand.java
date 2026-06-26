package main.bountyHunter.command.sub;

import main.bountyHunter.BountyHunter;
import main.bountyHunter.command.AbstractSubCommand;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class BSellSubCommand extends AbstractSubCommand {

    private final NamespacedKey bountyKey;
    private final BountyHunter plugin;

    public BSellSubCommand(BountyHunter plugin) {
        this.bountyKey = new NamespacedKey(plugin, "b-value");
        this.plugin = plugin;
    }

    @Override
    public String getName() {
        return "sell";
    }

    @Override
    public String getDescription() {
        return "Продать голову заказанного игрока";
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

        if (!(sender instanceof Player player)) {
            sender.sendMessage(config.getString("messages.only-players"));
            return;
        }

        ItemStack item = player.getInventory().getItemInMainHand();
        if (item.getType() != Material.PLAYER_HEAD ) {
            player.sendMessage(config.getString("messages.error-item-not-head"));
            plugin.getCooldownManager().removeCooldown(player.getUniqueId());
            return;
        }

        ItemMeta meta = item.getItemMeta();
        if (meta == null || !meta.getPersistentDataContainer().has(bountyKey, PersistentDataType.INTEGER)) {
            player.sendMessage(config.getString("messages.error-fake-head"));
            plugin.getCooldownManager().removeCooldown(player.getUniqueId());
            return;
        }

        int reward = meta.getPersistentDataContainer().getOrDefault(bountyKey, PersistentDataType.INTEGER, 0);
        item.setAmount(item.getAmount() - 1);

        if (plugin.isEconomyEnabled()) {
            Economy economy = plugin.getEconomy();
            economy.depositPlayer(player, reward);
            String claimedMessage = Objects.requireNonNull(config.getString("messages.bounty-claimed"))
                    .replace("{price}", economy.format(reward));
            player.sendMessage(claimedMessage);
        }

        List<String> bonusCommands = config.getStringList("reward-actions.commands");
        CommandSender console = Bukkit.getConsoleSender();
        for (String cmd : bonusCommands) {
            String rcmd = cmd.replace("{player}", player.getName());
            Bukkit.dispatchCommand(console, rcmd);
        }
        List<String> rewardMessages = config.getStringList("reward-actions.messages");
        for (String msg : rewardMessages) {
            player.sendMessage(msg.replace("{player}", player.getName()));
        }
    }
}
