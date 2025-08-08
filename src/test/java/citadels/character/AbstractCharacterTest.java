package citadels.character;

import citadels.Game;
import citadels.player.Player;
import citadels.player.HumanPlayer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Tests for the AbstractCharacter class.
 */
public class AbstractCharacterTest {
    
    private Game game;
    private Player player;
    private TestCharacter character;
    
    /**
     * A concrete implementation of AbstractCharacter for testing.
     */
    private static class TestCharacter extends AbstractCharacter {
        public TestCharacter() {
            super(99, "TestCharacter", "This is a test character for unit testing");
        }
        
        @Override
        public int getNumber() {
            return 99;
        }
        
        @Override
        public void beginTurn(Player player, Game game) {
            // Do nothing in this test implementation
        }
        
        @Override
        public boolean useSpecialAbility(Player player, Game game, String[] args) {
            return args != null && args.length > 0 && args[0].equals("success");
        }
        
        @Override
        public void endTurn(Player player, Game game) {
            // Do nothing in this test implementation
        }
        
        @Override
        public void useAbility(Game game) {
            // Do nothing in this test implementation
        }
    }
    
    @BeforeEach
    public void setup() {
        game = mock(Game.class);
        player = new HumanPlayer(1);
        
        List<Player> players = new ArrayList<>();
        players.add(player);
        when(game.getPlayers()).thenReturn(players);
        
        character = new TestCharacter();
    }
    
    /**
     * Test the basic properties of AbstractCharacter
     */
    @Test
    public void testBasicProperties() {
        assertEquals(99, character.getRank());
        assertEquals("TestCharacter", character.getName());
        assertEquals("This is a test character for unit testing", character.getAbilityDescription());
    }
    
    /**
     * Test the killed state of a character
     */
    @Test
    public void testKilledState() {
        assertFalse(character.isKilled(), "Character should not be killed by default");
        
        character.setKilled(true);
        assertTrue(character.isKilled(), "Character should be killed after setKilled(true)");
        
        character.setKilled(false);
        assertFalse(character.isKilled(), "Character should not be killed after setKilled(false)");
    }
    
    /**
     * Test the robbed state of a character
     */
    @Test
    public void testRobbedState() {
        assertFalse(character.isRobbed(), "Character should not be robbed by default");
        
        character.setRobbed(true);
        assertTrue(character.isRobbed(), "Character should be robbed after setRobbed(true)");
        
        character.setRobbed(false);
        assertFalse(character.isRobbed(), "Character should not be robbed after setRobbed(false)");
    }
    
    /**
     * Test special ability success and failure scenarios
     */
    @Test
    public void testSpecialAbility() {
        // Test success scenario
        String[] successArgs = new String[] {"success"};
        assertTrue(character.useSpecialAbility(player, game, successArgs), "Special ability should succeed with correct args");
        
        // Test failure scenario
        String[] failArgs = new String[] {"fail"};
        assertFalse(character.useSpecialAbility(player, game, failArgs), "Special ability should fail with incorrect args");
        
        // Test null args
        assertFalse(character.useSpecialAbility(player, game, null), "Special ability should fail with null args");
        
        // Test empty args
        String[] emptyArgs = new String[0];
        assertFalse(character.useSpecialAbility(player, game, emptyArgs), "Special ability should fail with empty args");
    }
} 