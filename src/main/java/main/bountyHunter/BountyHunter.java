package main.bountyHunter;

import main.bountyHunter.command.BountyCommand;
import main.bountyHunter.listener.BountyDeathListener;
import main.bountyHunter.listener.BountyHeadListener;
import main.bountyHunter.manager.BountyManager;
import main.bountyHunter.manager.CooldownManager;
import main.bountyHunter.manager.DatabaseManager;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public final class BountyHunter extends JavaPlugin {

    private BountyManager bountyManager;
    private CooldownManager cooldownManager;
    private DatabaseManager databaseManager;
    private Economy economy = null;


    @Override
    public void onEnable() {
        saveDefaultConfig();

        this.databaseManager = new DatabaseManager(this);

        if (!databaseManager.isConnected()) {
            return;
        }

        this.bountyManager = new BountyManager(this);
        Map<UUID, Integer> loadedBounties = databaseManager.loadBounties();
        this.bountyManager.setBounties(loadedBounties);
        this.cooldownManager = new CooldownManager(this);

        if (getConfig().getBoolean("economy.use-vault") && getServer().getPluginManager().getPlugin("Vault") != null) {
            setupEconomy();
        }

        Objects.requireNonNull(getCommand("bounty")).setExecutor(new BountyCommand(this));
        Objects.requireNonNull(getCommand("bounty")).setTabCompleter(new BountyCommand(this));
        getServer().getPluginManager().registerEvents(new BountyDeathListener(this), this);
        getServer().getPluginManager().registerEvents(new BountyHeadListener(this), this);

        getLogger().info("BountyHunter v1.0 был успешно запущен!");
    }

    @Override
    public void onDisable() {
        if (databaseManager != null) {
            databaseManager.disconnect();
        }
        getLogger().info("BountyHunter успешно выключен!");
    }

    private void setupEconomy() {
        getLogger().info("Пытаюсь подключиться к Vault...");
        RegisteredServiceProvider<Economy> rsp = getServer().getServicesManager().getRegistration(Economy.class);
        if (rsp != null) {
            this.economy = rsp.getProvider();
            getLogger().info("Подключение к Vault было успешно завершено!");
        }
    }

    public BountyManager getBountyManager() {
        return bountyManager;
    }

    public CooldownManager getCooldownManager() {
        return cooldownManager;
    }

    public Economy getEconomy() {
        return economy;
    }

    public boolean isEconomyEnabled() {
        return economy != null;
    }

    public DatabaseManager getDatabaseManager() {
        return databaseManager;
    }
}
