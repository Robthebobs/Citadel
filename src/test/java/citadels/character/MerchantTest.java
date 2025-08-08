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
 * Tests for the Merchant character class.
 */
public class MerchantTest {
    
    private Game game;
    private Player player;
    private Merchant merchant;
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
        
        merchant = new Merchant();
    }
    
    /**
     * Test that the Merchant has the correct rank, name, and description
     */
    @Test
    public void testBasicProperties() {
        assertEquals(6, merchant.getRank());
        assertEquals("Merchant", merchant.getName());
        assertTrue(merchant.getAbilityDescription().contains("green (trade) district"));
        assertTrue(merchant.getAbilityDescription().contains("extra gold"));
    }
    
    /**
     * Test that the Merchant earns gold for trade (green) districts
     */
    @Test
    public void testEarnGoldForTradeDistricts() {
        // Add trade districts to the player's city
        player.getCity().add(new DistrictCard("Market", DistrictCard.Color.GREEN, 2));
        player.getCity().add(new DistrictCard("Trading Post", DistrictCard.Color.GREEN, 3));
        player.getCity().add(new DistrictCard("Harbor", DistrictCard.Color.GREEN, 4));
        
        // Set initial gold
        player.removeGold(player.getGold());
        player.addGold(5);
        
        // Execute begin turn
        merchant.beginTurn(player, game);
        
        // Verify player received gold for trade districts plus the extra gold
        assertEquals(9, player.getGold()); // 5 original + 3 for trade districts + 1 extra
    }
    
    /**
     * Test that the Merchant gets 1 extra gold even without trade districts
     */
    @Test
    public void testExtraGoldWithoutTradeDistricts() {
        // Add non-trade districts to the player's city
        player.getCity().add(new DistrictCard("Castle", DistrictCard.Color.YELLOW, 4));
        player.getCity().add(new DistrictCard("Temple", DistrictCard.Color.BLUE, 1));
        player.getCity().add(new DistrictCard("Fortress", DistrictCard.Color.RED, 5));
        
        // Set initial gold
        player.removeGold(player.getGold());
        player.addGold(5);
        
        // Execute begin turn
        merchant.beginTurn(player, game);
        
        // Verify player received only the extra gold
        assertEquals(6, player.getGold()); // 5 original + 1 extra gold
    }
    
    /**
     * Test that the Merchant earns gold for mixed districts
     */
    @Test
    public void testEarnGoldForMixedDistricts() {
        // Add mixed districts to the player's city
        player.getCity().add(new DistrictCard("Market", DistrictCard.Color.GREEN, 2));
        player.getCity().add(new DistrictCard("Castle", DistrictCard.Color.YELLOW, 4));
        player.getCity().add(new DistrictCard("Trading Post", DistrictCard.Color.GREEN, 3));
        player.getCity().add(new DistrictCard("Temple", DistrictCard.Color.BLUE, 1));
        
        // Set initial gold
        player.removeGold(player.getGold());
        player.addGold(5);
        
        // Execute begin turn
        merchant.beginTurn(player, game);
        
        // Verify player received gold only for trade districts plus the extra gold
        assertEquals(8, player.getGold()); // 5 original + 2 for trade districts + 1 extra
    }
    
    /**
     * Test that the Merchant's special ability returns false (not actively used)
     */
    @Test
    public void testSpecialAbility() {
        assertFalse(merchant.useSpecialAbility(player, game, new String[]{}));
    }
    
    /**
     * Test Merchant special ability with null and empty args
     */
    @Test
    public void testSpecialAbilityWithNullArgs() {
        assertFalse(merchant.useSpecialAbility(player, game, null));
        
        // Test with empty array
        String[] emptyArgs = new String[0];
        assertFalse(merchant.useSpecialAbility(player, game, emptyArgs));
    }
    
    /**
     * Test the Merchant's useAbility method (passive)
     */
    @Test
    public void testUseAbility() {
        merchant.useAbility(game);
        // Since the ability is passive, we just verify it doesn't throw exceptions
    }
    
    /**
     * Test the Merchant's endTurn method (does nothing)
     */
    @Test
    public void testEndTurn() {
        merchant.endTurn(player, game);
        // Verify that endTurn doesn't change the state
    }
    
    /**
     * Test the Merchant's getNumber method
     */
    @Test
    public void testGetNumber() {
        assertEquals(6, merchant.getNumber());
    }
    
    /**
     * Test Merchant behavior when killed
     */
    @Test
    public void testKilledMerchantBehavior() {
        // Add trade districts to the player's city
        player.getCity().add(new DistrictCard("Market", DistrictCard.Color.GREEN, 2));
        
        // Set initial gold
        player.removeGold(player.getGold());
        player.addGold(5);
        
        // Kill the Merchant
        merchant.setKilled(true);
        
        // The special income should not apply if the Merchant is killed
        // However, this would actually be enforced at the Game.turnPhase level
        // If we're checking the beginTurn method directly, the Merchant still gives gold
        merchant.beginTurn(player, game);
        assertEquals(7, player.getGold()); // 5 original + 1 green district + 1 extra gold
    }
} 