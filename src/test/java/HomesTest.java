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
    public void testPlayerListHomesSuccesful() {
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

    @Test
    public void testPlayerListHomesNoHomes() {
        playerMock.performCommand("homes");
        String message = playerMock.nextMessage();

        assertNotNull(message);
        assertTrue(message.contains("You don't have any homes set."), "Message should indicate that the player has no homes set.");
    }

    @Test
    public void testPlayerListHomesOtherPlayerNoPermission() {
        PlayerMock otherPlayer = mock.addPlayer("OtherPlayer");
        otherPlayer.performCommand("sethome testhome");
        otherPlayer.nextMessage();

        playerMock.performCommand("homes OtherPlayer");
        String message = playerMock.nextMessage();

        assertNotNull(message);
        assertTrue(message.contains("Usage: /homes"), "Message should indicate the correct usage of the command when the player doesn't have permission to view other players' homes.");
    }

    @Test
    public void testPlayerListHomesOtherPlayerSuccessful() {
        PlayerMock otherPlayer = mock.addPlayer("OtherPlayer");
        otherPlayer.performCommand("sethome testhome");
        otherPlayer.nextMessage();

        playerMock.addAttachment(plugin, "simpleessentials.homes.others", true);
        playerMock.performCommand("homes OtherPlayer");
        String message = playerMock.nextMessage();

        assertNotNull(message);
        assertTrue(message.contains("OtherPlayer's homes:"), "Message should indicate the other player's homes.");
        assertTrue(message.contains("testhome"), "Message should contain the home name of the other player.");
    }

    @Test
    public void testPlayerListHomesOtherPlayerNoHomes() {
        mock.addPlayer("OtherPlayer");

        playerMock.addAttachment(plugin, "simpleessentials.homes.others", true);
        playerMock.performCommand("homes OtherPlayer");
        String message = playerMock.nextMessage();

        assertNotNull(message);
        assertTrue(message.contains("Player OtherPlayer doesn't have any homes set."), "Message should indicate that the other player has no homes set.");
    }

    @Test
    public void testPlayerListHomesOtherOperator() {
        PlayerMock otherPlayer = mock.addPlayer("OtherPlayer");
        otherPlayer.performCommand("sethome testhome");
        otherPlayer.nextMessage();

        playerMock.setOp(true);
        playerMock.performCommand("homes OtherPlayer");
        String message = playerMock.nextMessage();

        assertNotNull(message);
        assertTrue(message.contains("OtherPlayer's homes:"), "Message should indicate the other player's homes.");
        assertTrue(message.contains("testhome"), "Message should contain the home name of the other player.");
    }


    @Test
    public void testNonPlayerListHomes() {
        mock.dispatchCommand(mock.getConsoleSender(), "homes OtherPlayer");
        String message = mock.getConsoleSender().nextMessage();

        assertNotNull(message);
        assertTrue(message.contains("Only players can use this command."), "Console should receive error message when trying to list homes." + "Received message: " + message);
    }
}
