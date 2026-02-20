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
    World world;
    private ServerMock mock;
    private PlayerMock playerMock;
    private PlayerMock otherPlayerMock;
    private SimpleEssentials plugin;

    @BeforeEach
    public void setUp() {
        mock = MockBukkit.mock();
        plugin = MockBukkit.load(SimpleEssentials.class);

        plugin.getConfig().set("max-homes", 5);
        plugin.saveConfig();

        this.world = mock.addSimpleWorld("test");
        this.playerMock = mock.addPlayer("TestPlayer");
        this.otherPlayerMock = mock.addPlayer("OperatorPlayer");
    }

    @AfterEach
    public void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    public void testTabCompletionHomeCommand() {
        playerMock.performCommand("sethome testhome");
        playerMock.nextMessage();

        List<String> completions = mock.getCommandMap().tabComplete(playerMock, "home ");
        assertNotNull(completions);
        assertTrue(completions.contains("testhome"), "Tab completion should suggest 'testhome'");
    }

    @Test
    public void testTabCompletionHomeCommandOperator() {
        playerMock.performCommand("sethome testhome");
        playerMock.nextMessage();

        otherPlayerMock.setOp(true);
        List<String> completions = mock.getCommandMap().tabComplete(otherPlayerMock, "home TestPlayer ");
        assertNotNull(completions);
        assertTrue(completions.contains("testhome"), "Tab completion should suggest 'testhome' for operator");
    }

    @Test
    public void testTabCompletionHomeCommandPermission() {
        playerMock.performCommand("sethome testhome");
        playerMock.nextMessage();

        otherPlayerMock.addAttachment(plugin, "simpleessentials.home.others", true);
        List<String> completions = mock.getCommandMap().tabComplete(otherPlayerMock, "home TestPlayer ");
        assertNotNull(completions);
        assertTrue(completions.contains("testhome"), "Tab completion should suggest 'testhome' for operator");
    }

    @Test
    public void testTabCompletionHomesCommandOperator() {
        playerMock.performCommand("sethome testhome");
        playerMock.nextMessage();

        otherPlayerMock.setOp(true);
        List<String> completions = mock.getCommandMap().tabComplete(otherPlayerMock, "homes Te");
        assertNotNull(completions);
        assertTrue(completions.contains("TestPlayer"), "Tab completion should suggest 'TestPlayer' for operator");
    }

    @Test
    public void testTabCompletionHomesCommandPermission() {
        playerMock.performCommand("sethome testhome");
        playerMock.nextMessage();

        otherPlayerMock.addAttachment(plugin, "simpleessentials.homes.others", true);
        List<String> completions = mock.getCommandMap().tabComplete(otherPlayerMock, "homes Te");
        System.out.printf("Completions: %s%n", completions);
        assertNotNull(completions);
        assertTrue(completions.contains("TestPlayer"), "Tab completion should suggest 'TestPlayer' for operator");
    }

    @Test
    public void testTabCompletionDelHomeCommand() {
        playerMock.performCommand("sethome testhome");
        playerMock.nextMessage();

        List<String> completions = mock.getCommandMap().tabComplete(playerMock, "delhome Te");
        assertNotNull(completions);
        assertTrue(completions.contains("testhome"), "Tab completion should suggest 'testhome'");
    }
}
