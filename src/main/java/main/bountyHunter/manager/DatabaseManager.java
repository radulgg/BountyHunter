package main.bountyHunter.manager;

import main.bountyHunter.BountyHunter;
import org.bukkit.Bukkit;

import java.sql.*;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Простая реализация управления БД на JDBC для небольших тестовых плагинов.
 * Для высоконагруженных серверов с параллельными запросами использую HikariCP и CompletableFuture.
 */

public class DatabaseManager {

    private final BountyHunter plugin;
    private Connection connection;
    private String host, database, username, password;
    private int port;

    public DatabaseManager(BountyHunter plugin) {
        this.plugin = plugin;
        loadCredentials();
        if (connect(true)) {
            createTable();
        }
    }

    private void loadCredentials() {
        this.host = plugin.getConfig().getString("database.host");
        this.port = plugin.getConfig().getInt("database.port");
        this.database = plugin.getConfig().getString("database.database");
        this.username = plugin.getConfig().getString("database.username");
        this.password = plugin.getConfig().getString("database.password");
    }

    private synchronized boolean connect(boolean isInitialCall) {
        if ("password".equals(password)) {
            plugin.getLogger().warning("=====================================================");
            plugin.getLogger().warning("Плагин запущен впервые!");
            plugin.getLogger().warning("Пожалуйста, настройте подключение к MySQL");
            plugin.getLogger().warning("в файле plugins/BountyHunter/config.yml");
            plugin.getLogger().warning("=====================================================");
            if (isInitialCall) {
                plugin.getServer().getPluginManager().disablePlugin(plugin);
            }
            return false;
        }

        try {
            if (connection != null && !connection.isClosed()) {
                return true;
            }

            String url = "jdbc:mysql://" + host + ":" + port + "/" + database +
                    "?useSSL=false&autoReconnect=true&createDatabaseIfNotExist=true";
            this.connection = DriverManager.getConnection(url, username, password);
            plugin.getLogger().info("Успешное подключение к базе данных MySQL!");
            return true;
        } catch (SQLException e) {
            plugin.getLogger().severe("Не удалось подключиться к MySQL! Проверьте настройки в config.yml");
            plugin.getLogger().severe("Причина: " + e.getMessage());
            if (isInitialCall) {
                plugin.getServer().getPluginManager().disablePlugin(plugin);
            }
            return false;
        }
    }

    public synchronized boolean isConnected() {
        try {
            return connection != null && !connection.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }

    public synchronized void disconnect() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                plugin.getLogger().info("Соединение с MySQL закрыто!");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void createTable() {
        String sql = "CREATE TABLE IF NOT EXISTS bh_bounties (" +
                "target_uuid VARCHAR(36) PRIMARY KEY, " +
                "price INT NOT NULL" +
                ");";
        try (Statement statement = connection.createStatement()) {
            statement.execute(sql);
        } catch (SQLException e) {
            plugin.getLogger().severe("Ошибка при создании таблицы в БД!");
            throw new RuntimeException(e);
        }
    }

    public synchronized Map<UUID, Integer> loadBounties() {
        Map<UUID, Integer> loadedBounties = new HashMap<>();
        if (!isConnected()) return loadedBounties;

        String sql = "SELECT * FROM bh_bounties;";
        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                UUID uuid = UUID.fromString(rs.getString("target_uuid"));
                int price = rs.getInt("price");
                loadedBounties.put(uuid, price);
            }
        } catch (SQLException e) {
            plugin.getLogger().severe("Ошибка при загрузке заказов из БД!");
            e.printStackTrace();
        }
        return loadedBounties;
    }

    public void saveBountyAsync(UUID targetUUID, int amount) {
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            synchronized (this) {
                if (!connect(false)) return;
                String sql = "INSERT INTO bh_bounties (target_uuid, price) VALUES (?, ?) " +
                        "ON DUPLICATE KEY UPDATE price = ?;";
                try (PreparedStatement ps = connection.prepareStatement(sql)) {
                    ps.setString(1, targetUUID.toString());
                    ps.setInt(2, amount);
                    ps.setInt(3, amount);
                    ps.executeUpdate();
                } catch (SQLException e) {
                    plugin.getLogger().severe("Ошибка асинхронного сохранения заказа!");
                    e.printStackTrace();
                }
            }
        });
    }

    public void removeBountyAsync(UUID targetUUID) {
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            synchronized (this) {
                if (!connect(false)) return;
                String sql = "DELETE FROM bh_bounties WHERE target_uuid = ?;";
                try (PreparedStatement ps = connection.prepareStatement(sql)) {
                    ps.setString(1, targetUUID.toString());
                    ps.executeUpdate();
                } catch (SQLException e) {
                    plugin.getLogger().severe("Ошибка асинхронного удаления заказа!");
                    e.printStackTrace();
                }
            }
        });
    }
}
