package fi.makelord95.simpleEssentials;

import fi.makelord95.simpleEssentials.command.HomeCommand;
import fi.makelord95.simpleEssentials.command.HomesCommand;
import fi.makelord95.simpleEssentials.command.SetHomeCommand;
import fi.makelord95.simpleEssentials.command.TabCompleter;
import fi.makelord95.simpleEssentials.database.DatabaseManager;
import fi.makelord95.simpleEssentials.database.HomeRepository;
import org.bukkit.command.CommandExecutor;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.sql.SQLException;
import java.util.Objects;

public class SimpleEssentials extends JavaPlugin {

    private DatabaseManager databaseManager;

    @Override
    public void onEnable() {
        getLogger().info("SimpleEssentials enabled.");

        // Ensures folder + config.yml exist
        saveDefaultConfig();

        try {
            File databaseFile = new File(getDataFolder(), "homes.db");
            databaseManager = new DatabaseManager(databaseFile.getAbsolutePath());
        } catch (SQLException e) {
            getLogger().severe("Database initialization failed.");
            getLogger().severe("Reason: " + e.getMessage());
            getServer().getPluginManager().disablePlugin(this);
        }

        HomeRepository homeRepository = new HomeRepository(databaseManager);
        TabCompleter tabCompleter = new TabCompleter(homeRepository, this);

        registerCommand("sethome", new SetHomeCommand(homeRepository, this), null);
        registerCommand("home", new HomeCommand(homeRepository, this), tabCompleter);
        registerCommand("homes", new HomesCommand(homeRepository, this), tabCompleter);
//        registerCommand("delhome", new DelHomeCommand(homeRepository, this), tabCompleter);
//        registerCommand("tpa", new TpaCommand(this), null);
//        registerCommand("tphere", new TpHereCommand(this), null);
//        registerCommand("tpaccept", new TpAcceptCommand(this), null);
//        registerCommand("tpdeny", new TpDenyCommand(this), null);
    }

    @Override
    public void onDisable() {
        getLogger().info("SimpleEssentials disabled.");
    }

    public DatabaseManager getDatabaseManager() {
        return databaseManager;
    }

    private void registerCommand(String name, CommandExecutor executor, org.bukkit.command.TabCompleter tabCompleter) {
        var command = Objects.requireNonNull(getCommand(name));
        command.setExecutor(executor);
        if (tabCompleter != null) {
            command.setTabCompleter(tabCompleter);
        }
    }
}
