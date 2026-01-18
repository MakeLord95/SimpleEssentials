package fi.makelord95.simpleEssentials;

import fi.makelord95.simpleEssentials.database.DatabaseManager;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.sql.SQLException;

public final class SimpleEssentials extends JavaPlugin {

    private DatabaseManager databaseManager;

    @Override
    public void onEnable() {
        getLogger().info("Beep boop. SimpleEssentials has been enabled!");

        File pluginFolder = getDataFolder();
        this.saveDefaultConfig();

        if (!pluginFolder.exists()) {
            if (!pluginFolder.mkdirs()) {
                getLogger().severe("Failed to create plugin data folder!");
                getServer().getPluginManager().disablePlugin(this);
            }
        }

        try {
            databaseManager = new DatabaseManager(getDataFolder() + "/homes.db");
        } catch (SQLException e) {
            getLogger().severe("Failed to initialize database manager!");
            getLogger().severe("Details: " + e.getMessage());
            getServer().getPluginManager().disablePlugin(this);
        }

    }

    @Override
    public void onDisable() {
        getLogger().info("SimpleEssentials has been disabled!");

        if (databaseManager != null) {
            try {
                databaseManager.close();
            } catch (SQLException e) {
                getLogger().severe("Failed to close database connection!");
                getLogger().severe("Details: " + e.getMessage());
            }
        }
    }
}
