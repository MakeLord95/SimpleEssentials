package fi.makelord95.simpleEssentials.command.home;

import fi.makelord95.simpleEssentials.database.HomeRepository;
import fi.makelord95.simpleEssentials.models.Home;
import fi.makelord95.simpleEssentials.service.HomeService;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.logging.Level;

public class HomeCommand implements CommandExecutor, TabCompleter {
    private final HomeRepository repository;
    private final Plugin plugin;

    public HomeCommand(HomeRepository repository, Plugin plugin) {
        this.repository = repository;
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String s, @NotNull String @NotNull [] args) {
        switch (sender) {
            case Player player when args.length == 1 -> {
                String homeName = args[0].toLowerCase();

                try {
                    Home playerHome = repository.getHome(player.getUniqueId(), homeName);

                    if (playerHome == null) {
                        sender.sendMessage("Home " + homeName + " not found.");
                        return true;
                    }

                    player.teleport(HomeService.getHomeLocation(playerHome));
                    sender.sendMessage("Teleported to home " + homeName + ".");
                } catch (SQLException e) {
                    plugin.getLogger().log(Level.SEVERE, "Error while trying to get home " + homeName + " for player " + player.getName(), e);
                    sender.sendMessage("An error occurred while trying to find your home. Please contact an administrator.");
                }
            }
            case Player player when args.length == 2 && sender.hasPermission("simpleessentials.home.others") -> {
                String targetPlayerName = args[0];
                String targetHomeName = args[1].toLowerCase();

                try {

                    OfflinePlayer targetPlayer = Bukkit.getOfflinePlayer(targetPlayerName);

                    if (!targetPlayer.hasPlayedBefore() && !targetPlayer.isOnline()) {
                        sender.sendMessage("Player " + targetPlayerName + " has never joined the server.");
                        return true;
                    }

                    UUID targetPlayerUuid = targetPlayer.getUniqueId();
                    Home targetHome = repository.getHome(targetPlayerUuid, targetHomeName);

                    if (targetHome == null) {
                        sender.sendMessage("Home " + targetHomeName + " not found for player " + targetPlayerName + ".");
                        return true;
                    }

                    player.teleport(HomeService.getHomeLocation(targetHome));
                    sender.sendMessage("Teleported to " + targetPlayerName + "'s home " + targetHomeName + ".");
                } catch (SQLException e) {
                    plugin.getLogger().log(Level.SEVERE, "Error while trying to get home " + targetHomeName + " for player " + targetPlayerName, e);
                    sender.sendMessage("An error occurred while trying to find the home. Please contact an administrator.");
                }
            }
            case Player player when args.length > 2 && (player.hasPermission("simpleessentials.home.others")) -> {
                player.sendMessage("Usage: /home <player> <name>");
                return true;
            }
            case Player ignored -> {
                sender.sendMessage("Usage: /home <name>");
            }
            default -> {
                sender.sendMessage("Only players can use this command.");
            }
        }
        return true;
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String @NotNull [] args) {
        if (!(sender instanceof Player player)) return null;

        if (command.getName().equalsIgnoreCase("home") && args.length == 1) {
            try {
                String prefix = args[0].toLowerCase();
                return repository.getHomes(player.getUniqueId()).stream()
                        .filter(name -> name.toLowerCase().startsWith(prefix))
                        .toList();
            } catch (Exception e) {
                plugin.getLogger().log(Level.SEVERE, "Error while trying to get homes for tab completion!", e);
                return new ArrayList<>();
            }
        } else if (command.getName().equalsIgnoreCase("home") && args.length == 2 && player.hasPermission("simpleessentials.home.others")) {
            try {
                OfflinePlayer target = Bukkit.getOfflinePlayer(args[0]);
                String prefix = args[1].toLowerCase();
                return repository.getHomes(target.getUniqueId()).stream()
                        .filter(name -> name.toLowerCase().startsWith(prefix))
                        .toList();
            } catch (Exception e) {
                plugin.getLogger().log(Level.SEVERE, "Error while trying to get homes for tab completion!", e);
                return new ArrayList<>();
            }
        }
        return List.of();
    }
}
