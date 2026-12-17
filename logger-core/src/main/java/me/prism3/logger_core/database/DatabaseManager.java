package me.prism3.logger_core.database;

import me.prism3.logger_core.database.providers.DatabaseProvider;
import me.prism3.logger_core.database.providers.MySQLDatabaseProvider;
import me.prism3.logger_core.database.providers.SQLiteDatabaseProvider;
import me.prism3.logger_core.platform.LoggerPlatform;
import me.prism3.logger_core.utils.Log;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class DatabaseManager {

    private final LoggerPlatform platform;
    private final DatabaseConfig config;
    private DatabaseProvider provider;
    
    private final BlockingQueue<Runnable> taskQueue = new LinkedBlockingQueue<>();
    private final ThreadLocal<Connection> currentTransaction = new ThreadLocal<>();
    private volatile boolean isShutdown = false;
    private Thread workerThread;

    // Table definitions
    private final Map<String, String> tables;

    public DatabaseManager(LoggerPlatform platform, DatabaseConfig config) {
        this.platform = platform;
        this.config = config;
        
        boolean isSqlite = "sqlite".equalsIgnoreCase(config.type);
        String autoInc = isSqlite ? "id INTEGER PRIMARY KEY AUTOINCREMENT" : "id INT AUTO_INCREMENT PRIMARY KEY";
        String dateType = isSqlite ? "TIMESTAMP DEFAULT CURRENT_TIMESTAMP" : "DATETIME DEFAULT CURRENT_TIMESTAMP";

        // Initialize Schema definitions
        Map<String, String> tempTables = new HashMap<>();
        // Player Tables
        tempTables.put("player_chat", getPlayerSideFields() + "message TEXT, is_staff TINYINT(1)");
        tempTables.put("player_command", getPlayerSideFields() + "command TEXT, is_staff TINYINT(1)");
        tempTables.put("player_block_break", getPlayerSideFields() + "block VARCHAR(100), block_x INT, block_y INT, block_z INT, is_staff TINYINT(1)");
        tempTables.put("player_block_place", getPlayerSideFields() + "block VARCHAR(100), block_x INT, block_y INT, block_z INT, is_staff TINYINT(1)");
        tempTables.put("player_death", getPlayerSideFields() + "level INT, inventory TEXT, armor TEXT, killer VARCHAR(100), killer_weapon VARCHAR(100), death_cause VARCHAR(100), is_staff TINYINT(1)");
        tempTables.put("player_join", getPlayerSideFields() + "ip_address VARCHAR(100), is_staff TINYINT(1)");
        tempTables.put("player_leave", getPlayerSideFields() + "is_staff TINYINT(1)");
        tempTables.put("player_kick", getPlayerSideFields() + "reason TEXT, is_staff TINYINT(1)");
        tempTables.put("player_server_switch", getPlayerSideFields() + "from_server VARCHAR(50), to_server VARCHAR(50), is_staff TINYINT(1)");
        tempTables.put("player_teleport", getPlayerSideFields() + "to_x INT, to_y INT, to_z INT, cause VARCHAR(100), is_staff TINYINT(1)");
        tempTables.put("player_level", getPlayerSideFields() + "is_staff TINYINT(1)");
        tempTables.put("player_gamemode", getPlayerSideFields() + "is_staff TINYINT(1)");
        tempTables.put("player_anvil", getPlayerSideFields() + "item_type VARCHAR(100), action VARCHAR(100), old_name VARCHAR(100), new_name VARCHAR(100), anvil_x INT, anvil_y INT, anvil_z INT, is_staff TINYINT(1)");
        tempTables.put("player_item_craft", getPlayerSideFields() + "item_type VARCHAR(100), item_amount INT, is_staff TINYINT(1)");
        tempTables.put("player_item_pickup", getPlayerSideFields() + "item_type VARCHAR(100), item_amount INT, enchants TEXT, is_staff TINYINT(1)");
        tempTables.put("player_item_drop", getPlayerSideFields() + "item_type VARCHAR(100), item_amount INT, enchants TEXT, is_staff TINYINT(1)");
        tempTables.put("player_item_enchant", getPlayerSideFields() + "item VARCHAR(100), enchantments TEXT, level_cost INT, enchanting_table_x INT, enchanting_table_y INT, enchanting_table_z INT, is_staff TINYINT(1)");
        tempTables.put("player_container_interaction", getPlayerSideFields() + "container_type VARCHAR(100), container_x INT, container_y INT, container_z INT, added_items TEXT, removed_items TEXT, original_content TEXT, modified_content TEXT, is_staff TINYINT(1)");
        tempTables.put("player_furnace_interaction", getPlayerSideFields() + "item_type VARCHAR(100), amount INT, furnace_x INT, furnace_y INT, furnace_z INT, is_staff TINYINT(1)");
        tempTables.put("player_advancement_unlock", getPlayerSideFields() + "advancement VARCHAR(255), is_staff TINYINT(1)");
        tempTables.put("player_book_interaction", getPlayerSideFields() + "book_title VARCHAR(255), author VARCHAR(100), page_count INT, first_page_snippet TEXT, is_staff TINYINT(1)");
        tempTables.put("player_bucket_empty", getPlayerSideFields() + "bucket_type VARCHAR(100), bucket_x INT, bucket_y INT, bucket_z INT, is_staff TINYINT(1)");
        tempTables.put("player_bucket_fill", getPlayerSideFields() + "bucket_type VARCHAR(100), bucket_x INT, bucket_y INT, bucket_z INT, is_staff TINYINT(1)");
        tempTables.put("player_prime_tnt", getPlayerSideFields() + "tnt_location_x INT, tnt_location_y INT, tnt_location_z INT, is_staff TINYINT(1)");
        tempTables.put("player_registration", getPlayerSideFields() + "is_staff TINYINT(1)");
        tempTables.put("player_sign_interaction", getPlayerSideFields() + "sign_x INT, sign_y INT, sign_z INT, sign_text TEXT, is_staff TINYINT(1)");
        tempTables.put("player_spawn_egg", getPlayerSideFields() + "mob_type VARCHAR(100), mob_x INT, mob_y INT, mob_z INT, is_staff TINYINT(1)");
        tempTables.put("player_portal_creation", getPlayerSideFields() + "is_staff TINYINT(1)");
        tempTables.put("player_totem_of_undying", getPlayerSideFields() + "is_staff TINYINT(1)");
        tempTables.put("player_wood_strip", getPlayerSideFields() + "block_before VARCHAR(100), block_after VARCHAR(100), used_tool VARCHAR(100), block_x INT, block_y INT, block_z INT, is_staff TINYINT(1)");
        tempTables.put("player_entity_death", getPlayerSideFields() + "entity_type VARCHAR(100), entity_x INT, entity_y INT, entity_z INT, is_staff TINYINT(1)");
        tempTables.put("player_lever_interaction", getPlayerSideFields() + "lever_x INT, lever_y INT, lever_z INT, lever_state VARCHAR(20), is_staff TINYINT(1)");
        tempTables.put("player_crafter_craft", getPlayerSideFields() + "item VARCHAR(100), is_staff TINYINT(1)");
        tempTables.put("player_sculk_shrieker", getPlayerSideFields() + "level INT, is_staff TINYINT(1)");
        tempTables.put("player_mace_smash", getPlayerSideFields() + "victim VARCHAR(100), fall_distance DOUBLE, damage DOUBLE, is_staff TINYINT(1)");
        tempTables.put("player_vault_unlock", getPlayerSideFields() + "vault_x INT, vault_y INT, vault_z INT, items TEXT, is_staff TINYINT(1)");
        tempTables.put("player_end_crystal", getPlayerSideFields() + "action VARCHAR(50), explosive_type VARCHAR(50), crystal_x INT, crystal_y INT, crystal_z INT, is_staff TINYINT(1)");
        tempTables.put("player_potion", getPlayerSideFields() + "action VARCHAR(50), potion_type VARCHAR(150), affected_count INT, potion_x INT, potion_y INT, potion_z INT, is_staff TINYINT(1)");
        tempTables.put("player_fish", getPlayerSideFields() + "action VARCHAR(50), caught_type VARCHAR(100), caught_item VARCHAR(255), fish_x INT, fish_y INT, fish_z INT, is_staff TINYINT(1)");
        tempTables.put("player_spear_lunge", getPlayerSideFields() + "action VARCHAR(50), spear_item VARCHAR(100), victim VARCHAR(100), lunge_power INT, damage DOUBLE, is_staff TINYINT(1)");
        tempTables.put("player_raid_trigger", getPlayerSideFields() + "bad_omen_level INT, total_waves INT, raid_x INT, raid_y INT, raid_z INT, is_staff TINYINT(1)");
        tempTables.put("player_villager_trade", getPlayerSideFields() + "villager_profession VARCHAR(100), villager_level INT, cost_1 VARCHAR(100), cost_2 VARCHAR(100), result VARCHAR(100), is_staff TINYINT(1)");
        tempTables.put("player_piglin_barter", getPlayerSideFields() + "input VARCHAR(100), output VARCHAR(100), is_staff TINYINT(1)");
        tempTables.put("player_respawn_anchor", getPlayerSideFields() + "action VARCHAR(50), charges INT, is_staff TINYINT(1)");
        tempTables.put("player_horse_interaction", getPlayerSideFields() + "action VARCHAR(50), horse_type VARCHAR(50), horse_uuid VARCHAR(36), horse_name VARCHAR(100), horse_owner_uuid VARCHAR(36), horse_owner_name VARCHAR(100), is_tamed TINYINT(1), has_saddle TINYINT(1), armor_type VARCHAR(100), details TEXT, is_staff TINYINT(1)");
        tempTables.put("player_creative_item", getPlayerSideFields() + "item_type VARCHAR(100), amount INT, has_nbt TINYINT(1), nbt_data TEXT, is_staff TINYINT(1)");
        
        // Server Tables
        tempTables.put("server_start", getCommonFields());
        tempTables.put("server_stop", getCommonFields());
        tempTables.put("server_whitelist", getCommonFields() + ", executor VARCHAR(100), action VARCHAR(20), target_player VARCHAR(100)");
        tempTables.put("server_console_command", getCommonFields() + ", command TEXT");
        tempTables.put("server_manual_log", getCommonFields() + ", log TEXT");
        tempTables.put("server_command_block", getCommonFields() + ", command TEXT");
        tempTables.put("server_rcon_command", getCommonFields() + ", command TEXT, sender VARCHAR(100)");
        tempTables.put("server_tps", getCommonFields() + ", tps DOUBLE");
        tempTables.put("server_ram", getCommonFields() + ", total_ram BIGINT, used_ram BIGINT, free_ram BIGINT");
        tempTables.put("server_player_count", getCommonFields());
        
        // Proxy Tables (Unified Bungee & Velocity)
        tempTables.put("player_events", autoInc + ", server_name VARCHAR(100), player_name VARCHAR(100), event_type VARCHAR(50), message TEXT, date " + dateType);
        tempTables.put("server_events", autoInc + ", server_name VARCHAR(100), event_type VARCHAR(50), message TEXT, date " + dateType);
        
        // Server & Addon Status Table
        tempTables.put("server_status", "server_name VARCHAR(100) PRIMARY KEY, plugin_version VARCHAR(20), discord_addon TINYINT(1) DEFAULT 0, last_seen " + dateType);
        
        this.tables = Collections.unmodifiableMap(tempTables);
    }
    
    public void initialize() {
        if (!config.enabled) return;

        try {
            this.provider = createProvider();
            this.provider.initialize();
            try (Connection conn = this.provider.getConnection()) {
                SchemaMigrator.migrate(conn, this.config, this.tables);
            }
            this.createTables();
            this.startWorker();
            this.purgeOldLogs();
            Log.info("Database initialized successfully (" + config.type.toUpperCase() + ").");
        } catch (Exception e) {
            Log.severe("Failed to initialize database: " + e.getMessage(), e);
            this.isShutdown = true;
        }
    }

    private DatabaseProvider createProvider() {
        String type = config.type.toLowerCase();
        switch (type) {
            case "sqlite":
                return new SQLiteDatabaseProvider(platform.getDataFolder());
            case "mysql":
            case "mariadb":
                return new MySQLDatabaseProvider(config);
            default:
                throw new IllegalArgumentException("Unsupported database type: " + type);
        }
    }

    private void createTables() {
        try (Connection conn = provider.getConnection();
             Statement stmt = conn.createStatement()) {
            
            for (Map.Entry<String, String> entry : tables.entrySet()) {
                String sql = "CREATE TABLE IF NOT EXISTS " + config.tablePrefix + entry.getKey() + " (" + entry.getValue() + ");";
                stmt.executeUpdate(sql);
            }
        } catch (SQLException e) {
            Log.severe("Failed to create tables", e);
        }
    }

    private String getCommonFields() {
        boolean isSqlite = "sqlite".equalsIgnoreCase(config.type);
        if (isSqlite) {
            return "id INTEGER PRIMARY KEY AUTOINCREMENT, date TIMESTAMP DEFAULT CURRENT_TIMESTAMP, server_name VARCHAR(100)";
        } else {
            return "id INTEGER PRIMARY KEY AUTO_INCREMENT, date DATETIME DEFAULT CURRENT_TIMESTAMP, server_name VARCHAR(100)";
        }
    }

    private String getPlayerSideFields() {
        return getCommonFields() + ", player_uuid VARCHAR(36), player_name VARCHAR(100), world_name VARCHAR(100), " +
               "location_x INT, location_y INT, location_z INT, ";
    }

    public void submit(Runnable job) {
        if (isShutdown || !config.enabled) return;
        taskQueue.offer(job);
    }
    
    public Connection getConnection() throws SQLException {
        Connection tx = currentTransaction.get();
        if (tx != null) {
             return (Connection) java.lang.reflect.Proxy.newProxyInstance(
                    DatabaseManager.class.getClassLoader(),
                    new Class<?>[]{Connection.class},
                    (proxy, method, args) -> {
                        if (method.getName().equals("close")) return null;
                        return method.invoke(tx, args);
                    });
        }
        return provider.getConnection();
    }

    private void startWorker() {
        workerThread = new Thread(() -> {
            while (!Thread.currentThread().isInterrupted()) {
                try {
                    Runnable first = taskQueue.take();
                    List<Runnable> batch = new ArrayList<>();
                    batch.add(first);
                    taskQueue.drainTo(batch, 99);

                    try (Connection conn = provider.getConnection()) {
                        conn.setAutoCommit(false);
                        currentTransaction.set(conn);
                        for (Runnable task : batch) {
                            try {
                                task.run();
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        }
                        conn.commit();
                    } catch (SQLException e) {
                        e.printStackTrace();
                    } finally {
                        currentTransaction.remove();
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }, "LoggerCore-DB-Worker");
        workerThread.setDaemon(true);
        workerThread.start();
    }

    public void purgeOldLogs() {
        if (!config.enabled || config.dataDeletion <= 0) return;
        submit(() -> {
            boolean isSqlite = "sqlite".equalsIgnoreCase(config.type);
            String sql;
            if (isSqlite) {
                sql = "DELETE FROM %s WHERE date < datetime('now', '-%d days')";
            } else {
                sql = "DELETE FROM %s WHERE date < DATE_SUB(NOW(), INTERVAL %d DAY)";
            }
            try (Connection conn = getConnection();
                 Statement stmt = conn.createStatement()) {
                for (String table : tables.keySet()) {
                    String fullTableName = config.tablePrefix + table;
                    try {
                        stmt.executeUpdate(String.format(sql, fullTableName, config.dataDeletion));
                    } catch (SQLException ignored) {}
                }
            } catch (SQLException e) {
                Log.severe("Failed to purge old logs from database: " + e.getMessage());
            }
        });
    }


    public void updateServerStatus(String serverName, String pluginVersion, boolean discordAddon) {
        if (!config.enabled || isShutdown) return;
        submit(() -> {
            try (Connection conn = getConnection()) {
                String tableName = config.tablePrefix + "server_status";
                boolean isSqlite = "sqlite".equalsIgnoreCase(config.type);
                String sql;
                if (isSqlite) {
                    sql = "INSERT INTO " + tableName + " (server_name, plugin_version, discord_addon, last_seen) " +
                          "VALUES (?, ?, ?, CURRENT_TIMESTAMP) " +
                          "ON CONFLICT(server_name) DO UPDATE SET " +
                          "plugin_version = excluded.plugin_version, " +
                          "discord_addon = excluded.discord_addon, " +
                          "last_seen = CURRENT_TIMESTAMP";
                } else {
                    sql = "INSERT INTO " + tableName + " (server_name, plugin_version, discord_addon, last_seen) " +
                          "VALUES (?, ?, ?, NOW()) " +
                          "ON DUPLICATE KEY UPDATE " +
                          "plugin_version = VALUES(plugin_version), " +
                          "discord_addon = VALUES(discord_addon), " +
                          "last_seen = NOW()";
                }
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, (serverName != null && !serverName.isEmpty()) ? serverName : "default");
                    ps.setString(2, (pluginVersion != null && !pluginVersion.isEmpty()) ? pluginVersion : "1.8.7");
                    ps.setInt(3, discordAddon ? 1 : 0);
                    ps.executeUpdate();
                }
            } catch (SQLException e) {
                if (platform.isDebug()) {
                    platform.debug("Failed to update server status: " + e.getMessage());
                }
            }
        });
    }

    public void markServerOffline(String serverName, String pluginVersion) {
        if (!config.enabled) return;
        try (Connection conn = provider != null ? provider.getConnection() : null) {
            if (conn == null) return;
            String tableName = config.tablePrefix + "server_status";
            boolean isSqlite = "sqlite".equalsIgnoreCase(config.type);
            String sql = isSqlite
                    ? "UPDATE " + tableName + " SET discord_addon = 0, last_seen = '2000-01-01 00:00:00' WHERE server_name = ?"
                    : "UPDATE " + tableName + " SET discord_addon = 0, last_seen = DATE_SUB(NOW(), INTERVAL 1 DAY) WHERE server_name = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, (serverName != null && !serverName.isEmpty()) ? serverName : "default");
                ps.executeUpdate();
            }
        } catch (Exception ignored) {}
    }

    public void shutdown() {
        isShutdown = true;
        if (workerThread != null) {
            workerThread.interrupt();
            try {
                workerThread.join(1000);
            } catch (InterruptedException ignored) {}
        }
        // Drain and flush pending tasks before closing database provider
        List<Runnable> remaining = new ArrayList<>();
        taskQueue.drainTo(remaining);
        if (!remaining.isEmpty() && provider != null) {
            try (Connection conn = provider.getConnection()) {
                conn.setAutoCommit(false);
                currentTransaction.set(conn);
                for (Runnable task : remaining) {
                    try {
                        task.run();
                    } catch (Exception ignored) {}
                }
                conn.commit();
            } catch (Exception ignored) {
            } finally {
                currentTransaction.remove();
            }
        }
        if (provider != null) {
            try {
                provider.close();
            } catch (SQLException e) {
                // ignore
            }
        }
    }

    public boolean isEnabled() {
        return config.enabled && provider != null;
    }

    public DatabaseConfig getConfig() {
        return config;
    }

    public String getTablePrefix() {
        return config != null ? config.tablePrefix : "";
    }

    public String getTableName(String table) {
        return config.tablePrefix + table;
    }

    public java.util.Set<String> getPlayerTableNames() {
        return tables.keySet();
    }
}
