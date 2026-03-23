import fi.makelord95.simpleEssentials.SimpleEssentials;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.entity.PlayerMock;
import org.mockbukkit.mockbukkit.world.WorldMock;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class SetHomeTest {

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
    public void testPlayerSetHome() {
        playerMock.performCommand("sethome testhome");
        String message = playerMock.nextMessage();
        assertNotNull(message);
        assertTrue(message.contains("Home \"testhome\" set successfully."), "Player should receive success message when setting a home.");
    }

    @Test
    public void testPlayerSetHomeInNether() {
        WorldMock nether = new WorldMock(new WorldCreator("nether").environment(World.Environment.NETHER));
        mock.addWorld(nether);
        playerMock.teleport(nether.getSpawnLocation());

        playerMock.performCommand("sethome testhome");
        String message = playerMock.nextMessage();
        assertNotNull(message);
        assertTrue(message.contains("You can only set homes in the Overworld."), "Player should receive error message when trying to set a home in the Nether.");
    }

    @Test
    public void testPlayerSetHomeInTheEnd() {
        WorldMock theEnd = new WorldMock(new WorldCreator("the_end").environment(World.Environment.THE_END));
        mock.addWorld(theEnd);
        playerMock.teleport(theEnd.getSpawnLocation());

        playerMock.performCommand("sethome testhome");
        String message = playerMock.nextMessage();
        assertNotNull(message);
        assertTrue(message.contains("You can only set homes in the Overworld."), "Player should receive error message when trying to set a home in The End.");
    }

    @Test
    public void testPlayerSetHomeDefaultName() {
        playerMock.performCommand("sethome");
        String message = playerMock.nextMessage();
        assertNotNull(message);
        assertTrue(message.contains("Home \"home\" set successfully."), "Player should receive success message when setting a home with the default name.");
    }

    @Test
    public void testPlayerSetHomeTooManyArgs() {
        playerMock.performCommand("sethome one two");
        String message = playerMock.nextMessage();
        assertNotNull(message);
        assertTrue(message.contains("Usage: /sethome [homeName]"), "Player should receive usage message when too many arguments are provided.");
    }

    @Test
    public void testPlayerSetHomeMaxHomesReached() {
        int maxHomes = plugin.getConfig().getInt("max-homes");

        for (int i = 0; i < maxHomes; i++) {
            playerMock.performCommand("sethome home" + i);
            playerMock.nextMessage(); // Consume success message
        }

        playerMock.performCommand("sethome extraHome");
        String message = playerMock.nextMessage();

        assertNotNull(message);
        assertTrue(message.contains("You have reached the maximum number of homes (" + maxHomes + ")."), "Player should receive error message when trying to set a home after reaching the maximum limit.");
    }

    @Test
    public void testPlayerSetHomeUpdateExisting() {
        playerMock.performCommand("sethome testhome");
        playerMock.nextMessage(); // Consume success message

        playerMock.performCommand("sethome testhome");
        String message = playerMock.nextMessage();
        assertNotNull(message);
        assertTrue(message.contains("Home \"testhome\" set successfully."), "Player should receive success message when updating an existing home.");
    }

    @Test
    public void testNonPlayerSetHome() {
        mock.dispatchCommand(mock.getConsoleSender(), "sethome testhome");
        String message = mock.getConsoleSender().nextMessage();

        assertNotNull(message);
        assertTrue(message.contains("Only players can use this command."), "Console should receive error message when trying to set a home.");
    }
}
