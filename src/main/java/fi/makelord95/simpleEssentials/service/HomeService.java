package fi.makelord95.simpleEssentials.service;

import fi.makelord95.simpleEssentials.models.Home;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;

public class HomeService {
    public static Location getHomeLocation(Home home) {
        World world = Bukkit.getWorld(home.world());

        if (world == null) {
            throw new IllegalStateException("World not loaded: " + home.world());
        }

        return new Location(world, home.x(), home.y(), home.z(), (float) home.yaw(), (float) home.pitch());
    }
}
