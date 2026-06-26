package main.bountyHunter.listener;

import main.bountyHunter.BountyHunter;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class BountyDeathListener implements Listener {

    private final BountyHunter plugin;
    private final NamespacedKey bountyKey;


    public BountyDeathListener(BountyHunter plugin) {
        this.plugin = plugin;
        this.bountyKey = new NamespacedKey(plugin, "b-value");
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        FileConfiguration config = plugin.getConfig();

        Player victim = event.getEntity();
        Player killer = victim.getKiller();

        int bountyAmount = plugin.getBountyManager().getBounty(victim.getUniqueId());
        if (bountyAmount <= 0)
            return;

        if (killer == null)
            return;

        if (killer.getUniqueId().equals(victim.getUniqueId()))
            return;

        plugin.getBountyManager().removeBounty(victim.getUniqueId());

        ItemStack victimHead = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta skullMeta = (SkullMeta) victimHead.getItemMeta();

        if (skullMeta != null) {
            skullMeta.setOwningPlayer(victim);
            skullMeta.setDisplayName("§6Голова жертвы заказа §c" + victim.getName());
            List<String> lore = new ArrayList<>();
            lore.add("§7Цена этой головы: §a" + bountyAmount + "$");
            lore.add("§7Убийца: §c" + killer.getName());
            skullMeta.setLore(lore);
            skullMeta.getPersistentDataContainer().set(bountyKey, PersistentDataType.INTEGER, bountyAmount);

            victimHead.setItemMeta(skullMeta);
        }
        if (!killer.getInventory().addItem(victimHead).isEmpty()) {
            killer.getWorld().dropItemNaturally(killer.getLocation(), victimHead);
        }

        event.setDeathMessage(Objects.requireNonNull(config.getString("messages.death-broadcast")).replace("{killer}", killer.getName())
                .replace("{victim}", victim.getName()));
    }
}
