package fi.makelord95.simpleEssentials.command;

import fi.makelord95.simpleEssentials.SimpleEssentials;
import fi.makelord95.simpleEssentials.database.HomeRepository;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jspecify.annotations.NonNull;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;

public class TabCompleter implements org.bukkit.command.TabCompleter {
    private final HomeRepository repository;
    private final SimpleEssentials plugin;

    public TabCompleter(HomeRepository repository, SimpleEssentials plugin) {
        this.repository = repository;
        this.plugin = plugin;
    }


    @Override
    public List<String> onTabComplete(@NonNull CommandSender sender, @NonNull Command command, @NonNull String alias, String @NonNull [] args) {
        if (!(sender instanceof Player player)) return null;

        if (command.getName().equalsIgnoreCase("home") ){//|| command.getName().equalsIgnoreCase("delhome")) {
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

        if (command.getName().equalsIgnoreCase("homes") && args.length == 2) {
            if (sender.hasPermission("simpleessentials.homes.others") || sender.isOp()) {
                try {
                    String prefix = args[1].toLowerCase();
                    return repository.getHomes(player.getUniqueId()).stream()
                            .filter(name -> name.toLowerCase().startsWith(prefix))
                            .toList();
                } catch (Exception e) {
                    plugin.getLogger().log(Level.SEVERE, "Error while trying to get homes for tab completion!", e);
                    return new ArrayList<>();
                }
            }
        }
        return null;
    }
}
