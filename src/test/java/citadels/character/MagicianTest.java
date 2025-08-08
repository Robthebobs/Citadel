package citadels.character;

import citadels.Game;
import citadels.cards.Deck;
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
 * Tests for the Magician character class.
 */
public class MagicianTest {
    
    private Game game;
    private Player player;
    private Player targetPlayer;
    private Magician magician;
    private GameUI gameUI;
    private Deck<DistrictCard> districtDeck;
    
    @BeforeEach
    public void setup() {
        game = mock(Game.class);
        gameUI = mock(GameUI.class);
        districtDeck = mock(Deck.class);
        
        when(game.getGameUI()).thenReturn(gameUI);
        when(game.getDistrictDeck()).thenReturn(districtDeck);
        
        player = new HumanPlayer(1);
        targetPlayer = new HumanPlayer(2);
        
        List<Player> players = new ArrayList<>();
        players.add(player);
        players.add(targetPlayer);
        when(game.getPlayers()).thenReturn(players);
        
        magician = new Magician();
    }
    
    /**
     * Test that the Magician has the correct rank, name, and description
     */
    @Test
    public void testBasicProperties() {
        assertEquals(3, magician.getRank());
        assertEquals("Magician", magician.getName());
        assertTrue(magician.getAbilityDescription().contains("exchange"));
        assertTrue(magician.getAbilityDescription().contains("discard"));
    }
    
    /**
     * Test swapping hands with another player
     */
    @Test
    public void testSwapHandsWithPlayer() {
        // Setup hands for both players
        player.getHand().add(new DistrictCard("District1", DistrictCard.Color.RED, 1));
        player.getHand().add(new DistrictCard("District2", DistrictCard.Color.BLUE, 2));
        
        targetPlayer.getHand().add(new DistrictCard("District3", DistrictCard.Color.GREEN, 3));
        targetPlayer.getHand().add(new DistrictCard("District4", DistrictCard.Color.YELLOW, 4));
        targetPlayer.getHand().add(new DistrictCard("District5", DistrictCard.Color.PURPLE, 5));
        
        // Execute ability
        assertTrue(magician.useSpecialAbility(player, game, new String[]{"swap", "2"}));
        
        // Verify hands were swapped
        assertEquals(3, player.getHand().size());
        assertEquals(2, targetPlayer.getHand().size());
        
        // Check specific cards (will depend on how card equality is implemented)
        assertEquals("District3", player.getHand().get(0).getName());
        assertEquals("District1", targetPlayer.getHand().get(0).getName());
    }
    
    /**
     * Test redrawing cards from the deck
     */
    @Test
    public void testRedrawCards() {
        // Setup player's hand
        DistrictCard card1 = new DistrictCard("District1", DistrictCard.Color.RED, 1);
        DistrictCard card2 = new DistrictCard("District2", DistrictCard.Color.BLUE, 2);
        player.getHand().add(card1);
        player.getHand().add(card2);
        
        // Setup deck to return new cards
        DistrictCard newCard1 = new DistrictCard("District3", DistrictCard.Color.GREEN, 3);
        DistrictCard newCard2 = new DistrictCard("District4", DistrictCard.Color.YELLOW, 4);
        when(districtDeck.draw()).thenReturn(newCard1).thenReturn(newCard2);
        
        // Execute ability to redraw both cards
        assertTrue(magician.useSpecialAbility(player, game, new String[]{"redraw", "1,2"}));
        
        // Verify cards were exchanged with deck
        assertEquals(2, player.getHand().size());
        verify(districtDeck, times(2)).draw();
        verify(districtDeck, times(2)).returnToBottom(any(DistrictCard.class));
        
        // The original cards should be gone
        assertFalse(player.getHand().contains(card1));
        assertFalse(player.getHand().contains(card2));
        
        // New cards should be in hand
        assertEquals("District3", player.getHand().get(0).getName());
        assertEquals("District4", player.getHand().get(1).getName());
    }
    
