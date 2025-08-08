package citadels.cards;

import java.util.Objects;

/**
 * Base class for all cards in the Citadels game.
 */
public abstract class Card {
    private String name;

    /**
     * Default constructor for serialization frameworks.
     * This bypasses validation to allow properties to be set by deserialization.
     */
    protected Card() {
        // Set a placeholder value to avoid validation errors during deserialization
        // This will be replaced by the proper value during deserialization
        this.name = "placeholder";
    }

    /**
     * Constructor for Card.
     * @param name The name of the card
     */
    public Card(String name) {
        if (name == null) {
            throw new NullPointerException("Card name cannot be null");
        }
        if (name.isEmpty()) {
            throw new IllegalArgumentException("Card name cannot be empty");
        }
        this.name = name;
    }

    /**
     * Gets the name of the card.
     * @return The card name
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the name of the card.
     * @param name The new card name
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Returns a string representation of this card.
     * @return String representation
     */
    @Override
    public String toString() {
        return name;
    }
    
    /**
     * Checks if this card is equal to another object.
     * @param obj The object to compare with
     * @return true if the objects are equal, false otherwise
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Card card = (Card) obj;
        return Objects.equals(name, card.name);
    }
    
    /**
     * Generates a hash code for this card.
     * @return The hash code
     */
    @Override
    public int hashCode() {
        return Objects.hash(name);
    }
}