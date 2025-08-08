package citadels.player;

import citadels.cards.CharacterCard;
import citadels.cards.DistrictCard;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for the HumanPlayer class.
 */
public class HumanPlayerTest {
    
    private HumanPlayer humanPlayer;
    private final int PLAYER_ID = 1;
    private final InputStream originalIn = System.in;

    @BeforeEach
    public void setUp() {
        humanPlayer = new HumanPlayer(PLAYER_ID);
    }
    
    @AfterEach
    public void tearDown() {
        System.setIn(originalIn);
    }

    /**
     * Tests the constructor and inherited getter methods.
     */
    @Test
    public void testConstructorAndGetters() {
        assertEquals(PLAYER_ID, humanPlayer.getId(), "ID should match constructor argument");
        assertEquals("Player " + PLAYER_ID, humanPlayer.getName(), "Default name should be Player <id>");
        assertEquals(0, humanPlayer.getGold(), "Initial gold should be 0");
        assertTrue(humanPlayer.getHand().isEmpty(), "Initial hand should be empty");
        assertTrue(humanPlayer.getCity().isEmpty(), "Initial city should be empty");
    }

    /**
     * Tests taking income (should add 2 gold).
     */
    @Test
    public void testTakeIncome() {
        // Initial gold is 0
        assertEquals(0, humanPlayer.getGold());
        
        // Take income
        humanPlayer.takeIncome();
        assertEquals(2, humanPlayer.getGold(), "Should have 2 gold after taking income");
        
        // Take again
        humanPlayer.takeIncome();
        assertEquals(4, humanPlayer.getGold(), "Should have 4 gold after taking income twice");
    }

    /**
     * Tests taking cards from a deck.
     */
    @Test
    public void testTakeCards() {
        // Create a deck with cards
        List<DistrictCard> deck = new ArrayList<>();
        DistrictCard card1 = new DistrictCard("Card 1", DistrictCard.Color.BLUE, 1);
        DistrictCard card2 = new DistrictCard("Card 2", DistrictCard.Color.GREEN, 2);
        DistrictCard card3 = new DistrictCard("Card 3", DistrictCard.Color.RED, 3);
        deck.add(card1);
        deck.add(card2);
        deck.add(card3);
        
        // Take cards
        humanPlayer.takeCards(deck);
        
        // Check player's hand
        assertEquals(2, humanPlayer.getHand().size(), "Should have taken 2 cards");
        assertEquals(card1, humanPlayer.getHand().get(0), "First card should be card1");
        assertEquals(card2, humanPlayer.getHand().get(1), "Second card should be card2");
        
        // Check deck was modified
        assertEquals(1, deck.size(), "Deck should have 1 card remaining");
        assertEquals(card3, deck.get(0), "Remaining card should be card3");
    }

    /**
     * Tests taking cards from a deck with only one card.
     */
    @Test
    public void testTakeCardsWithOneCard() {
        // Create a deck with just one card
        List<DistrictCard> deck = new ArrayList<>();
        DistrictCard card = new DistrictCard("Card 1", DistrictCard.Color.BLUE, 1);
        deck.add(card);
        
        // Take cards
        humanPlayer.takeCards(deck);
        
        // HumanPlayer.takeCards requires at least 2 cards, 
        // so the hand should remain empty when only 1 is available
        assertEquals(0, humanPlayer.getHand().size(), "Hand should remain empty when only 1 card is available");
        
        // Deck should still contain the card
        assertEquals(1, deck.size(), "Deck should still have the card");
    }

    /**
     * Tests taking cards from an empty deck.
     */
    @Test
    public void testTakeCardsWithEmptyDeck() {
        // Create an empty deck
        List<DistrictCard> deck = new ArrayList<>();
        
        // Take cards
        humanPlayer.takeCards(deck);
        
        // Check player's hand remains empty
        assertTrue(humanPlayer.getHand().isEmpty(), "Hand should remain empty");
    }

    /**
     * Tests the chooseCharacter method with valid input.
     */
    @Test
    public void testChooseCharacterValidInput() {
        // Create character deck
        List<CharacterCard> characterDeck = new ArrayList<>();
        characterDeck.add(new CharacterCard("Assassin", 1));
        characterDeck.add(new CharacterCard("Thief", 2));
        characterDeck.add(new CharacterCard("King", 4));
        
        // Simulate user input - selecting character 2 (Thief)
        String input = "2\n";
        System.setIn(new ByteArrayInputStream(input.getBytes()));
        
        // Call method with a new Scanner that reads from our input stream
        int choice = humanPlayer.chooseCharacter(characterDeck);
        
        // Verify selected character index (0-based)
        assertEquals(1, choice, "Should select the second character (index 1)");
    }

    /**
     * Tests the chooseCharacter method with invalid input before valid input.
     */
    @Test
    public void testChooseCharacterInvalidThenValidInput() {
        // Create character deck
        List<CharacterCard> characterDeck = new ArrayList<>();
        characterDeck.add(new CharacterCard("Assassin", 1));
        characterDeck.add(new CharacterCard("Thief", 2));
        
        // Simulate user input with invalid choice first, then valid choice
        String input = "invalid\n0\n10\n2\n";
        System.setIn(new ByteArrayInputStream(input.getBytes()));
        
        // Call method
        int choice = humanPlayer.chooseCharacter(characterDeck);
        
        // Verify selected character index
        assertEquals(1, choice, "Should select the second character (index 1)");
    }

    /**
     * Tests the calculate score method which should return 0 since scoring is handled in Game.endGame.
     */
    @Test
    public void testCalculateScore() {
        // Add some districts to the city
        DistrictCard card = new DistrictCard("Tavern", DistrictCard.Color.GREEN, 1);
        humanPlayer.getCity().add(card);
        
        // HumanPlayer.calculateScore is now a stub that returns 0
        assertEquals(0, humanPlayer.calculateScore(), "Score calculation should return 0 as it's handled in Game.endGame");
    }
} 