package main.bountyHunter.manager;

import main.bountyHunter.BountyHunter;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class BountyManager {

    private final BountyHunter plugin;
    private final Map<UUID, Integer> activeBounties = new HashMap<>();

    public BountyManager(BountyHunter plugin) {
        this.plugin = plugin;
    }

    public void setBounties(Map<UUID, Integer> loadedData) {
        this.activeBounties.clear();
        this.activeBounties.putAll(loadedData);
    }

    public void hunterAddBounty(UUID uuid, int price) {
        activeBounties.put(uuid, price);
        plugin.getDatabaseManager().saveBountyAsync(uuid, price);

    }

    public int getBounty(UUID uuid) {
        return activeBounties.getOrDefault(uuid, 0);
    }

    public boolean isBounty(UUID uuid) {
        return activeBounties.containsKey(uuid);
    }

    public void removeBounty(UUID uuid) {
        activeBounties.remove(uuid);
        plugin.getDatabaseManager().removeBountyAsync(uuid);
    }

}
