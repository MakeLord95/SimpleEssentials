package fi.makelord95.simpleEssentials.command;

import fi.makelord95.simpleEssentials.SimpleEssentials;
import fi.makelord95.simpleEssentials.database.HomeRepository;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.sql.SQLException;
import java.util.UUID;
import java.util.logging.Level;

public class HomesCommand implements CommandExecutor {
    private final HomeRepository repository;
    private final SimpleEssentials plugin;

    public HomesCommand(HomeRepository repository, SimpleEssentials plugin) {
        this.repository = repository;
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String s, @NotNull String @NotNull [] args) {
        switch (sender) {
            case Player player when args.length == 0 -> {
                try {
                    var homes = repository.getHomes(player.getUniqueId());

                    if (homes.isEmpty()) {
                        sender.sendMessage("You don't have any homes set.");
                        return true;
                    }

                    StringBuilder message = new StringBuilder("Your homes: ");
                    for (var home : homes) {
                        message.append(home).append(", ");
                    }
                    // Remove the last comma and space
                    message.setLength(message.length() - 2);
                    sender.sendMessage(message.toString());

                    return true;
                } catch (SQLException e) {
                    plugin.getLogger().log(Level.SEVERE, "Error while trying to get homes!", e);
                    sender.sendMessage("An error occurred while trying to get your homes. Please contact an administrator.");
                    return true;
                }
            }
            case Player ignored when args.length == 1 && (sender.hasPermission("simpleessentials.homes.others") || sender.isOp()) -> {
                try {
                    UUID playerUuid = Bukkit.getOfflinePlayer(args[0]).getUniqueId();
                    var homes = repository.getHomes(playerUuid);

                    if (homes.isEmpty()) {
                        sender.sendMessage("Player " + args[0] + " doesn't have any homes set.");
                        return true;
                    }

                    StringBuilder message = new StringBuilder(args[0] + "'s homes: ");
                    for (var home : homes) {
                        message.append(home).append(", ");
                    }
                    // Remove the last comma and space
                    message.setLength(message.length() - 2);
                    sender.sendMessage(message.toString());

                    return true;
                } catch (SQLException e) {
                    plugin.getLogger().log(Level.SEVERE, "Error while trying to get homes!", e);
                    sender.sendMessage("An error occurred while trying to get " + args[0] + "'s homes...");
                    return true;
                }
            }
            case Player ignored when (sender.hasPermission("simpleessentials.homes.others") || sender.isOp()) -> {
                sender.sendMessage("Usage: /homes <player>");
                return true;
            }
            case Player ignored -> {
                sender.sendMessage("Usage: /homes");
                return true;
            }
            default -> {
                sender.sendMessage("Only players can use this command.");
                return true;
            }
        }
    }
}
