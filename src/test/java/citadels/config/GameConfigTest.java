package citadels.config;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for GameConfig class to verify all constants are properly defined.
 */
public class GameConfigTest {

    /**
     * Tests that game constants are properly defined with expected values.
     */
    @Test
    public void testGameConstants() {
        // Test player count constraints
        assertEquals(4, GameConfig.MIN_PLAYERS, "Minimum players should be 4");
        assertEquals(7, GameConfig.MAX_PLAYERS, "Maximum players should be 7");
        
        // Test districts for completion
        assertEquals(8, GameConfig.DISTRICTS_FOR_COMPLETION, "Districts for normal completion should be 8");
        assertEquals(7, GameConfig.DISTRICTS_FOR_COMPLETION_WITH_BELL_TOWER, "Districts with Bell Tower should be 7");
    }

    /**
     * Tests that scoring constants are properly defined with expected values.
     */
    @Test
    public void testScoringConstants() {
        assertEquals(3, GameConfig.POINTS_FOR_ALL_COLORS, "Points for having all colors should be 3");
        assertEquals(4, GameConfig.POINTS_FOR_FIRST_COMPLETION, "Points for first player to complete should be 4");
        assertEquals(2, GameConfig.POINTS_FOR_COMPLETION, "Points for regular completion should be 2");
    }

    /**
     * Tests that character ranks are properly defined with expected values.
     */
    @Test
    public void testCharacterRanks() {
        assertEquals(1, GameConfig.ASSASSIN_RANK, "Assassin rank should be 1");
        assertEquals(2, GameConfig.THIEF_RANK, "Thief rank should be 2");
        assertEquals(3, GameConfig.MAGICIAN_RANK, "Magician rank should be 3");
        assertEquals(4, GameConfig.KING_RANK, "King rank should be 4");
        assertEquals(5, GameConfig.BISHOP_RANK, "Bishop rank should be 5");
        assertEquals(6, GameConfig.MERCHANT_RANK, "Merchant rank should be 6");
        assertEquals(7, GameConfig.ARCHITECT_RANK, "Architect rank should be 7");
        assertEquals(8, GameConfig.WARLORD_RANK, "Warlord rank should be 8");
    }

    /**
     * Tests that directory and file constants are properly defined.
     */
    @Test
    public void testFileConstants() {
        assertEquals("saves", GameConfig.SAVES_DIRECTORY, "Saves directory should be 'saves'");
        assertEquals(".json", GameConfig.SAVE_FILE_EXTENSION, "Save file extension should be '.json'");
    }
} 