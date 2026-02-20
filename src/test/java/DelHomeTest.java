import fi.makelord95.simpleEssentials.SimpleEssentials;
import org.bukkit.World;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.entity.PlayerMock;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class DelHomeTest {
    World world;
    private ServerMock mock;
    private PlayerMock playerMock;
    private SimpleEssentials plugin;

    @BeforeEach
    public void setUp() {
        mock = MockBukkit.mock();
        plugin = MockBukkit.load(SimpleEssentials.class);

        plugin.getConfig().set("max-homes", 5);
        plugin.saveConfig();

        this.world = mock.addSimpleWorld("test");
        this.playerMock = mock.addPlayer("TestPlayer");
    }

    @AfterEach
    public void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    public void testPlayerDeleteHome() {
        playerMock.performCommand("sethome testhome");
        playerMock.nextMessage(); // Consume the message from setting the home

        playerMock.performCommand("delhome testhome");

        String message = playerMock.nextMessage();
        assertNotNull(message);
        assertTrue(message.contains("Home 'testhome' deleted."), "Player should receive success message when deleting a home." + "Received message: " + message);
    }

    @Test
    public void testPlayerDeleteNonExistentHome() {
        playerMock.performCommand("delhome nonexisthome");

        String message = playerMock.nextMessage();
        assertNotNull(message);
        assertTrue(message.contains("You don't have a home with that name."), "Player should receive error message when trying to delete a non-existent home." + "Received message: " + message);
    }

    @Test
    public void testPlayerHomeActuallyDeleted() {
        playerMock.performCommand("sethome testhome");
        playerMock.nextMessage(); // Consume the message from setting the home

        playerMock.performCommand("delhome testhome");
        playerMock.nextMessage(); // Consume the message from deleting the home

        playerMock.performCommand("home testhome");

        String message = playerMock.nextMessage();
        assertNotNull(message);
        assertTrue(message.contains("Home testhome not found."), "Player should not be able to teleport to a deleted home.");
    }

    @Test
    public void testNonPlayerCannotDeleteHome() {
        mock.dispatchCommand(mock.getConsoleSender(), "delhome testhome");
        String message = mock.getConsoleSender().nextMessage();

        assertNotNull(message);
        assertTrue(message.contains("Only players can use this command."), "Console should receive error message when trying to delete a home." + "Received message: " + message);
    }
}
