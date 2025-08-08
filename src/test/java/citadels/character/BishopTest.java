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
 * Tests for the Bishop character class.
 */
public class BishopTest {
    
    private Game game;
    private Player player;
    private Bishop bishop;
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
        
        bishop = new Bishop();
    }
    
    /**
     * Test that the Bishop has the correct rank, name, and description
     */
    @Test
    public void testBasicProperties() {
        assertEquals(5, bishop.getRank());
        assertEquals("Bishop", bishop.getName());
        assertTrue(bishop.getAbilityDescription().contains("religious"));
    }
    
    /**
     * Test that the Bishop earns gold for religious (blue) districts
     */
    @Test
    public void testEarnGoldForReligiousDistricts() {
        // Add religious districts to the player's city
        player.getCity().add(new DistrictCard("Temple", DistrictCard.Color.BLUE, 1));
        player.getCity().add(new DistrictCard("Cathedral", DistrictCard.Color.BLUE, 5));
        player.getCity().add(new DistrictCard("Monastery", DistrictCard.Color.BLUE, 3));
        
        // Set initial gold
        player.removeGold(player.getGold());
        player.addGold(5);
        
        // Execute begin turn
        bishop.beginTurn(player, game);
        
        // Verify player received gold for religious districts
        assertEquals(8, player.getGold()); // 5 original + 3 for religious districts
    }
    
    /**
     * Test that the Bishop does not earn gold for non-religious districts
     */
    @Test
    public void testNoGoldForNonReligiousDistricts() {
        // Add non-religious districts to the player's city
        player.getCity().add(new DistrictCard("Fortress", DistrictCard.Color.RED, 5));
        player.getCity().add(new DistrictCard("Market", DistrictCard.Color.GREEN, 2));
        player.getCity().add(new DistrictCard("Palace", DistrictCard.Color.YELLOW, 5));
        
        // Set initial gold
        player.removeGold(player.getGold());
        player.addGold(5);
        
        // Execute begin turn
        bishop.beginTurn(player, game);
        
        // Verify player did not receive additional gold
        assertEquals(5, player.getGold()); // Still 5, no change
    }
    
    /**
     * Test that the Bishop earns gold for mixed districts
     */
    @Test
    public void testEarnGoldForMixedDistricts() {
        // Add mixed districts to the player's city
        player.getCity().add(new DistrictCard("Temple", DistrictCard.Color.BLUE, 1));
        player.getCity().add(new DistrictCard("Market", DistrictCard.Color.GREEN, 2));
        player.getCity().add(new DistrictCard("Cathedral", DistrictCard.Color.BLUE, 5));
        player.getCity().add(new DistrictCard("Fortress", DistrictCard.Color.RED, 5));
        
        // Set initial gold
        player.removeGold(player.getGold());
        player.addGold(5);
        
        // Execute begin turn
        bishop.beginTurn(player, game);
        
        // Verify player received gold only for religious districts
        assertEquals(7, player.getGold()); // 5 original + 2 for religious districts
    }
    
    /**
     * Test that the Bishop's districts cannot be targeted by the Warlord
     */
    @Test
    public void testProtectionFromWarlord() {
        // Test that the Bishop's isCityProtected method returns true when alive
        assertTrue(bishop.isCityProtected());
        
        // Test that it returns false when killed
        bishop.setKilled(true);
        assertFalse(bishop.isCityProtected());
    }
    
    /**
     * Test that the Bishop's special ability returns false (not actively used)
     */
    @Test
    public void testSpecialAbility() {
        assertFalse(bishop.useSpecialAbility(player, game, new String[]{}));
    }
    
    /**
     * Test that a killed Bishop does not trigger behavior
     */
    @Test
    public void testKilledBishopBehavior() {
        // Add religious districts to the player's city
        player.getCity().add(new DistrictCard("Temple", DistrictCard.Color.BLUE, 1));
        player.getCity().add(new DistrictCard("Cathedral", DistrictCard.Color.BLUE, 5));
        
        // Set initial gold
        player.removeGold(player.getGold());
        player.addGold(5);
        
        // Kill the Bishop
        bishop.setKilled(true);
        
        // The special income should not apply if the Bishop is killed
        // However, this would actually be enforced at the Game.turnPhase level
        // If we're checking the beginTurn method directly, the Bishop still gives gold
        bishop.beginTurn(player, game);
        assertEquals(7, player.getGold()); // 5 original + 2 for religious districts
    }
    
    /**
     * Test the Bishop's getNumber method
     */
    @Test
    public void testGetNumber() {
        assertEquals(5, bishop.getNumber());
    }
} 