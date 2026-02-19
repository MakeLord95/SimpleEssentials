package fi.makelord95.simpleEssentials.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseManager {

    private final String url;

    public DatabaseManager(String databasePath) throws SQLException {
        this.url = "jdbc:sqlite:" + databasePath;

        try (Connection connection = getConnection()) {
            applyPragmas(connection);
            createTables(connection);
        }
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url);
    }

    private void createTables(Connection connection) throws SQLException {
        String sql = """
                    CREATE TABLE IF NOT EXISTS homes (
                        player_uuid TEXT NOT NULL,
                        home_name TEXT NOT NULL,
                        world_uuid TEXT NOT NULL,
                        x REAL NOT NULL,
                        y REAL NOT NULL,
                        z REAL NOT NULL,
                        yaw REAL NOT NULL,
                        pitch REAL NOT NULL,
                        PRIMARY KEY (player_uuid, home_name)
                    );
                """;

        try (Statement statement = connection.createStatement()) {
            statement.execute(sql);
        }
    }

    private void applyPragmas(Connection connection) throws SQLException {
        try (Statement stmt = connection.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON");
            stmt.execute("PRAGMA journal_mode = WAL");
            stmt.execute("PRAGMA synchronous = NORMAL");
        }
    }
}
