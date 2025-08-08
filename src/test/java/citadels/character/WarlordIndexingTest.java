package citadels.character;

import citadels.Game;
import citadels.cards.DistrictCard;
import citadels.player.Player;
import citadels.player.HumanPlayer;
import citadels.player.ComputerPlayer;
import citadels.ui.GameUI;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Tests specifically for the Warlord's ability indexing.
 * Ensures that player and district indices are properly handled.
 */
public class WarlordIndexingTest {
    
    private Game game;
    private Player warlordPlayer;
    private Player targetPlayer1;
    private Player targetPlayer2;
    private Warlord warlord;
    private GameUI gameUI;
    private List<Player> players;
    
    @BeforeEach
    public void setup() {
        game = mock(Game.class);
        gameUI = mock(GameUI.class);
        when(game.getGameUI()).thenReturn(gameUI);
        
        // Create players
        warlordPlayer = new HumanPlayer(1);
        warlordPlayer.addGold(10); // Give player enough gold for tests
        
        targetPlayer1 = new HumanPlayer(2);
        targetPlayer2 = new HumanPlayer(3);
        
        players = new ArrayList<>();
        players.add(warlordPlayer);
        players.add(targetPlayer1);
        players.add(targetPlayer2);
        
        when(game.getPlayers()).thenReturn(players);
        
        // Setup districts for target players
        targetPlayer1.getCity().add(new DistrictCard("Castle", DistrictCard.Color.YELLOW, 4));
        targetPlayer1.getCity().add(new DistrictCard("Watchtower", DistrictCard.Color.RED, 3));
        
        targetPlayer2.getCity().add(new DistrictCard("Temple", DistrictCard.Color.BLUE, 2));
        targetPlayer2.getCity().add(new DistrictCard("Market", DistrictCard.Color.GREEN, 2));
        targetPlayer2.getCity().add(new DistrictCard("Harbor", DistrictCard.Color.GREEN, 4));
        
        warlord = new Warlord();
    }
    
    /**
     * Test that the Warlord properly handles 1-indexed player and district inputs
     */
    @Test
    public void testOneIndexedPlayerAndDistrict() {
        // Mock the canDestroyDistrict method to return valid costs
        when(game.canDestroyDistrict(eq(warlordPlayer), eq(targetPlayer1), any(DistrictCard.class))).thenReturn(3);
        when(game.canDestroyDistrict(eq(warlordPlayer), eq(targetPlayer2), any(DistrictCard.class))).thenReturn(3);
        
        // Using player 2, district 1 (Castle)
        boolean result = warlord.useSpecialAbility(warlordPlayer, game, new String[]{"2", "1"});
        
        // Verify success and district removed
        assertTrue(result, "Ability should succeed");
        assertEquals(1, targetPlayer1.getCity().size(), "Target should have 1 district left");
        assertEquals("Watchtower", targetPlayer1.getCity().get(0).getName(), "Watchtower should remain");
        
        // Using player 3, district 3 (Harbor)
        result = warlord.useSpecialAbility(warlordPlayer, game, new String[]{"3", "3"});
        
        // Verify success and district removed
        assertTrue(result, "Ability should succeed");
        assertEquals(2, targetPlayer2.getCity().size(), "Target should have 2 districts left");
        assertEquals("Temple", targetPlayer2.getCity().get(0).getName(), "Temple should remain");
        assertEquals("Market", targetPlayer2.getCity().get(1).getName(), "Market should remain");
    }
    
    /**
     * Test that the Warlord handles edge cases like last district in city
     */
    @Test
    public void testDestroyLastDistrict() {
        // First remove all but one district
        targetPlayer1.getCity().clear();
        targetPlayer1.getCity().add(new DistrictCard("Manor", DistrictCard.Color.YELLOW, 3));
        
        // Mock the canDestroyDistrict method to return valid cost
        when(game.canDestroyDistrict(eq(warlordPlayer), eq(targetPlayer1), any(DistrictCard.class))).thenReturn(2);
        
        // Try to destroy the last district
        boolean result = warlord.useSpecialAbility(warlordPlayer, game, new String[]{"2", "1"});
        
        // Verify success and district removed
        assertTrue(result, "Ability should succeed");
        assertEquals(0, targetPlayer1.getCity().size(), "Target should have no districts left");
    }
    
