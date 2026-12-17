package me.prism3.logger;

import me.prism3.logger.events.server.StopListener;
import me.prism3.logger.managers.*;
import me.prism3.logger.utils.ASCIIArt;
import me.prism3.logger.utils.Data;
import me.prism3.logger.utils.FileLogger;
import me.prism3.logger.utils.Log;
import me.prism3.logger.utils.enums.LogType;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
public class Logger extends LoggerAPI {

    private Data data;
    private FileLogger fileLogger;
    private MessageManager messageManager;
    private LoggerManager loggerManager;

    private static Logger plugin;

    @Override
    public void onEnable() {
        plugin = this;
        Log.setup(getLogger());
        LoggerAPI.setInstance(this); // Set the singleton instance

        // Plugin startup logic
        this.saveDefaultConfig();
        this.data = new Data(this);
        if (!this.data.setup()) {
            getLogger().severe("Could not setup data management! Plugin disabled.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        // Load Version Adapter
        loadVersionAdapter();

        // Initialize file logger (always needed if file logging is enabled)
        this.fileLogger = new FileLogger(this);

        // Initialize MessageManager
        this.messageManager = new MessageManager(this);
        this.getCommand("logger").setExecutor(new CommandManager(this));

        // Initialize database manager only if logToDatabase is enabled
        if (this.data.getDatabaseSettings().enabled) {
            me.prism3.logger.utils.Data.DatabaseSettings db = this.data.getDatabaseSettings();
            me.prism3.logger_core.database.DatabaseConfig dbConfig = new me.prism3.logger_core.database.DatabaseConfig(
                    db.enabled, db.type, db.host, db.port, db.name, db.username, db.password, db.tablePrefix,
                    db.dataDeletion);
            setDatabaseManager(new me.prism3.logger_core.database.DatabaseManager(this, dbConfig));
            getDatabaseManager().initialize();

            String sName = this.data != null ? this.data.getServerName() : "default";
            String ver = getDescription() != null ? getDescription().getVersion() : "1.8.7";
            boolean hasDiscord = getDiscordManager() != null && getDiscordManager().isEnabled();
            getDatabaseManager().updateServerStatus(sName, ver, hasDiscord);

            me.prism3.logger.utils.SchedulerAdapter.runAsyncTimer(this, () -> {
                if (getDatabaseManager() != null) {
                    boolean discordActive = getDiscordManager() != null && getDiscordManager().isEnabled();
                    getDatabaseManager().updateServerStatus(sName, ver, discordActive);
                }
            }, 60L * 20L, 60L * 20L);
        }

        this.loggerManager = new LoggerManager(this);

        // Register events dynamically based on configuration
        EventManager.registerEvents(this);

        new ASCIIArt(this);

        getLogger().info("Logger has been enabled!");
    }

    private void loadVersionAdapter() {
        String bukkitVersion = getServer().getBukkitVersion();
        String serverVersion = getServer().getVersion();
        getLogger().info("Detected server version: " + bukkitVersion + " (" + serverVersion + ")");

        if (isSupportedVersion(bukkitVersion) || isSupportedVersion(serverVersion)) {
            try {
                Class<?> clazz = Class.forName("me.prism3.logger.v1_21.VersionAdapterImpl");
                me.prism3.logger.utils.VersionAdapter adapter = (me.prism3.logger.utils.VersionAdapter) clazz
                        .getDeclaredConstructor().newInstance();
                adapter.registerListeners(this);
                getLogger().info("Successfully loaded modern (1.21+ / 26.x+) version adapter.");
            } catch (Exception e) {
                getLogger().warning("Could not load version adapter: " + e.getMessage());
            }
        }
    }

    public static boolean isSupportedVersion(String version) {
        if (version == null) return false;
        if (version.contains("1.21") || version.contains("1.22") || version.contains("1.23")
                || version.contains("26.") || version.contains("27.")) {
            return true;
        }
        java.util.regex.Matcher matcher = java.util.regex.Pattern.compile("(\\d+)\\.(\\d+)").matcher(version);
        while (matcher.find()) {
            try {
                int major = Integer.parseInt(matcher.group(1));
                int minor = Integer.parseInt(matcher.group(2));
                if (major >= 26) return true;
                if (major > 1) return true;
                if (major == 1 && minor >= 21) return true;
            } catch (NumberFormatException ignored) {}
        }
        return false;
    }

    @Override
    public void onDisable() {
        if (this.data != null && this.data.isEnabled(LogType.SERVER_STOP)) {
            new StopListener(this);
        }
        getLogger().info("Logger has been disabled!");
        if (getDatabaseManager() != null) {
            String sName = this.data != null ? this.data.getServerName() : "default";
            String ver = getDescription() != null ? getDescription().getVersion() : "1.8.7";
            getDatabaseManager().markServerOffline(sName, ver);
            getDatabaseManager().shutdown();
        }
        if (this.loggerManager != null)
            this.loggerManager.shutdown();
        me.prism3.logger.utils.SchedulerAdapter.cancelAllTasks(this);
    }

    public static Player[] getOnlinePlayers() {
        return plugin.getServer().getOnlinePlayers().toArray(new Player[0]);
    }

    public static Logger getPlugin() {
        return plugin;
    }

    @Override
    public Data getData() {
        return this.data;
    }

    @Override
    public MessageManager getMessageManager() {
        return this.messageManager;
    }

    @Override
    public LoggerManager getLoggerManager() {
        return this.loggerManager;
    }

    @Override
    public FileLogger getFileLogger() {
        return this.fileLogger;
    }

    @Override
    public boolean isLogToFile() {
        return this.data.isLogToFile();
    }

}
