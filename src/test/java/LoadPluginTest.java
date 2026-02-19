import fi.makelord95.simpleEssentials.SimpleEssentials;
import fi.makelord95.simpleEssentials.models.Home;
import org.bukkit.World;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.entity.PlayerMock;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class LoadPluginTest {

    private ServerMock mock;
    private SimpleEssentials plugin;
    private PlayerMock playerMock;
    World world;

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
    public void testPluginLoads() {
        assertTrue(plugin.isEnabled());
    }

    @Test
    public void testDatabaseManagerInitialized() {
        assertNotNull(plugin.getDatabaseManager());
    }

    @Test
    public void testPlayerCanJoin() {
        assertTrue(playerMock.isOnline());
    }
}