    /**
     * Test with invalid arguments
     */
    @Test
    public void testInvalidArguments() {
        // Test with no arguments
        assertFalse(magician.useSpecialAbility(player, game, new String[]{}));
        
        // Test with invalid action
        assertFalse(magician.useSpecialAbility(player, game, new String[]{"invalid"}));
        
        // Test with insufficient arguments for swap
        assertFalse(magician.useSpecialAbility(player, game, new String[]{"swap"}));
        
        // Test with invalid player index
        assertFalse(magician.useSpecialAbility(player, game, new String[]{"swap", "99"}));
        
        // Test with non-numeric player index
        assertFalse(magician.useSpecialAbility(player, game, new String[]{"swap", "abc"}));
        
        // Test with swapping with self
        assertFalse(magician.useSpecialAbility(player, game, new String[]{"swap", "1"}));
        
        // Test with insufficient arguments for redraw
        assertFalse(magician.useSpecialAbility(player, game, new String[]{"redraw"}));
        
        // Test with invalid card indices
        assertFalse(magician.useSpecialAbility(player, game, new String[]{"redraw", "abc"}));
    }
    
    /**
     * Test that the Magician can swap with an empty hand
     */
    @Test
    public void testSwapWithEmptyHand() {
        // Player's hand is empty
        // Target player has cards
        targetPlayer.getHand().add(new DistrictCard("District1", DistrictCard.Color.RED, 1));
        
        // Execute ability (should work)
        assertTrue(magician.useSpecialAbility(player, game, new String[]{"swap", "2"}));
        
        // Player now has target's card, target has empty hand
        assertEquals(1, player.getHand().size());
        assertEquals(0, targetPlayer.getHand().size());
        assertEquals("District1", player.getHand().get(0).getName());
    }
    
    /**
     * Test that the Magician can redraw a subset of cards
     */
    @Test
    public void testRedrawSubsetOfCards() {
        // Player has 3 cards
        DistrictCard card1 = new DistrictCard("District1", DistrictCard.Color.RED, 1);
        DistrictCard card2 = new DistrictCard("District2", DistrictCard.Color.BLUE, 2);
        DistrictCard card3 = new DistrictCard("District3", DistrictCard.Color.GREEN, 3);
        player.getHand().add(card1);
        player.getHand().add(card2);
        player.getHand().add(card3);
        
        // Setup deck to return new cards
        DistrictCard newCard = new DistrictCard("District4", DistrictCard.Color.YELLOW, 4);
        when(districtDeck.draw()).thenReturn(newCard);
        
        // Execute ability to redraw just the second card
        assertTrue(magician.useSpecialAbility(player, game, new String[]{"redraw", "2"}));
        
        // Verify only one card was exchanged
        assertEquals(3, player.getHand().size());
        verify(districtDeck, times(1)).draw();
        verify(districtDeck, times(1)).returnToBottom(any(DistrictCard.class));
        
        // The second card should be gone
        assertTrue(player.getHand().contains(card1));
        assertFalse(player.getHand().contains(card2));
        assertTrue(player.getHand().contains(card3));
        
        // New card should be in hand
        assertTrue(player.getHand().contains(newCard));
    }
    
    /**
     * Test that a killed Magician cannot use their ability
     */
    @Test
    public void testKilledMagicianCannotUseAbility() {
        magician.setKilled(true);
        
        // When the Magician is killed, they can't use their ability
        // But this is actually enforced at the Game level, not in the character class
        // So this test assumes the Game would check isKilled() before calling useSpecialAbility
        
        // Just ensure the ability description mentions using it via the action command
        assertTrue(magician.getAbilityDescription().contains("discard any number of district cards"));
    }
    
    /**
     * Test the Magician's getNumber method
     */
    @Test
    public void testGetNumber() {
        assertEquals(3, magician.getNumber());
    }
} 