package fi.makelord95.simpleEssentials.database;

import fi.makelord95.simpleEssentials.models.Home;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.NotNull;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class HomeRepository {
    private final DatabaseManager databaseManager;

    public HomeRepository(DatabaseManager databaseManager) {
        this.databaseManager = databaseManager;
    }


    public void setHome(UUID playerUuid, String homeName, UUID worldUuid, double x, double y, double z, double yaw, double pitch) throws SQLException {

        String sql = """
                INSERT INTO homes (player_uuid, home_name, world_uuid, x, y, z, yaw, pitch)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                ON CONFLICT(player_uuid, home_name) DO UPDATE SET
                    world_uuid = excluded.world_uuid,
                    x = excluded.x,
                    y = excluded.y,
                    z = excluded.z,
                    yaw = excluded.yaw,
                    pitch = excluded.pitch
                """;

        try (var connection = databaseManager.getConnection();
             var statement = connection.prepareStatement(sql)) {
            statement.setString(1, playerUuid.toString());
            statement.setString(2, homeName);
            statement.setString(3, worldUuid.toString());
            statement.setDouble(4, x);
            statement.setDouble(5, y);
            statement.setDouble(6, z);
            statement.setDouble(7, yaw);
            statement.setDouble(8, pitch);
            statement.executeUpdate();
        }
    }

    public Home getHome(UUID playerUuid, String homeName) throws SQLException {
        String sql = """
                SELECT home_name, world_uuid, x, y, z, yaw, pitch FROM homes WHERE player_uuid = ? and home_name = ?;
                """;

        try (var connection = databaseManager.getConnection();
             var statement = connection.prepareStatement(sql)) {
            statement.setString(1, playerUuid.toString());
            statement.setString(2, homeName);

            var resultSet = statement.executeQuery();

            if (resultSet.next()) {
                return new Home(
                        resultSet.getString("home_name"),
                        java.util.UUID.fromString(resultSet.getString("world_uuid")),
                        resultSet.getDouble("x"),
                        resultSet.getDouble("y"),
                        resultSet.getDouble("z"),
                        resultSet.getDouble("yaw"),
                        resultSet.getDouble("pitch")
                );
            } else {
                return null;
            }
        }
    }

    public List<String> getHomes(UUID playerUuid) throws SQLException {
        List<String> homes = new ArrayList<>();

        String sql = """
                SELECT home_name FROM homes WHERE player_uuid = ?
                """;

        try (var connection = databaseManager.getConnection();
             var statement = connection.prepareStatement(sql)) {
            statement.setString(1, playerUuid.toString());

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    homes.add(resultSet.getString("home_name"));
                }
            }
        }

        return homes;
    }

    public void deleteHome(String playerUuid, String homeName) throws SQLException {
        String sql = """
                DELETE FROM homes WHERE player_uuid = ? AND home_name = ?
                """;
        try (var connection = databaseManager.getConnection();
             var statement = connection.prepareStatement(sql)) {
            statement.setString(1, playerUuid);
            statement.setString(2, homeName);
            statement.executeUpdate();
        }
    }

    public int countHomes(UUID playerUuid) throws SQLException {
        String sql = "SELECT COUNT(*) FROM homes WHERE player_uuid = ?";

        try (var connection = databaseManager.getConnection();
             var statement = connection.prepareStatement(sql)) {

            statement.setString(1, playerUuid.toString());

            try (var rs = statement.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }
}
