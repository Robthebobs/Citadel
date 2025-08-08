package citadels.character;

import citadels.Game;
import citadels.cards.CharacterCard;
import citadels.config.GameConfig;
import citadels.player.Player;
import citadels.player.HumanPlayer;
import citadels.ui.GameUI;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Tests for the Assassin character class.
 */
public class AssassinTest {

    private Assassin assassin;
    private Game mockGame;
    private Player mockPlayer;
    private GameUI mockGameUI;
    private Character mockCharacter;

    /**
     * Setup for tests - creates necessary mocks and instances.
     */
    @BeforeEach
    public void setUp() {
        // Create mocks
        mockGame = mock(Game.class);
        mockPlayer = mock(Player.class);
        mockGameUI = mock(GameUI.class);
        mockCharacter = mock(Character.class);
        
        // Create the Assassin character
        assassin = new Assassin();
        
        // Set up common mock behaviors
        when(mockGame.getGameUI()).thenReturn(mockGameUI);
    }

    /**
     * Tests getting the name and ability description.
     */
    @Test
    public void testNameAndDescription() {
        assertEquals("Assassin", assassin.getName(), "Name should be Assassin");
        assertNotNull(assassin.getAbilityDescription(), "Ability description should not be null");
        assertTrue(assassin.getAbilityDescription().contains("kill"), 
                "Ability description should mention killing");
    }

    /**
     * Tests using the assassin's special ability to kill a character.
     */
    @Test
    public void testUseSpecialAbility() {
        // Set up character to assassinate (the Thief, rank 2)
        String[] args = {"2"}; // Rank 2 is Thief
        
        // Mock successful resolution of target character
        when(mockGame.getCharacter(2)).thenReturn(mockCharacter);
        
        // Execute ability
        boolean result = assassin.useSpecialAbility(mockPlayer, mockGame, args);
        
        // Verify the ability was successful
        assertTrue(result, "Assassin ability should return true for valid target");
        
        // Verify the character was killed
        verify(mockCharacter).setKilled(true);
        
        // Verify the message was displayed
        verify(mockGameUI).showMessage(anyString());
    }

    /**
     * Tests using the assassin's ability with invalid arguments.
     */
    @Test
    public void testUseSpecialAbilityWithInvalidArgs() {
        // Test with no args
        String[] emptyArgs = {};
        boolean emptyResult = assassin.useSpecialAbility(mockPlayer, mockGame, emptyArgs);
        assertFalse(emptyResult, "Assassin ability should fail with no arguments");
        
        // Test with non-numeric argument
        String[] nonNumericArgs = {"not-a-number"};
        boolean nonNumericResult = assassin.useSpecialAbility(mockPlayer, mockGame, nonNumericArgs);
        assertFalse(nonNumericResult, "Assassin ability should fail with non-numeric argument");
        verify(mockGameUI).showMessage(contains("Invalid"));
        
        // Test with invalid character rank (too low)
        String[] lowRankArgs = {"1"}; // Can't target self
        boolean lowRankResult = assassin.useSpecialAbility(mockPlayer, mockGame, lowRankArgs);
        assertFalse(lowRankResult, "Assassin ability should fail with rank 1 (self)");
        
        // Test with invalid character rank (too high)
        String[] highRankArgs = {"9"}; // No character with rank 9
        boolean highRankResult = assassin.useSpecialAbility(mockPlayer, mockGame, highRankArgs);
        assertFalse(highRankResult, "Assassin ability should fail with invalid character rank");
    }

    /**
     * Tests that the assassin ability works even if no character is found.
     */
    @Test
    public void testUseSpecialAbilityWithNoTarget() {
        // Set up a scenario where no target character is found
        when(mockGame.getCharacter(2)).thenReturn(null);
        
        // Try to assassinate a character that doesn't exist
        String[] args = {"2"};
        boolean result = assassin.useSpecialAbility(mockPlayer, mockGame, args);
        
        // Verify the ability was considered used (returns true) even if target not found
        assertTrue(result, "Assassin ability should return true even if target not found");
    }

    /**
     * Tests handling of human vs computer player messages.
     */
    @Test
    public void testPlayerTypeMessageDifference() {
        // Set up character to assassinate
        String[] args = {"2"};
        when(mockGame.getCharacter(2)).thenReturn(mockCharacter);
        when(mockGame.getCharacterName(2)).thenReturn("Thief");
        
        // Create a real human player for the test
        HumanPlayer humanPlayer = mock(HumanPlayer.class);
        
        // Use ability as human
        assassin.useSpecialAbility(humanPlayer, mockGame, args);
        
        // Verify human message
        verify(mockGameUI).showMessage(contains("You chose"));
        
        // Reset mocks
        reset(mockGameUI);
        
        // Set up for computer player
        List<Player> players = new ArrayList<>();
        players.add(mock(Player.class));
        players.add(mockPlayer);
        when(mockGame.getPlayers()).thenReturn(players);
        
        // Use ability as computer
        assassin.useSpecialAbility(mockPlayer, mockGame, args);
        
        // Verify computer message includes player number
        verify(mockGameUI).showMessage(contains("Player 2"));
    }
    
    /**
     * Tests getting the rank (number) of the Assassin.
     */
    @Test
    public void testGetNumber() {
        assertEquals(1, assassin.getNumber(), "Assassin's number should be 1");
    }

    /**
     * Tests that beginTurn and endTurn methods exist but don't do anything special.
     */
    @Test
    public void testTurnMethods() {
        // These methods should exist but not throw exceptions
        assassin.beginTurn(mockPlayer, mockGame);
        assassin.endTurn(mockPlayer, mockGame);
        
        // No verification needed as these methods don't do anything for Assassin
    }
} 