    /**
     * Test that the Warlord properly handles invalid district indices
     */
    @Test
    public void testInvalidDistrictIndex() {
        // Try to destroy district 0 (invalid)
        boolean result = warlord.useSpecialAbility(warlordPlayer, game, new String[]{"2", "0"});
        
        // Verify failure
        assertFalse(result, "Ability should fail with invalid district index");
        assertEquals(2, targetPlayer1.getCity().size(), "Target should still have 2 districts");
        
        // Try to destroy district 3 (out of bounds)
        result = warlord.useSpecialAbility(warlordPlayer, game, new String[]{"2", "3"});
        
        // Verify failure
        assertFalse(result, "Ability should fail with out of bounds district index");
        assertEquals(2, targetPlayer1.getCity().size(), "Target should still have 2 districts");
    }
    
    /**
     * Test that the Warlord properly handles computer player use case
     */
    @Test
    public void testComputerPlayerUseCase() {
        // Create a computer player
        ComputerPlayer computerWarlord = spy(new ComputerPlayer(4));
        computerWarlord.addGold(10);
        players.add(computerWarlord);
        
        // Mock the canDestroyDistrict method to return valid cost
        when(game.canDestroyDistrict(eq(computerWarlord), eq(targetPlayer2), any(DistrictCard.class))).thenReturn(1);
        
        // Test ability execution with computer player (should use 1-indexed values)
        boolean result = warlord.useSpecialAbility(computerWarlord, game, new String[]{"3", "2"});
        
        // Verify success and district removed
        assertTrue(result, "Ability should succeed with computer player");
        assertEquals(2, targetPlayer2.getCity().size(), "Target should have 2 districts left");
        
        // Verify some message was shown about destroying a district
        verify(gameUI).showMessage(contains("destroyed"));
    }
    
    /**
     * Test that the Warlord properly calculates destruction cost
     */
    @Test
    public void testDestructionCost() {
        // Reset warlord player's gold
        warlordPlayer.removeGold(warlordPlayer.getGold());
        warlordPlayer.addGold(5);
        
        // Mock the canDestroyDistrict method for Castle (cost 4-1=3)
        when(game.canDestroyDistrict(eq(warlordPlayer), eq(targetPlayer1), any(DistrictCard.class))).thenReturn(3);
        
        // Try to destroy a district that costs 4 (Castle) - should cost 3 gold
        boolean result = warlord.useSpecialAbility(warlordPlayer, game, new String[]{"2", "1"});
        
        // Verify success and gold deducted
        assertTrue(result, "Ability should succeed");
        assertEquals(2, warlordPlayer.getGold(), "Player should have 2 gold left");
        
        // Mock the canDestroyDistrict method for Temple (cost 2-1=1)
        when(game.canDestroyDistrict(eq(warlordPlayer), eq(targetPlayer2), any(DistrictCard.class))).thenReturn(1);
        
        // Try to destroy a district that costs 2 (Temple) with remaining gold
        result = warlord.useSpecialAbility(warlordPlayer, game, new String[]{"3", "1"});
        
        // Verify success and gold deducted
        assertTrue(result, "Ability should succeed");
        assertEquals(1, warlordPlayer.getGold(), "Player should have 1 gold left");
        
        // Mock the canDestroyDistrict method for Harbor (not enough gold)
        when(game.canDestroyDistrict(eq(warlordPlayer), eq(targetPlayer2), any(DistrictCard.class))).thenReturn(-1);
        
        // Try to destroy a district that costs 4 (Harbor) - not enough gold
        result = warlord.useSpecialAbility(warlordPlayer, game, new String[]{"3", "2"});
        
        // Verify failure
        assertFalse(result, "Ability should fail due to insufficient gold");
        assertEquals(1, warlordPlayer.getGold(), "Player should still have 1 gold");
    }
} 