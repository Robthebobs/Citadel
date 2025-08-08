package citadels.cards;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for CharacterCard class.
 */
public class CharacterCardTest {

    /**
     * Tests the basic constructor and getter methods.
     */
    @Test
    public void testConstructorAndGetters() {
        CharacterCard card = new CharacterCard("Assassin", 1);
        
        assertEquals("Assassin", card.getName(), "Name should match constructor argument");
        assertEquals(1, card.getRank(), "Rank should match constructor argument");
    }

    /**
     * Tests the constructor with description parameter.
     */
    @Test
    public void testConstructorWithDescription() {
        String description = "Kills another character";
        CharacterCard card = new CharacterCard("Assassin", 1, description);
        
        assertEquals("Assassin", card.getName(), "Name should match constructor argument");
        assertEquals(1, card.getRank(), "Rank should match constructor argument");
        assertEquals(description, card.getDescription(), "Description should match constructor argument");
    }

    /**
     * Tests the equals method for proper comparison.
     */
    @Test
    public void testEquals() {
        CharacterCard card1 = new CharacterCard("Assassin", 1);
        CharacterCard card2 = new CharacterCard("Assassin", 1);
        CharacterCard card3 = new CharacterCard("Thief", 2);
        
        // Same properties should be equal
        assertEquals(card1, card2, "Cards with same properties should be equal");
        
        // Different properties should not be equal
        assertNotEquals(card1, card3, "Cards with different properties should not be equal");
        
        // Same name but different rank
        CharacterCard differentRank = new CharacterCard("Assassin", 2);
        assertNotEquals(card1, differentRank, "Cards with different ranks should not be equal");
        
        // Same rank but different name
        CharacterCard differentName = new CharacterCard("Thief", 1);
        assertNotEquals(card1, differentName, "Cards with different names should not be equal");
        
        // Null comparison
        assertNotEquals(card1, null, "Card should not equal null");
        
        // Different object type
        assertNotEquals(card1, "Not a card", "Card should not equal non-card object");
        
        // Self comparison
        assertEquals(card1, card1, "Card should equal itself");
    }

    /**
     * Tests the hashCode method for consistency with equals.
     */
    @Test
    public void testHashCode() {
        CharacterCard card1 = new CharacterCard("Assassin", 1);
        CharacterCard card2 = new CharacterCard("Assassin", 1);
        
        // Same cards should have same hash code
        assertEquals(card1.hashCode(), card2.hashCode(), "Equal cards should have equal hash codes");
        
        // Different cards should have different hash codes
        CharacterCard differentCard = new CharacterCard("Thief", 2);
        assertNotEquals(card1.hashCode(), differentCard.hashCode(), "Different cards should have different hash codes");
    }

    /**
     * Tests the toString method for proper representation.
     */
    @Test
    public void testToString() {
        CharacterCard card = new CharacterCard("Assassin", 1);
        String toString = card.toString();
        
        assertTrue(toString.contains("Assassin"), "toString should contain the card name");
        assertTrue(toString.contains("1"), "toString should contain the card rank");
    }

    /**
     * Tests the isCharacter method.
     */
    @Test
    public void testIsCharacter() {
        CharacterCard card = new CharacterCard("Assassin", 1);
        
        assertTrue(card.isCharacter("Assassin"), "Should match the exact character name");
        assertTrue(card.isCharacter("assassin"), "Should match case-insensitive");
        assertFalse(card.isCharacter("Thief"), "Should not match a different character");
    }

    /**
     * Tests creating cards with invalid parameters.
     */
    @Test
    public void testInvalidParameters() {
        // Test with null name
        Exception nameException = assertThrows(NullPointerException.class, () -> {
            new CharacterCard(null, 1);
        });
        
        // Test with empty name
        Exception emptyNameException = assertThrows(IllegalArgumentException.class, () -> {
            new CharacterCard("", 1);
        });
        
        // Test with invalid rank (negative)
        Exception negativeRankException = assertThrows(IllegalArgumentException.class, () -> {
            new CharacterCard("Assassin", -1);
        });
        
        // Test with invalid rank (zero)
        Exception zeroRankException = assertThrows(IllegalArgumentException.class, () -> {
            new CharacterCard("Assassin", 0);
        });
        
        // Test with too high rank
        Exception highRankException = assertThrows(IllegalArgumentException.class, () -> {
            new CharacterCard("Assassin", 9); // Assuming 8 characters total
        });
    }
} 