package fi.makelord95.simpleEssentials.command.home;

import fi.makelord95.simpleEssentials.SimpleEssentials;
import fi.makelord95.simpleEssentials.database.HomeRepository;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;

import java.sql.SQLException;
import java.util.UUID;
import java.util.logging.Level;

public class SetHomeCommand implements CommandExecutor {

    private final HomeRepository repository;
    private final SimpleEssentials plugin;

    public SetHomeCommand(HomeRepository repository, SimpleEssentials plugin) {
        this.repository = repository;
        this.plugin = plugin;
    }

    private float normalizeYaw(float yaw) {
        // Bring into [-180, 180)
        yaw = ((yaw % 360) + 360) % 360;
        if (yaw >= 180) yaw -= 360;

        return Math.round(yaw / 90f) * 90f;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String @NonNull [] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can use this command.");
            return true;
        }

        if (!plugin.getConfig().getBoolean("cross-dimension-homes") && player.getWorld().getEnvironment() != World.Environment.NORMAL) {
            sender.sendMessage("You can only set homes in the Overworld.");
            return true;
        }

        UUID playerUuid = player.getUniqueId();

        String homeName;

        if (args.length == 0) {
            homeName = "home";
        } else if (args.length == 1) {
            homeName = args[0].toLowerCase();
        } else {
            sender.sendMessage("Usage: /sethome [homeName]");
            return true;
        }

        try {
            int maxHomes = plugin.getConfig().getInt("max-homes", 5);

            int currentHomes = repository.countHomes(playerUuid);

            boolean isUpdating = repository.getHome(playerUuid, homeName) != null;

            if (!isUpdating && currentHomes >= maxHomes) {
                sender.sendMessage("You have reached the maximum number of homes (" + maxHomes + ").");
                return true;
            }

            Location loc = player.getLocation();

            float normalizedYaw = normalizeYaw(loc.getYaw());

            repository.setHome(
                    playerUuid,
                    homeName,
                    player.getWorld().getUID(),
                    loc.getX(),
                    loc.getY(),
                    loc.getZ(),
                    normalizedYaw,
                    0f
            );

            sender.sendMessage("Home \"" + homeName + "\" set successfully.");
        } catch (SQLException e) {
            plugin.getLogger().log(Level.SEVERE, "Database error while setting home for " + player.getName(), e);
            sender.sendMessage("An internal error occurred. Please contact an administrator.");
        }

        return true;
    }
}
