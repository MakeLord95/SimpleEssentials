package fi.makelord95.simpleEssentials.command;

import fi.makelord95.simpleEssentials.database.HomeRepository;
import fi.makelord95.simpleEssentials.models.Home;
import fi.makelord95.simpleEssentials.service.HomeService;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;

import java.sql.SQLException;
import java.util.UUID;
import java.util.logging.Level;

public class HomeCommand implements CommandExecutor {
    private final HomeRepository repository;
    private final Plugin plugin;

    public HomeCommand(HomeRepository repository, Plugin plugin) {
        this.repository = repository;
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String s, @NotNull String @NotNull [] args) {
        switch (sender) {
            case Player player when (sender.hasPermission("simpleessentials.home.others") || sender.isOp()) -> {
                if (args.length != 2) {
                    sender.sendMessage("Usage: /home <player_name> <home_name>");
                    return true;
                }

                String targetPlayerName = args[0];
                String homeName = args[1].toLowerCase();

                try {
                    UUID targetPlayerUuid = plugin.getServer().getOfflinePlayer(targetPlayerName).getUniqueId();
                    Home targetHome = repository.getHome(targetPlayerUuid, homeName);

                    if (targetHome == null) {
                        sender.sendMessage("Home " + homeName + " not found for player " + targetPlayerName + ".");
                        return true;
                    }

                    player.teleport(HomeService.getHomeLocation(targetHome));
                    sender.sendMessage("Teleported to " + targetPlayerName + "'s home " + homeName + ".");
                } catch (SQLException e) {
                    plugin.getLogger().log(Level.SEVERE, "Error while trying to get home " + homeName + " for player " + targetPlayerName, e);
                    sender.sendMessage("An error occurred while trying to find the home. Please contact an administrator.");
                }
            }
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
            case Player ignored -> {
                sender.sendMessage("Usage: /home <name>");
            }
            default -> {
                sender.sendMessage("Only players can use this command.");
            }
        }
        return true;
    }
}
