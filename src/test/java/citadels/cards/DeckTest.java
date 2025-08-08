package citadels.cards;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for the Deck class.
 */
public class DeckTest {
    
    private Deck<DistrictCard> deck;
    private DistrictCard card1;
    private DistrictCard card2;
    private DistrictCard card3;
    
    @BeforeEach
    public void setUp() {
        deck = new Deck<>();
        
        // Create some test cards
        card1 = new DistrictCard("Tavern", DistrictCard.Color.GREEN, 1);
        card2 = new DistrictCard("Market", DistrictCard.Color.GREEN, 2);
        card3 = new DistrictCard("Castle", DistrictCard.Color.BLUE, 5);
    }
    
    @Test
    public void testAddCard() {
        // Initially deck should be empty
        assertEquals(0, deck.size(), "New deck should be empty");
        
        // Add a card
        deck.addCard(card1);
        assertEquals(1, deck.size(), "Deck should have 1 card after adding");
        
        // Add another card
        deck.addCard(card2);
        assertEquals(2, deck.size(), "Deck should have 2 cards after adding another");
    }
    
    @Test
    public void testAddCards() {
        // Create a list of cards to add
        List<DistrictCard> cards = new ArrayList<>();
        cards.add(card1);
        cards.add(card2);
        cards.add(card3);
        
        // Add cards to deck
        deck.addCards(cards);
        assertEquals(3, deck.size(), "Deck should have 3 cards after adding list");
    }
    
    @Test
    public void testDraw() {
        // Add cards to deck
        deck.addCard(card1);
        deck.addCard(card2);
        
        // Draw a card
        DistrictCard drawnCard = deck.draw();
        assertEquals(card1, drawnCard, "First card drawn should be the first card added");
        assertEquals(1, deck.size(), "Deck should have 1 card after drawing");
        
        // Draw another card
        DistrictCard secondDrawnCard = deck.draw();
        assertEquals(card2, secondDrawnCard, "Second card drawn should be the second card added");
        assertEquals(0, deck.size(), "Deck should be empty after drawing all cards");
        
        // Try to draw from empty deck
        DistrictCard nullCard = deck.draw();
        assertNull(nullCard, "Drawing from empty deck should return null");
    }
    
    @Test
    public void testDrawMultiple() {
        // Add cards to deck
        deck.addCard(card1);
        deck.addCard(card2);
        deck.addCard(card3);
        
        // Draw multiple cards
        List<DistrictCard> drawnCards = deck.drawMultiple(2);
        assertEquals(2, drawnCards.size(), "Should draw 2 cards");
        assertEquals(card1, drawnCards.get(0), "First drawn card should be first added");
        assertEquals(card2, drawnCards.get(1), "Second drawn card should be second added");
        assertEquals(1, deck.size(), "Deck should have 1 card remaining");
        
        // Try to draw more cards than available
        List<DistrictCard> remainingCards = deck.drawMultiple(2);
        assertEquals(1, remainingCards.size(), "Should draw only remaining card");
        assertEquals(card3, remainingCards.get(0), "Drawn card should be the remaining card");
        assertEquals(0, deck.size(), "Deck should be empty");
        
        // Try to draw from empty deck
        List<DistrictCard> emptyDraw = deck.drawMultiple(1);
        assertTrue(emptyDraw.isEmpty(), "Drawing from empty deck should return empty list");
    }
    
    @Test
    public void testDiscard() {
        // Add cards to deck
        deck.addCard(card1);
        
        // Draw and discard
        DistrictCard drawnCard = deck.draw();
        deck.discard(drawnCard);
        assertEquals(0, deck.size(), "Discarding shouldn't change deck size");
        
        // Test drawing after discarding (should reshuffle)
        DistrictCard reshuffledCard = deck.draw();
        assertEquals(card1, reshuffledCard, "Should draw the discarded card after reshuffling");
        assertEquals(0, deck.size(), "Deck should be empty after drawing");
    }
    
    @Test
    public void testReturnToBottom() {
        // Add a card
        deck.addCard(card1);
        
        // Return a card to the bottom
        deck.returnToBottom(card2);
        assertEquals(2, deck.size(), "Deck should have 2 cards after returning to bottom");
        
        // Draw cards to verify order
        DistrictCard firstDrawn = deck.draw();
        DistrictCard secondDrawn = deck.draw();
        
        assertEquals(card1, firstDrawn, "First draw should be the original top card");
        assertEquals(card2, secondDrawn, "Second draw should be the card returned to bottom");
    }
    
    @Test
    public void testReshuffleDiscardPile() {
        // Add card, draw, and discard
        deck.addCard(card1);
        deck.addCard(card2);
        
        DistrictCard drawn1 = deck.draw();
        DistrictCard drawn2 = deck.draw();
        deck.discard(drawn1);
        deck.discard(drawn2);
        
        // Verify deck is empty
        assertEquals(0, deck.size(), "Deck should be empty after drawing all cards");
        
        // Draw again - should trigger reshuffle
        DistrictCard reshuffled = deck.draw();
        assertNotNull(reshuffled, "Should draw a card after reshuffling discard pile");
        assertEquals(1, deck.size(), "Should have 1 card remaining after reshuffling and drawing");
    }
    
    @Test
    public void testShuffle() {
        // This is hard to test deterministically, but we can verify it doesn't change the number of cards
        List<DistrictCard> cards = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            DistrictCard card = new DistrictCard("Card" + i, DistrictCard.Color.BLUE, i);
            cards.add(card);
        }
        
        deck.addCards(cards);
        assertEquals(10, deck.size(), "Deck should have 10 cards before shuffle");
        
        deck.shuffle();
        assertEquals(10, deck.size(), "Deck should still have 10 cards after shuffle");
    }
    
    @Test
    public void testGetCards() {
        // Add cards
        deck.addCard(card1);
        deck.addCard(card2);
        
        // Get cards list
        List<DistrictCard> cards = deck.getCards();
        assertEquals(2, cards.size(), "List should contain 2 cards");
        assertTrue(cards.contains(card1), "List should contain first card");
        assertTrue(cards.contains(card2), "List should contain second card");
        
        // Verify the returned list is a copy
        cards.remove(0);
        assertEquals(2, deck.size(), "Modifying returned list should not affect deck");
    }
    
    @Test
    public void testAddToBottom() {
        // Add a card normally
        deck.addCard(card1);
        
        // Add to bottom
        deck.addToBottom(card2);
        
        // Draw and verify order
        DistrictCard first = deck.draw();
        DistrictCard second = deck.draw();
        
        assertEquals(card1, first, "First draw should be the card added normally");
        assertEquals(card2, second, "Second draw should be the card added to bottom");
    }
    
    @Test
    public void testAddListToBottom() {
        // Create a list to add to bottom
        List<DistrictCard> bottomCards = new ArrayList<>();
        bottomCards.add(card2);
        bottomCards.add(card3);
        
        // Add a card normally first
        deck.addCard(card1);
        
        // Add list to bottom
        deck.addToBottom(bottomCards);
        assertEquals(3, deck.size(), "Deck should have 3 cards after adding to bottom");
        
        // Draw and verify order
        assertEquals(card1, deck.draw(), "First draw should be the card added normally");
        assertEquals(card2, deck.draw(), "Second draw should be the first card added to bottom");
        assertEquals(card3, deck.draw(), "Third draw should be the second card added to bottom");
    }
} 