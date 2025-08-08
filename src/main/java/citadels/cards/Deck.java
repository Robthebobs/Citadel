package citadels.cards;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Represents a deck of cards in the Citadels game.
 * @param <T> The type of car in the deck
 */
public class Deck<T extends Card> {
    private List<T> cards;
    private List<T> discardPile;

    /**
     * Constructor for Deck.
     */
    public Deck() {
        this.cards = new ArrayList<>();
        this.discardPile = new ArrayList<>();
    }

    /**
     * Adds a card to the deck.
     * @param card The card to add
     */
    public void addCard(T card) {
        cards.add(card);
    }

    /**
     * Adds multiple cards to the deck.
     * @param newCards The cards to add
     */
    public void addCards(List<T> newCards) {
        cards.addAll(newCards);
    }

    /**
     * Shuffles the deck.
     */
    public void shuffle() {
        Collections.shuffle(cards);
    }

    /**
     * Draws a card from the top of the deck.
     * @return The drawn card
     */
    public T draw() {
        if (cards.isEmpty()) {
            reshuffleDiscardPile();
            if (cards.isEmpty()) {
                return null; // Deck is completely empty
            }
        }
        return cards.remove(0);
    }

    /**
     * Draws multiple cards from the top of the deck.
     * @param count The number of cards to draw
     * @return List of drawn cards
     */
    public List<T> drawMultiple(int count) {
        List<T> drawnCards = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            T card = draw();
            if (card != null) {
                drawnCards.add(card);
            } else {
                break; // No more cards to draw
            }
        }
        return drawnCards;
    }

    /**
     * Discards a card to the discard pile.
     * @param card The card to discard
     */
    public void discard(T card) {
        discardPile.add(card);
    }

    /**
     * Returns a card to the bottom of the deck.
     * @param card The card to return
     */
    public void returnToBottom(T card) {
        cards.add(cards.size(), card);
    }

    /**
     * Reshuffles the discard pile back into the deck.
     */
    private void reshuffleDiscardPile() {
        cards.addAll(discardPile);
        discardPile.clear();
        shuffle();
    }

    /**
     * Gets the number of cards remaining in the deck.
     * @return The number of cards
     */
    public int size() {
        return cards.size();
    }

    /**
     * Gets the cards in the deck.
     * @return List of cards
     */
    public List<T> getCards() {
        return new ArrayList<>(cards);
    }

    /**
     * Adds a card to the bottom of the deck.
     * @param card The card to add
     */
    public void addToBottom(T card) {
        cards.add(cards.size(), card);
    }

    /**
     * Adds multiple cards to the bottom of the deck.
     * @param cardsToAdd The cards to add
     */
    public void addToBottom(List<T> cardsToAdd) {
        cards.addAll(cardsToAdd);
    }
}