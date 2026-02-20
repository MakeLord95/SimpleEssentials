import fi.makelord95.simpleEssentials.SimpleEssentials;
import org.bukkit.Location;
import org.bukkit.World;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.entity.PlayerMock;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class HomeTest {
    World world;
    private ServerMock mock;
    private SimpleEssentials plugin;
    private PlayerMock playerMock;

    @BeforeEach
    public void setUp() {
        mock = MockBukkit.mock();
        plugin = MockBukkit.load(SimpleEssentials.class);
        this.world = mock.addSimpleWorld("test");
        this.playerMock = mock.addPlayer("TestPlayer");
    }

    @AfterEach
    public void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    public void testPlayerTeleportHome() {
        String homeName = "testhome";

        playerMock.teleport(new Location(world, 100, 64, 100));
        playerMock.performCommand("sethome " + homeName);
        playerMock.nextMessage();

        playerMock.teleport(new Location(world, 200, 64, 200));

        playerMock.performCommand("home " + homeName);
        String message = playerMock.nextMessage();

        Location currentLocation = playerMock.getLocation();

        assertNotNull(currentLocation, "Player location should not be null after teleporting home.");
        assertTrue(currentLocation.distance(new Location(world, 100, 64, 100)) < 1,
                "Player should be teleported close to the set home location.");

        assertNotNull(message);
        assertTrue(message.contains("Teleported to home " + homeName),
                "Player should receive a confirmation message after teleporting home.");
    }

    @Test
    public void testPlayerNoHome() {
        String homeName = "nonexistenthome";

        playerMock.performCommand("home " + homeName);
        String message = playerMock.nextMessage();

        assertNotNull(message);
        assertTrue(message.contains("Home " + homeName + " not found."),
                "Player should receive a message indicating the home was not found.");
    }

    @Test
    public void testPlayerHomeIncorrectUsage() {
        playerMock.performCommand("home");
        String message = playerMock.nextMessage();

        assertNotNull(message);
        assertTrue(message.contains("Usage: /home <name>"),
                "Player should receive a usage message when using the command incorrectly.");
    }

    @Test
    public void testTeleportOtherHomeNoPermission() {
        playerMock.setOp(false); // Ensure the player does not have operator permissions
        playerMock.performCommand("home otherplayer somehome");
        String message = playerMock.nextMessage();

        assertNotNull(message);
        assertTrue(message.contains("Usage: /home <name>"),
                "Player should receive a usage message when trying to access others' homes without permission.");
    }

    @Test
    public void testPlayerTeleportOtherHomeOperator() {
        PlayerMock otherPlayer = mock.addPlayer("OtherPlayer");
        String homeName = "otherhome";

        otherPlayer.teleport(new Location(world, 300, 64, 300));
        otherPlayer.performCommand("sethome " + homeName);
        otherPlayer.nextMessage();

        playerMock.setOp(true); // Grant operator permissions to access others' homes
        playerMock.performCommand("home OtherPlayer " + homeName);
        String message = playerMock.nextMessage();

        Location currentLocation = playerMock.getLocation();

        assertNotNull(currentLocation, "Player location should not be null after teleporting to another player's home.");
        assertTrue(currentLocation.distance(new Location(world, 300, 64, 300)) < 1,
                "Player should be teleported close to the other player's home location.");

        assertNotNull(message);
        assertTrue(message.contains("Teleported to OtherPlayer's home " + homeName + "."),
                "Player should receive a confirmation message after teleporting to another player's home.");
    }

    @Test
    public void testTeleportOtherHomePermission() {
        PlayerMock otherPlayer = mock.addPlayer("OtherPlayer");
        String homeName = "otherhome";

        otherPlayer.teleport(new Location(world, 300, 64, 300));
        otherPlayer.performCommand("sethome " + homeName);
        otherPlayer.nextMessage();

        playerMock.setOp(false); // Ensure the player does not have operator permissions

        playerMock.addAttachment(plugin, "simpleessentials.home.others", true);

        playerMock.performCommand("home OtherPlayer " + homeName);
        String message = playerMock.nextMessage();

        assertNotNull(message);
        assertTrue(message.contains("Teleported to OtherPlayer's home " + homeName + "."),
                "Player should receive a confirmation message after teleporting to another player's home with permission.");
    }

    @Test
    public void testTeleportOtherHomePlayerNotJoined() {
        playerMock.setOp(true); // Grant operator permissions to access others' homes

        playerMock.performCommand("home NonExistentPlayer somehome");
        String message = playerMock.nextMessage();

        assertNotNull(message);
        assertTrue(message.contains("Player NonExistentPlayer has never joined the server."),
                "Player should receive a message indicating the target player has never joined.");
    }

    @Test
    public void testTeleportOtherHomeNotFound() {
        PlayerMock otherPlayer = mock.addPlayer("OtherPlayer");
        String homeName = "nonexistenthome";

        playerMock.setOp(true); // Grant operator permissions to access others' homes

        playerMock.performCommand("home OtherPlayer " + homeName);
        String message = playerMock.nextMessage();

        assertNotNull(message);
        assertTrue(message.contains("Home " + homeName + " not found for player OtherPlayer."),
                "Player should receive a message indicating the target home was not found for the specified player.");
    }

    @Test
    public void testTeleportOtherHomeIncorrectUsage() {
        PlayerMock otherPlayer = mock.addPlayer("OtherPlayer");
        String homeName = "otherhome";

        otherPlayer.teleport(new Location(world, 300, 64, 300));
        otherPlayer.performCommand("sethome " + homeName);
        otherPlayer.nextMessage();

        playerMock.setOp(true); // Grant operator permissions to access others' homes

        playerMock.performCommand("home OtherPlayer " + homeName + " extraarg");
        String message = playerMock.nextMessage();

        assertNotNull(message);
        assertTrue(message.contains("Usage: /home <player> <name>"),
                "Player should receive a usage message when trying to access another player's home with incorrect arguments.");
    }

    @Test
    public void testTeleportOtherHomeNoPermissionIncorrectUsage() {
        PlayerMock otherPlayer = mock.addPlayer("OtherPlayer");
        String homeName = "otherhome";

        otherPlayer.teleport(new Location(world, 300, 64, 300));
        otherPlayer.performCommand("sethome " + homeName);
        otherPlayer.nextMessage();

        playerMock.setOp(false); // Ensure the player does not have operator permissions

        playerMock.performCommand("home OtherPlayer " + homeName + " extraarg");
        String message = playerMock.nextMessage();

        assertNotNull(message);
        assertTrue(message.contains("Usage: /home <name>"),
                "Player should receive a usage message when trying to access another player's home without permission and with incorrect arguments.");
    }

    @Test
    public void testOperatorTeleportOwnHome() {
        String homeName = "testhome";

        PlayerMock otherPlayer = mock.addPlayer("OtherPlayer");
        otherPlayer.teleport(new Location(world, 300, 64, 300));
        otherPlayer.performCommand("sethome " + homeName);
        otherPlayer.nextMessage();

        playerMock.setOp(true); // Grant operator permissions

        playerMock.teleport(new Location(world, 100, 64, 100));
        playerMock.performCommand("sethome " + homeName);
        playerMock.nextMessage();

        playerMock.teleport(new Location(world, 200, 64, 200));

        playerMock.performCommand("home " + homeName);
        String message = playerMock.nextMessage();

        Location currentLocation = playerMock.getLocation();

        assertNotNull(currentLocation, "Player location should not be null after teleporting home.");
        assertTrue(currentLocation.distance(new Location(world, 100, 64, 100)) < 1,
                "Player should be teleported close to the set home location.");

        assertNotNull(message);
        assertTrue(message.contains("Teleported to home " + homeName),
                "Player should receive a confirmation message after teleporting home.");
    }


    @Test
    public void testNonPlayerTeleportHome() {
        mock.dispatchCommand(mock.getConsoleSender(), "home OtherPlayer testhome");
        String message = mock.getConsoleSender().nextMessage();

        assertNotNull(message);
        assertTrue(message.contains("Only players can use this command."),
                "Console should receive a message indicating that only players can use the command.");
    }
}
