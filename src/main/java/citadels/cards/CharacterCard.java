package citadels.cards;

import java.util.Objects;

/**
 * Represents a character card in the Citadels game.
 */
public class CharacterCard extends Card {
    private int rank; // 1-8 representing the character's rank
    private String description;

    /**
     * Default constructor for Jackson deserialization.
     */
    public CharacterCard() {
        super();
        this.rank = 1; // Default value, will be overridden by Jackson
        this.description = "";
    }

    /**
     * Constructor for CharacterCard.
     * @param name The name of the character
     * @param rank The rank of the character (1-8)
     */
    public CharacterCard(String name, int rank) {
        super(name);
        validateRank(rank);
        this.rank = rank;
        this.description = "";
    }

    /**
     * Constructor for CharacterCard.
     * @param name The name of the character
     * @param rank The rank of the character (1-8)
     * @param description Description of the character's ability
     */
    public CharacterCard(String name, int rank, String description) {
        super(name);
        validateRank(rank);
        this.rank = rank;
        this.description = description != null ? description : "";
    }
    
    /**
     * Validates that the rank is between 1 and 8.
     * @param rank The rank to validate
     * @throws IllegalArgumentException if the rank is invalid
     */
    private void validateRank(int rank) {
        if (rank < 1 || rank > 8) {
            throw new IllegalArgumentException("Character rank must be between 1 and 8");
        }
    }

    /**
     * Gets the rank of the character.
     * @return The character's rank
     */
    public int getRank() {
        return rank;
    }

    /**
     * Sets the rank of the character. Used by Jackson for deserialization.
     * @param rank The rank to set
     */
    public void setRank(int rank) {
        this.rank = rank;
    }

    /**
     * Gets the description of the character's ability.
     * @return The character's ability description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Sets the description of the character's ability. Used by Jackson for deserialization.
     * @param description The description to set
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Checks if this character is a specific character by name.
     * @param characterName The name to check
     * @return True if this character has the given name, false otherwise
     */
    public boolean isCharacter(String characterName) {
        return getName().equalsIgnoreCase(characterName);
    }

    /**
     * Returns a string representation of this character card.
     * @return String representation
     */
    @Override
    public String toString() {
        return rank + ": " + getName();
    }
    
    /**
     * Checks if this character card is equal to another object.
     * @param obj The object to compare with
     * @return true if the objects are equal, false otherwise
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        if (!super.equals(obj)) return false;
        CharacterCard that = (CharacterCard) obj;
        return rank == that.rank;
    }
    
    /**
     * Generates a hash code for this character card.
     * @return The hash code
     */
    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), rank);
    }
}