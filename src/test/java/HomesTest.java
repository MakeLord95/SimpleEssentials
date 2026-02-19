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

public class HomesTest {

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
    public void testPlayerListHomes() {
        String homeName = "testhome";
        String homeName2 = "testhome1";

        playerMock.performCommand("sethome " + homeName);
        playerMock.nextMessage();

        playerMock.performCommand("sethome " + homeName2);
        playerMock.nextMessage();


        playerMock.performCommand("homes");
        String message = playerMock.nextMessage();

        assertNotNull(message);

        assertTrue(message.contains("Your homes:"), "Message should contain 'Your homes:'");
        assertTrue(message.contains(homeName), "Message should contain the first home name");
        assertTrue(message.contains(homeName2), "Message should contain the second home name");
    }
}
