package citadels.character;

import citadels.Game;
import citadels.cards.CharacterCard;
import citadels.player.Player;
import citadels.player.HumanPlayer;
import citadels.player.ComputerPlayer;
import citadels.ui.GameUI;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.*;

/**
 * Comprehensive tests for the Thief character class focusing on branch coverage
 */
public class ThiefComprehensiveTest {
    
    private Game game;
    private Player humanPlayer;
    private Player computerPlayer;
    private Thief thief;
    private GameUI gameUI;
    private List<Player> players;
    private Character targetCharacter;
    
    @BeforeEach
    public void setup() {
        // Mock the game and UI
        gameUI = mock(GameUI.class);
        game = mock(Game.class);
        when(game.getGameUI()).thenReturn(gameUI);
        
        // Set up players
        players = new ArrayList<>();
        humanPlayer = new HumanPlayer(1);
        humanPlayer.setName("Player1");
        
        computerPlayer = new ComputerPlayer(2);
        computerPlayer.setName("Player2");
        
        players.add(humanPlayer);
        players.add(computerPlayer);
        
        when(game.getPlayers()).thenReturn(players);
        
        // Create thief
        thief = new Thief();
        humanPlayer.setActiveCharacter(thief);
        
        // Mock character retrieval from game
        targetCharacter = mock(Character.class);
        when(targetCharacter.getRank()).thenReturn(3);
        when(targetCharacter.getName()).thenReturn("Magician");
        when(game.getCharacter(3)).thenReturn(targetCharacter);
        when(game.getCharacterName(3)).thenReturn("Magician");
    }
    
    /**
     * Test the beginTurn method which is currently uncovered
     */
    @Test
    public void testBeginTurn() {
        thief.beginTurn(humanPlayer, game);
        
        // No specific assertions needed as this method is empty,
        // but we need to execute it for coverage
    }
    
    /**
     * Test the endTurn method which is currently uncovered
     */
    @Test
    public void testEndTurn() {
        thief.endTurn(humanPlayer, game);
        
        // No specific assertions needed as this method is empty,
        // but we need to execute it for coverage
    }
    
    /**
     * Test the getTargetRank method which is currently uncovered
     */
    @Test
    public void testGetTargetRank() {
        int targetRank = thief.getTargetRank();
        assertEquals(-1, targetRank, "Default target rank should be -1 (no target)");
        
        // Set a target and check again
        thief.useSpecialAbility(humanPlayer, game, new String[]{"3"});
        assertEquals(3, thief.getTargetRank(), "Target rank should be 3 after setting target");
    }
    
    /**
     * Test the useAbility method which is currently uncovered
     */
    @Test
    public void testUseAbility() {
        thief.useAbility(game);
        
        // Verify method is executed for coverage
    }
    
    /**
     * Test that useSpecialAbility handles the case when args is empty
     */
    @Test
    public void testUseSpecialAbilityWithEmptyArgs() {
        String[] args = new String[] {};
        
        boolean result = thief.useSpecialAbility(humanPlayer, game, args);
        
        assertFalse(result, "Should return false when args array is empty");
    }
    
    /**
     * Test that useSpecialAbility handles null target character (branch coverage)
     */
    @Test
    public void testUseSpecialAbilityWithNullTargetCharacter() {
        // Mock the getCharacter method to return null for rank 4
        when(game.getCharacter(4)).thenReturn(null);
        when(game.getCharacterName(4)).thenReturn("King");
        
        String[] args = new String[] {"4"};
        
        boolean result = thief.useSpecialAbility(humanPlayer, game, args);
        
        assertTrue(result, "Should return true when target character is null (still counts as used)");
    }
    
    /**
     * Test that useSpecialAbility handles targeting Assassin
     */
    @Test
    public void testUseSpecialAbilityTargetingAssassin() {
        String[] args = new String[] {"1"};
        
        boolean result = thief.useSpecialAbility(humanPlayer, game, args);
        
        // Should fail because rank 1 is out of valid range (3-8)
        assertFalse(result, "Should return false when targeting a character with rank < 3");
        verify(gameUI).showMessage("You must choose a character with rank 3-8.");
    }
    
    /**
     * Test that useSpecialAbility handles targeting a killed character
     */
    @Test
    public void testUseSpecialAbilityTargetingKilledCharacter() {
        // Set the target character as killed
        when(targetCharacter.isKilled()).thenReturn(true);
        
        String[] args = new String[] {"3"};
        
        boolean result = thief.useSpecialAbility(humanPlayer, game, args);
        
        assertFalse(result, "Should return false when targeting a killed character");
        verify(gameUI).showMessage("The Thief cannot target a character that has been killed.");
    }
    
    /**
     * Test that useSpecialAbility handles computer player correctly
     */
    @Test
    public void testUseSpecialAbilityWithComputerPlayer() {
        String[] args = new String[] {"3"};
        
        boolean result = thief.useSpecialAbility(computerPlayer, game, args);
        
        assertTrue(result, "Should return true for successful theft by computer player");
        verify(targetCharacter).setRobbed(true);
        
        int playerIndex = players.indexOf(computerPlayer) + 1;
        verify(gameUI).showMessage("Player " + playerIndex + " chose to steal from the Magician");
    }
    
    /**
     * Test that useSpecialAbility handles invalid numeric input
     */
    @Test
    public void testUseSpecialAbilityWithInvalidNumericInput() {
        String[] args = new String[] {"abc"};
        
        boolean result = thief.useSpecialAbility(humanPlayer, game, args);
        
        assertFalse(result, "Should return false when input cannot be parsed as a number");
        verify(gameUI).showMessage("Invalid character rank.");
    }
    
    /**
     * Test that getNumber returns correct value
     */
    @Test
    public void testGetNumber() {
        assertEquals(2, thief.getNumber(), "Thief should have rank 2");
    }
} 