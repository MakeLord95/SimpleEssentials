import fi.makelord95.simpleEssentials.SimpleEssentials;
import org.bukkit.World;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.entity.PlayerMock;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class TabAutocompleteTest {
    private ServerMock mock;
    private PlayerMock playerMock;
    private SimpleEssentials plugin;
    World world;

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
    public void testTabCompletion() {
        playerMock.performCommand("sethome testhome");
        playerMock.nextMessage();

        List<String> completions = mock.getCommandMap().tabComplete(playerMock, "home ");
        assertNotNull(completions);
        assertTrue(completions.contains("testhome"), "Tab completion should suggest 'testhome'");
    }
}
