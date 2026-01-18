package fi.makelord95.simpleEssentials.command;

import fi.makelord95.simpleEssentials.SimpleEssentials;
import fi.makelord95.simpleEssentials.database.HomeRepository;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.sql.SQLException;

public class SetHomeCommand implements CommandExecutor {
    private final HomeRepository repository;
    private final SimpleEssentials plugin;

    public SetHomeCommand(HomeRepository repository, SimpleEssentials plugin) {
        this.repository = repository;
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String s, @NotNull String @NotNull [] strings) {
        // Check if commandSender is Player or not
        if (!(commandSender instanceof Player player)) {
            commandSender.sendMessage("Only players can use this command.");
            return true;
        }

        // Check if the command has the correct amount of arguments
        if (strings.length != 1) {
            commandSender.sendMessage("Usage: /sethome <home_name>");
            return true;
        }

        // Check the dimension the player is trying to set their home in
        if (player.getWorld().getEnvironment() != World.Environment.NORMAL) {
            commandSender.sendMessage("You can only set homes in the Overworld.");
            return true;
        }

        // Check if the player already has set max amount of homes
        try {
            if (repository.getHomes(player.getUniqueId().toString()).size() >= plugin.getConfig().getInt("max-homes")) {
                commandSender.sendMessage("You have reached the maximum number of homes.");
                return true;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return false;
    }
}
