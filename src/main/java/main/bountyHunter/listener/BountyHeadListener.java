package main.bountyHunter.listener;


import main.bountyHunter.BountyHunter;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

public class BountyHeadListener implements Listener {

    private final BountyHunter plugin;
    private final NamespacedKey bountyKey;

    public BountyHeadListener(BountyHunter plugin) {
        this.plugin = plugin;
        this.bountyKey = new NamespacedKey(plugin, "b-value");
    }

    @EventHandler
    public void onBlockPlace(BlockPlaceEvent event) {
        ItemStack itemStack = event.getItemInHand();
        if (itemStack.getType() != Material.PLAYER_HEAD) {
            return;
        }
        ItemMeta itemMeta = itemStack.getItemMeta();
        if (itemMeta == null) {
            return;
        }
        if (itemMeta.getPersistentDataContainer().has(bountyKey, PersistentDataType.INTEGER)) {
            Player player = event.getPlayer();
            FileConfiguration config = plugin.getConfig();

            event.setCancelled(true);
            player.sendMessage(config.getString("messages.cannot-place-bounty-head"));
        }
    }
}
