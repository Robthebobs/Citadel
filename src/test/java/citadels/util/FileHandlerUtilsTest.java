package citadels.util;

import citadels.GameState;
import citadels.cards.DistrictCard;
import citadels.player.HumanPlayer;
import citadels.player.Player;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for the FileHandlerUtils class
 */
public class FileHandlerUtilsTest {

    /**
     * Test creating a PlayerState from a Player
     */
    @Test
    public void testCreatePlayerState() {
        // Create a player with some data
        Player player = new HumanPlayer(123);
        player.setName("TestPlayer");
        player.addGold(50);
        
        // Add some cards to hand
        player.getHand().add(new DistrictCard("Castle", DistrictCard.Color.YELLOW, 5));
        player.getHand().add(new DistrictCard("Market", DistrictCard.Color.GREEN, 2));
        
        // Add some cards to city
        player.getCity().add(new DistrictCard("Temple", DistrictCard.Color.BLUE, 1));
        player.getCity().add(new DistrictCard("Watchtower", DistrictCard.Color.RED, 3));
        
        // Create the player state
        GameState.PlayerState state = FileHandlerUtils.createPlayerState(player);
        
        // Verify all fields were copied correctly
        assertEquals(123, state.getId());
        assertEquals("TestPlayer", state.getName());
        assertEquals(50, state.getGold());
        assertEquals(2, state.getHand().size());
        assertEquals(2, state.getCity().size());
        assertEquals("Castle", state.getHand().get(0).getName());
        assertEquals("Temple", state.getCity().get(0).getName());
    }
    
    /**
     * Test filename validation with extension already present
     */
    @Test
    public void testValidateFilenameWithExtension() {
        String result = FileHandlerUtils.validateFilename("test.json", ".json");
        assertEquals("test.json", result);
    }
    
    /**
     * Test filename validation when extension needs to be added
     */
    @Test
    public void testValidateFilenameAddExtension() {
        String result = FileHandlerUtils.validateFilename("test", ".json");
        assertEquals("test.json", result);
    }
    
    /**
     * Test filename validation handles case insensitivity properly
     */
    @Test
    public void testValidateFilenameCaseInsensitive() {
        String result = FileHandlerUtils.validateFilename("test.JSON", ".json");
        assertEquals("test.JSON", result);
    }
    
    /**
     * Test filename validation throws exception for null filenames
     */
    @Test
    public void testValidateFilenameWithNull() {
        assertThrows(NullPointerException.class, () -> {
            FileHandlerUtils.validateFilename(null, ".json");
        });
    }
} 