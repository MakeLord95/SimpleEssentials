package fi.makelord95.simpleEssentials.command.home;

import fi.makelord95.simpleEssentials.SimpleEssentials;
import fi.makelord95.simpleEssentials.database.HomeRepository;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;

import java.sql.SQLException;
import java.util.List;
import java.util.UUID;
import java.util.logging.Level;

public class HomesCommand implements CommandExecutor, TabCompleter {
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
            case Player ignored when args.length == 1 && sender.hasPermission("simpleessentials.homes.others") -> {
                String targetPlayerName = args[0];

                try {
                    OfflinePlayer target = Bukkit.getOfflinePlayer(targetPlayerName);

                    if (!target.hasPlayedBefore() && !target.isOnline()) {
                        sender.sendMessage("Player " + targetPlayerName + " has never joined the server.");
                        return true;
                    }

                    UUID playerUuid = target.getUniqueId();
                    var homes = repository.getHomes(playerUuid);

                    if (homes.isEmpty()) {
                        sender.sendMessage("Player " + targetPlayerName + " doesn't have any homes set.");
                        return true;
                    }

                    StringBuilder message = new StringBuilder(targetPlayerName + "'s homes: ");
                    for (var home : homes) {
                        message.append(home).append(", ");
                    }
                    // Remove the last comma and space
                    message.setLength(message.length() - 2);
                    sender.sendMessage(message.toString());

                    return true;
                } catch (SQLException e) {
                    plugin.getLogger().log(Level.SEVERE, "Error while trying to get homes!", e);
                    sender.sendMessage("An error occurred while trying to get " + targetPlayerName + "'s homes...");
                    return true;
                }
            }
            case Player player when args.length > 1 && (player.hasPermission("simpleessentials.homes.others")) -> {
                player.sendMessage("Usage: /home <player>");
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

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String @NonNull [] args) {
        if (!(sender instanceof Player)) return List.of();

        if (!sender.hasPermission("simpleessentials.homes.others")) {
            return List.of();
        }

        if (args.length == 1) {
            String prefix = args[0].toLowerCase();

            return Bukkit.getOnlinePlayers().stream()
                    .map(Player::getName)
                    .filter(name -> name.toLowerCase().startsWith(prefix))
                    .toList();
        }
        return List.of();
    }
}
