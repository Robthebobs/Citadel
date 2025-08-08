package citadels.player;

import citadels.Game;
import citadels.cards.CharacterCard;
import citadels.cards.DistrictCard;
import citadels.cards.Deck;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Tests for the ComputerPlayer class.
 */
public class ComputerPlayerTest {
    
    private ComputerPlayer computerPlayer;
    private final int PLAYER_ID = 2;

    @BeforeEach
    public void setUp() {
        computerPlayer = new ComputerPlayer(PLAYER_ID);
    }

    /**
     * Tests the constructor and inherited getter methods.
     */
    @Test
    public void testConstructorAndGetters() {
        assertEquals(PLAYER_ID, computerPlayer.getId(), "ID should match constructor argument");
        assertEquals("Player " + PLAYER_ID, computerPlayer.getName(), "Default name should be Player <id>");
        assertEquals(0, computerPlayer.getGold(), "Initial gold should be 0");
        assertTrue(computerPlayer.getHand().isEmpty(), "Initial hand should be empty");
        assertTrue(computerPlayer.getCity().isEmpty(), "Initial city should be empty");
    }

    /**
     * Tests taking income (should add 2 gold).
     */
    @Test
    public void testTakeIncome() {
        // Initial gold is 0
        assertEquals(0, computerPlayer.getGold());
        
        // Take income
        computerPlayer.takeIncome();
        assertEquals(2, computerPlayer.getGold(), "Should have 2 gold after taking income");
        
        // Take again
        computerPlayer.takeIncome();
        assertEquals(4, computerPlayer.getGold(), "Should have 4 gold after taking income twice");
    }

    /**
     * Tests taking cards from a deck with 2+ cards.
     */
    @Test
    public void testTakeCardsTwoCards() {
        // Create a deck with cards
        List<DistrictCard> deck = new ArrayList<>();
        DistrictCard card1 = new DistrictCard("Card 1", DistrictCard.Color.BLUE, 1);
        DistrictCard card2 = new DistrictCard("Card 2", DistrictCard.Color.GREEN, 2);
        DistrictCard card3 = new DistrictCard("Card 3", DistrictCard.Color.RED, 3);
        deck.add(card1);
        deck.add(card2);
        deck.add(card3);
        
        // Take cards
        computerPlayer.takeCards(deck);
        
        // Check player's hand - computer player takes the two top cards
        assertEquals(2, computerPlayer.getHand().size(), "Should have taken 2 cards");
        assertEquals(card1, computerPlayer.getHand().get(0), "First card should be card1");
        assertEquals(card2, computerPlayer.getHand().get(1), "Second card should be card2");
        
        // Check deck was modified
        assertEquals(1, deck.size(), "Deck should have 1 card remaining");
        assertEquals(card3, deck.get(0), "Remaining card should be card3");
    }

    /**
     * Tests taking cards from a deck with only one card.
     */
    @Test
    public void testTakeCardsOneCard() {
        // Create a deck with just one card
        List<DistrictCard> deck = new ArrayList<>();
        DistrictCard card = new DistrictCard("Card 1", DistrictCard.Color.BLUE, 1);
        deck.add(card);
        
        // Take cards
        computerPlayer.takeCards(deck);
        
        // Check player's hand
        assertEquals(1, computerPlayer.getHand().size(), "Should have taken 1 card");
        assertEquals(card, computerPlayer.getHand().get(0), "Hand should contain the card");
        
        // Check deck is empty
        assertTrue(deck.isEmpty(), "Deck should be empty");
    }

    /**
     * Tests taking cards from an empty deck.
     */
    @Test
    public void testTakeCardsEmptyDeck() {
        // Create an empty deck
        List<DistrictCard> deck = new ArrayList<>();
        
        // Take cards
        computerPlayer.takeCards(deck);
        
        // Check player's hand remains empty
        assertTrue(computerPlayer.getHand().isEmpty(), "Hand should remain empty");
    }

    /**
     * Tests the calculateScore method.
     */
    @Test
    public void testCalculateScore() {
        // Add some districts to the city with different costs
        DistrictCard card1 = new DistrictCard("Tavern", DistrictCard.Color.GREEN, 1);
        DistrictCard card2 = new DistrictCard("Market", DistrictCard.Color.GREEN, 2);
        DistrictCard card3 = new DistrictCard("Castle", DistrictCard.Color.BLUE, 5);
        
        computerPlayer.getCity().add(card1);
        computerPlayer.getCity().add(card2);
        computerPlayer.getCity().add(card3);
        
        // Calculate score - should be sum of all district costs
        int expectedScore = 1 + 2 + 5;
        assertEquals(expectedScore, computerPlayer.calculateScore(), 
                "Score should be sum of district costs");
    }

