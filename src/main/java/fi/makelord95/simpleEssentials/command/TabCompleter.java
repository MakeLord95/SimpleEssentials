package fi.makelord95.simpleEssentials.command;

import fi.makelord95.simpleEssentials.database.HomeRepository;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jspecify.annotations.NonNull;

import java.util.ArrayList;
import java.util.List;

public class TabCompleter implements org.bukkit.command.TabCompleter {
    private final HomeRepository repository;

    public TabCompleter(HomeRepository repository) {
        this.repository = repository;
    }


    @Override
    public List<String> onTabComplete(@NonNull CommandSender sender, @NonNull Command command, @NonNull String alias, String @NonNull [] args) {
        if (!(sender instanceof Player player)) return null;

        if (command.getName().equalsIgnoreCase("home") || command.getName().equalsIgnoreCase("delhome")) {
            if (args.length == 1) {
                try {
                    String prefix = args[0].toLowerCase();
                    return repository.getHomes(player.getUniqueId().toString()).stream()
                            .filter(name -> name.toLowerCase().startsWith(prefix))
                            .toList();
                } catch (Exception e) {
                    e.printStackTrace();
                    return new ArrayList<>();
                }
            }
        } else if (command.getName().equalsIgnoreCase("sethome") || command.getName().equalsIgnoreCase("homes")) {
            return null;
        }
        return null;
    }
}
