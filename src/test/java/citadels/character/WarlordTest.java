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
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Tests for the Warlord character class.
 */
public class WarlordTest {
    
    private Game game;
    private Player player;
    private Warlord warlord;
    private GameUI gameUI;
    
    @BeforeEach
    public void setup() {
        game = mock(Game.class);
        gameUI = mock(GameUI.class);
        when(game.getGameUI()).thenReturn(gameUI);
        
        player = new HumanPlayer(1);
        player.addGold(10); // Give player enough gold for tests
        
        List<Player> players = new ArrayList<>();
        players.add(player);
        when(game.getPlayers()).thenReturn(players);
        
        warlord = new Warlord();
    }
    
    /**
     * Test that the Warlord has the correct rank, name, and description
     */
    @Test
    public void testBasicProperties() {
        assertEquals(8, warlord.getRank());
        assertEquals("Warlord", warlord.getName());
        assertTrue(warlord.getAbilityDescription().contains("destroy a district"));
    }
    
    /**
     * Test that the Warlord can destroy a district
     */
    @Test
    public void testDestroyDistrict() {
        // Setup player to target
        Player targetPlayer = new HumanPlayer(2);
        List<Player> players = new ArrayList<>();
        players.add(player);
        players.add(targetPlayer);
        when(game.getPlayers()).thenReturn(players);
        
        // Setup district to destroy
        DistrictCard district = new DistrictCard("TestDistrict", DistrictCard.Color.RED, 1);
        targetPlayer.getCity().add(district);
        
        // Execute ability
        assertTrue(warlord.useSpecialAbility(player, game, new String[]{"2", "1"}));
        
        // Verify district was destroyed
        assertEquals(0, targetPlayer.getCity().size());
        verify(gameUI).showMessage(contains("destroyed"));
    }
    
    /**
     * Test that the Warlord cannot destroy a district if the player doesn't have enough gold
     */
    @Test
    public void testCannotDestroyDistrictWithoutGold() {
        // Setup player with no gold
        player.removeGold(player.getGold()); // Ensure player has 0 gold
        
        // Setup player to target
        Player targetPlayer = new HumanPlayer(2);
        List<Player> players = new ArrayList<>();
        players.add(player);
        players.add(targetPlayer);
        when(game.getPlayers()).thenReturn(players);
        
        // Setup expensive district to destroy
        DistrictCard district = new DistrictCard("TestDistrict", DistrictCard.Color.RED, 5);
        targetPlayer.getCity().add(district);
        
        // Mock the canDestroyDistrict method to return -1 (not enough gold)
        when(game.canDestroyDistrict(eq(player), eq(targetPlayer), any(DistrictCard.class))).thenReturn(-1);
        
        // Execute ability
        assertFalse(warlord.useSpecialAbility(player, game, new String[]{"2", "1"}));
        
        // Verify district was not destroyed
        assertEquals(1, targetPlayer.getCity().size());
        // The message is shown by Game.canDestroyDistrict, not by the Warlord class
    }
    
    /**
     * Test that the Warlord gets gold for military districts
     */
    @Test
    public void testGoldForMilitaryDistricts() {
        // Add military districts to the player's city
        player.getCity().add(new DistrictCard("Fortress", DistrictCard.Color.RED, 5));
        player.getCity().add(new DistrictCard("Watchtower", DistrictCard.Color.RED, 3));
        
        // Set initial gold
        player.removeGold(player.getGold());
        player.addGold(5);
        
        // Execute begin turn
        warlord.beginTurn(player, game);
        
        // Verify player received gold for military districts
        assertEquals(7, player.getGold()); // 5 original + 2 for military districts
    }
    
    /**
     * Test that the Warlord cannot destroy a district if he is killed
     */
    @Test
    public void testCannotDestroyWhenKilled() {
        // Kill the Warlord
        warlord.setKilled(true);
        
        // Setup player to target
        Player targetPlayer = new HumanPlayer(2);
        DistrictCard district = new DistrictCard("TestDistrict", DistrictCard.Color.RED, 1);
        targetPlayer.getCity().add(district);
        
        List<Player> players = new ArrayList<>();
        players.add(player);
        players.add(targetPlayer);
        when(game.getPlayers()).thenReturn(players);
        
        // Execute ability
        assertFalse(warlord.useSpecialAbility(player, game, new String[]{"2", "1"}));
        
        // Verify message
        verify(gameUI).showMessage(contains("dead"));
    }
    
    /**
     * Test using the ability with invalid arguments
     */
    @Test
    public void testUseSpecialAbilityWithInvalidArgs() {
        // Test with no arguments
        assertFalse(warlord.useSpecialAbility(player, game, new String[]{}));
        
        // Test with only one argument
        assertFalse(warlord.useSpecialAbility(player, game, new String[]{"1"}));
        
        // Test with non-numeric arguments
        assertFalse(warlord.useSpecialAbility(player, game, new String[]{"abc", "def"}));
        
        // Test with out-of-range player index
        assertFalse(warlord.useSpecialAbility(player, game, new String[]{"99", "1"}));
        
        // Test with out-of-range district index
        Player targetPlayer = new HumanPlayer(2);
        targetPlayer.getCity().add(new DistrictCard("TestDistrict", DistrictCard.Color.RED, 1));
        List<Player> players = new ArrayList<>();
        players.add(player);
        players.add(targetPlayer);
        when(game.getPlayers()).thenReturn(players);
        
        assertFalse(warlord.useSpecialAbility(player, game, new String[]{"2", "99"}));
    }
    
    /**
     * Test that the player loses gold when using the Warlord's ability
     */
    @Test
    public void testDestroyDistrictReducesGold() {
        // Setup player to target
        Player targetPlayer = new HumanPlayer(2);
        List<Player> players = new ArrayList<>();
        players.add(player);
        players.add(targetPlayer);
        when(game.getPlayers()).thenReturn(players);
        
        // Setup district to destroy with cost 3
        DistrictCard district = new DistrictCard("TestDistrict", DistrictCard.Color.RED, 3);
        targetPlayer.getCity().add(district);
        
        // Set initial gold
        player.removeGold(player.getGold());
        player.addGold(5);
        
        // Mock the canDestroyDistrict method to return the cost of destruction (2)
        when(game.canDestroyDistrict(eq(player), eq(targetPlayer), any(DistrictCard.class))).thenReturn(2);
        
        // Execute ability (destruction cost should be 3-1 = 2)
        assertTrue(warlord.useSpecialAbility(player, game, new String[]{"2", "1"}));
        
        // Verify player lost the right amount of gold
        assertEquals(3, player.getGold()); // 5 original - 2 for destruction
    }
} 