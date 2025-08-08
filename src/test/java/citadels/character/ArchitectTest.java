package citadels.character;

import citadels.Game;
import citadels.cards.Deck;
import citadels.cards.DistrictCard;
import citadels.player.Player;
import citadels.player.HumanPlayer;
import citadels.ui.GameUI;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class ArchitectTest {
    
    private Game game;
    private Player player;
    private Architect architect;
    private Deck<DistrictCard> districtDeck;
    
    @BeforeEach
    public void setup() {
        game = Mockito.mock(Game.class);
        GameUI gameUI = Mockito.mock(GameUI.class);
        districtDeck = Mockito.mock(Deck.class);
        
        when(game.getGameUI()).thenReturn(gameUI);
        when(game.getDistrictDeck()).thenReturn(districtDeck);
        
        ArrayList<Player> players = new ArrayList<>();
        player = new HumanPlayer(1);
        players.add(player);
        when(game.getPlayers()).thenReturn(players);
        
        architect = new Architect();
    }
    
    /**
     * Test that the Architect has the correct rank, name, and description
     */
    @Test
    public void testBasicProperties() {
        assertEquals(7, architect.getRank());
        assertEquals("Architect", architect.getName());
        assertTrue(architect.getAbilityDescription().contains("Gains two extra district cards"));
        assertTrue(architect.getAbilityDescription().contains("Can build up to 3 districts"));
    }
    
    /**
     * Test that the Architect's turn behavior correctly draws extra cards
     */
    @Test
    public void testBeginTurn() {
        // Setup mock deck to return cards
        DistrictCard card1 = new DistrictCard("Test1", DistrictCard.Color.YELLOW, 1);
        DistrictCard card2 = new DistrictCard("Test2", DistrictCard.Color.YELLOW, 2);
        
        when(districtDeck.draw()).thenReturn(card1).thenReturn(card2);
        
        // Execute turn behavior
        architect.beginTurn(player, game);
        
        // Verify player received 2 cards
        assertEquals(2, player.getHand().size());
        verify(districtDeck, times(2)).draw();
    }
    
    /**
     * Test the edge case where the deck has fewer than 2 cards
     */
    @Test
    public void testBeginTurnWithInsufficientCards() {
        // Setup mock deck to return one card and then null
        DistrictCard card1 = new DistrictCard("Test1", DistrictCard.Color.YELLOW, 1);
        
        when(districtDeck.draw()).thenReturn(card1).thenReturn(null);
        
        // Execute turn behavior
        architect.beginTurn(player, game);
        
        // Verify player received only 1 card
        assertEquals(1, player.getHand().size());
        verify(districtDeck, times(2)).draw();
    }
    
    /**
     * Test that the Architect can build up to 3 districts in a turn
     */
    @Test
    public void testMaxDistrictsPerTurn() {
        assertEquals(3, architect.getMaxDistrictsPerTurn());
    }
    
    /**
     * Test district building tracking
     */
    @Test
    public void testDistrictBuiltTracking() {
        assertEquals(0, architect.getDistrictsBuilt());
        
        architect.districtBuilt();
        assertEquals(1, architect.getDistrictsBuilt());
        assertTrue(architect.canBuildMoreDistricts());
        
        architect.districtBuilt();
        assertEquals(2, architect.getDistrictsBuilt());
        assertTrue(architect.canBuildMoreDistricts());
        
        architect.districtBuilt();
        assertEquals(3, architect.getDistrictsBuilt());
        assertFalse(architect.canBuildMoreDistricts());
    }
    
    /**
     * Test that the special ability of the Architect returns false (not actively used)
     */
    @Test
    public void testSpecialAbility() {
        assertFalse(architect.useSpecialAbility(player, game, new String[]{}));
    }
    
    /**
     * Test that the turn end resets the districts built counter
     */
    @Test
    public void testEndTurn() {
        architect.districtBuilt();
        architect.districtBuilt();
        assertEquals(2, architect.getDistrictsBuilt());
        
        architect.endTurn(player, game);
        assertEquals(0, architect.getDistrictsBuilt());
    }
} 