    /**
     * Tests the chooseCharacter method (always returns 0).
     */
    @Test
    public void testChooseCharacter() {
        // Create character deck
        List<CharacterCard> characterDeck = new ArrayList<>();
        characterDeck.add(new CharacterCard("Assassin", 1));
        characterDeck.add(new CharacterCard("Thief", 2));
        
        // Check choice - ComputerPlayer always returns 0
        assertEquals(0, computerPlayer.chooseCharacter(characterDeck), 
                "Computer player should always select first character");
    }

    /**
     * Tests the selectCharacter method.
     */
    @Test
    public void testSelectCharacter() {
        // Create character deck
        List<CharacterCard> characterDeck = new ArrayList<>();
        CharacterCard assassin = new CharacterCard("Assassin", 1);
        CharacterCard thief = new CharacterCard("Thief", 2);
        characterDeck.add(assassin);
        characterDeck.add(thief);
        
        // Test selection - ComputerPlayer selects the first available
        CharacterCard selected = computerPlayer.selectCharacter(characterDeck);
        assertEquals(assassin, selected, "Computer player should select first available character");
    }

    /**
     * Tests the toString method.
     */
    @Test
    public void testToString() {
        String expected = "Player " + PLAYER_ID + " (" + computerPlayer.getName() + ")";
        assertEquals(expected, computerPlayer.toString(), "toString should include player ID and name");
    }

    /**
     * Tests the performAction method when the hand is small.
     */
    @Test
    public void testPerformActionDrawCards() {
        // Create empty hand
        computerPlayer.getHand().clear();
        
        // Mock the Game
        Game mockGame = mock(Game.class);
        Deck<DistrictCard> mockDeck = mock(Deck.class);
        List<DistrictCard> mockCards = new ArrayList<>();
        
        when(mockGame.getDistrictDeck()).thenReturn(mockDeck);
        when(mockDeck.getCards()).thenReturn(mockCards);
        
        // Perform action
        computerPlayer.performAction(mockGame);
        
        // Should have tried to take cards
        verify(mockGame).getDistrictDeck();
        verify(mockDeck).getCards();
    }

    /**
     * Tests building a district directly.
     */
    @Test
    public void testPerformActionBuildDistrict() {
        // Give player enough gold
        computerPlayer.addGold(5);
        
        // Make sure player hasn't built this turn
        computerPlayer.setHasBuiltDistrictThisTurn(false);
        
        // Add a district to the hand that can be built
        DistrictCard buildableCard = new DistrictCard("Tavern", DistrictCard.Color.GREEN, 2);
        computerPlayer.getHand().add(buildableCard);
        
        // Call buildDistrict directly
        boolean result = computerPlayer.buildDistrict(buildableCard);
        
        // Verify the result
        assertTrue(result, "Should return true when building succeeds");
        assertEquals(1, computerPlayer.getCity().size(), "Player should have built 1 district");
        assertEquals(3, computerPlayer.getGold(), "Player should have 3 gold left after spending 2");
        assertTrue(computerPlayer.getCity().get(0).getName().equals("Tavern"), "Player's city should contain the Tavern");
    }

    /**
     * Tests the performAction method when player cannot build (takes income instead).
     */
    @Test
    public void testPerformActionTakeIncome() {
        // Give player cards but no gold
        DistrictCard expensiveCard = new DistrictCard("Castle", DistrictCard.Color.BLUE, 5);
        computerPlayer.getHand().add(expensiveCard);
        computerPlayer.getHand().add(new DistrictCard("Market", DistrictCard.Color.GREEN, 3));
        
        // Create and configure spy
        ComputerPlayer spyPlayer = spy(computerPlayer);
        
        // Configure mock behavior
        doReturn(false).when(spyPlayer).canBuildDistrict(any(DistrictCard.class));
        
        // Mock game
        Game mockGame = mock(Game.class);
        
        // Perform action
        spyPlayer.performAction(mockGame);
        
        // Should take income instead of building
        verify(spyPlayer).takeIncome();
        verify(spyPlayer, never()).buildDistrict(any(DistrictCard.class));
    }
} 