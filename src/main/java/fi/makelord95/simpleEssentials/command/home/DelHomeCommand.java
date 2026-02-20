package fi.makelord95.simpleEssentials.command.home;

import fi.makelord95.simpleEssentials.SimpleEssentials;
import fi.makelord95.simpleEssentials.database.HomeRepository;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.logging.Level;

public class DelHomeCommand implements CommandExecutor, TabCompleter {
    private final HomeRepository repository;
    private final SimpleEssentials plugin;

    public DelHomeCommand(HomeRepository repository, SimpleEssentials plugin) {
        this.repository = repository;
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String @NotNull [] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can use this command.");
            return true;
        }

        if (args.length != 1) {
            sender.sendMessage("Usage: /delhome <name>");
            return true;
        }
        UUID playerUuid = player.getUniqueId();
        String homeName = args[0].toLowerCase();

        try {
            if (repository.getHome(playerUuid, homeName) == null) {
                sender.sendMessage("You don't have a home with that name.");
                return true;
            }

            repository.deleteHome(playerUuid, homeName);
            sender.sendMessage("Home '" + homeName + "' deleted.");
        } catch (Exception e) {
            plugin.getLogger().log(Level.SEVERE, "Error while trying to delete home!", e);
            sender.sendMessage("An error occurred while trying to delete the home. Please check the server logs for details.");
        }

        return true;
    }

    @Override
    public List<String> onTabComplete(@NonNull CommandSender sender, @NonNull Command command, @NonNull String alias, String @NonNull [] args) {
        if (!(sender instanceof Player player)) return null;

        if (command.getName().equalsIgnoreCase("delhome")) {
            if (args.length == 1) {
                try {
                    String prefix = args[0].toLowerCase();
                    return repository.getHomes(player.getUniqueId()).stream()
                            .filter(name -> name.toLowerCase().startsWith(prefix))
                            .toList();
                } catch (Exception e) {
                    plugin.getLogger().log(Level.SEVERE, "Error while trying to get homes for tab completion!", e);
                    return new ArrayList<>();
                }
            }
        }
        return new ArrayList<>();
    }
}
