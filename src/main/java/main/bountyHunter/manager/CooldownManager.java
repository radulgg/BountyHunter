package main.bountyHunter.manager;

import main.bountyHunter.BountyHunter;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class CooldownManager {

    private final BountyHunter plugin;
    private final Map<UUID, Long> cooldowns = new HashMap<>();

    public CooldownManager(BountyHunter plugin) {
        this.plugin = plugin;
    }

    public boolean hasCooldown(UUID uuid) {
        if (!cooldowns.containsKey(uuid)) {
            return false;
        }
        long expireTime = cooldowns.get(uuid);
        return System.currentTimeMillis() < expireTime;
    }

    public double getRemainingTime(UUID uuid) {
        if (!cooldowns.containsKey(uuid)) {
            return 0.0;
        }
        long expireTime = cooldowns.get(uuid);
        long timeLeft = expireTime - System.currentTimeMillis();
        return Math.max(0.0, timeLeft / 1000.0);
    }

    public void setCooldown(UUID uuid) {
        int cooldownTimeInSeconds = plugin.getConfig().getInt("cooldown-seconds", 5);
        long expireTime = System.currentTimeMillis() + (cooldownTimeInSeconds * 1000L);
        cooldowns.put(uuid, expireTime);
    }

    public void removeCooldown(UUID uuid) {
        cooldowns.remove(uuid);
    }
}
