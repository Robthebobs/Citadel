package citadels.util;

import citadels.GameState;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test class specifically for testing loading game3.json
 */
public class Game3LoadTest {
    
    /**
     * Test that game3.json can be successfully loaded after fixing the deserialization issues.
     */
    @Test
    public void testLoadGame3() {
        FileHandler fileHandler = new FileHandler();
        GameState state = fileHandler.loadGame("game3.json");
        
        assertNotNull(state, "Loaded state should not be null");
        System.out.println("Successfully loaded game3.json with " + state.getPlayers().size() + " players");
    }
} 