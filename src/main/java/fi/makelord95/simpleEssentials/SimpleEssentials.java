package fi.makelord95.simpleEssentials;

import fi.makelord95.simpleEssentials.command.home.DelHomeCommand;
import fi.makelord95.simpleEssentials.command.home.HomeCommand;
import fi.makelord95.simpleEssentials.command.home.HomesCommand;
import fi.makelord95.simpleEssentials.command.home.SetHomeCommand;
import fi.makelord95.simpleEssentials.database.DatabaseManager;
import fi.makelord95.simpleEssentials.database.HomeRepository;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.TabCompleter;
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

        registerCommand("sethome", new SetHomeCommand(homeRepository, this));
        registerCommand("home", new HomeCommand(homeRepository, this));
        registerCommand("homes", new HomesCommand(homeRepository, this));
        registerCommand("delhome", new DelHomeCommand(homeRepository, this));
//        registerCommand("tpa", new TpaCommand(this));
//        registerCommand("tphere", new TpHereCommand(this));
//        registerCommand("tpaccept", new TpAcceptCommand(this));
//        registerCommand("tpdeny", new TpDenyCommand(this));
    }

    @Override
    public void onDisable() {
        getLogger().info("SimpleEssentials disabled.");
    }

    public DatabaseManager getDatabaseManager() {
        return databaseManager;
    }

    private void registerCommand(String name, CommandExecutor executor) {
        var command = Objects.requireNonNull(getCommand(name));

        command.setExecutor(executor);

        if (executor instanceof TabCompleter tabCompleter) {
            command.setTabCompleter(tabCompleter);
        }
    }
}
