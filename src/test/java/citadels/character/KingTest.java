package citadels.character;

import citadels.Game;
import citadels.cards.DistrictCard;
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
 * Tests for the King character class.
 */
public class KingTest {
    
    private Game game;
    private Player player;
    private King king;
    private GameUI gameUI;
    
    @BeforeEach
    public void setup() {
        game = mock(Game.class);
        gameUI = mock(GameUI.class);
        when(game.getGameUI()).thenReturn(gameUI);
        
        player = new HumanPlayer(1);
        
        List<Player> players = new ArrayList<>();
        players.add(player);
        when(game.getPlayers()).thenReturn(players);
        
        king = new King();
    }
    
    /**
     * Test that the King has the correct rank, name, and description
     */
    @Test
    public void testBasicProperties() {
        assertEquals(4, king.getRank());
        assertEquals("King", king.getName());
        assertTrue(king.getAbilityDescription().contains("noble"));
        assertTrue(king.getAbilityDescription().contains("crown"));
    }
    
    /**
     * Test that the King earns gold for noble (yellow) districts
     */
    @Test
    public void testEarnGoldForNobleDistricts() {
        // Add noble districts to the player's city
        player.getCity().add(new DistrictCard("Manor", DistrictCard.Color.YELLOW, 3));
        player.getCity().add(new DistrictCard("Castle", DistrictCard.Color.YELLOW, 4));
        player.getCity().add(new DistrictCard("Palace", DistrictCard.Color.YELLOW, 5));
        
        // Set initial gold
        player.removeGold(player.getGold());
        player.addGold(5);
        
        // Execute begin turn
        king.beginTurn(player, game);
        
        // Verify player received gold for noble districts
        assertEquals(8, player.getGold()); // 5 original + 3 for noble districts
    }
    
    /**
     * Test that the King does not earn gold for non-noble districts
     */
    @Test
    public void testNoGoldForNonNobleDistricts() {
        // Add non-noble districts to the player's city
        player.getCity().add(new DistrictCard("Fortress", DistrictCard.Color.RED, 5));
        player.getCity().add(new DistrictCard("Market", DistrictCard.Color.GREEN, 2));
        player.getCity().add(new DistrictCard("Temple", DistrictCard.Color.BLUE, 1));
        
        // Set initial gold
        player.removeGold(player.getGold());
        player.addGold(5);
        
        // Execute begin turn
        king.beginTurn(player, game);
        
        // Verify player did not receive additional gold
        assertEquals(5, player.getGold()); // Still 5, no change
    }
    
    /**
     * Test that the King earns gold for mixed districts
     */
    @Test
    public void testEarnGoldForMixedDistricts() {
        // Add mixed districts to the player's city
        player.getCity().add(new DistrictCard("Manor", DistrictCard.Color.YELLOW, 3));
        player.getCity().add(new DistrictCard("Market", DistrictCard.Color.GREEN, 2));
        player.getCity().add(new DistrictCard("Castle", DistrictCard.Color.YELLOW, 4));
        player.getCity().add(new DistrictCard("Fortress", DistrictCard.Color.RED, 5));
        
        // Set initial gold
        player.removeGold(player.getGold());
        player.addGold(5);
        
        // Execute begin turn
        king.beginTurn(player, game);
        
        // Verify player received gold only for noble districts
        assertEquals(7, player.getGold()); // 5 original + 2 for noble districts
    }
    
    /**
     * Test that the King's special ability returns false (not actively used)
     */
    @Test
    public void testSpecialAbility() {
        assertFalse(king.useSpecialAbility(player, game, new String[]{}));
        verify(gameUI).showMessage(contains("The King's ability is passive"));
    }
    
    /**
     * Test the King's getNumber method
     */
    @Test
    public void testGetNumber() {
        assertEquals(4, king.getNumber());
    }
    
    /**
     * Test that the crown is handled in the Game class, not in the King class
     */
    @Test
    public void testCrownHandling() {
        // Crown handling is done in Game.turnPhase, not in King.beginTurn
        // This test is just checking that the King mentions the crown in its description
        assertTrue(king.getAbilityDescription().contains("crown token"));
    }
} 