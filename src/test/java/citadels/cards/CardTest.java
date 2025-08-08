package citadels.cards;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for the Card base class.
 */
public class CardTest {
    
    /**
     * Concrete implementation of Card for testing.
     */
    private static class TestCard extends Card {
        public TestCard(String name) {
            super(name);
        }
    }
    
    /**
     * Tests the constructor with valid name.
     */
    @Test
    public void testConstructorWithValidName() {
        String name = "Test Card";
        TestCard card = new TestCard(name);
        assertEquals(name, card.getName(), "Card name should match constructor argument");
    }
    
    /**
     * Tests the constructor with null name.
     */
    @Test
    public void testConstructorWithNullName() {
        Exception exception = assertThrows(NullPointerException.class, () -> {
            new TestCard(null);
        });
        assertTrue(exception.getMessage().contains("null"), "Exception message should mention null");
    }
    
    /**
     * Tests the constructor with empty name.
     */
    @Test
    public void testConstructorWithEmptyName() {
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            new TestCard("");
        });
        assertTrue(exception.getMessage().contains("empty"), "Exception message should mention empty");
    }
    
    /**
     * Tests the getName method.
     */
    @Test
    public void testGetName() {
        String name = "Test Card";
        TestCard card = new TestCard(name);
        assertEquals(name, card.getName(), "getName should return the card's name");
    }
    
    /**
     * Tests the setName method.
     */
    @Test
    public void testSetName() {
        TestCard card = new TestCard("Original Name");
        String newName = "New Name";
        card.setName(newName);
        assertEquals(newName, card.getName(), "setName should change the card's name");
    }
    
    /**
     * Tests the toString method.
     */
    @Test
    public void testToString() {
        String name = "Test Card";
        TestCard card = new TestCard(name);
        assertEquals(name, card.toString(), "toString should return the card's name");
    }
    
    /**
     * Tests the equals method with equal objects.
     */
    @Test
    public void testEqualsWithEqualObjects() {
        TestCard card1 = new TestCard("Test Card");
        TestCard card2 = new TestCard("Test Card");
        assertEquals(card1, card2, "Cards with the same name should be equal");
    }
    
    /**
     * Tests the equals method with unequal objects.
     */
    @Test
    public void testEqualsWithUnequalObjects() {
        TestCard card1 = new TestCard("Card 1");
        TestCard card2 = new TestCard("Card 2");
        assertNotEquals(card1, card2, "Cards with different names should not be equal");
    }
    
    /**
     * Tests the equals method with null.
     */
    @Test
    public void testEqualsWithNull() {
        TestCard card = new TestCard("Test Card");
        assertNotEquals(null, card, "Card should not be equal to null");
    }
    
    /**
     * Tests the equals method with different class.
     */
    @Test
    public void testEqualsWithDifferentClass() {
        TestCard card = new TestCard("Test Card");
        Object obj = "Test Card";
        assertNotEquals(card, obj, "Card should not be equal to non-Card object");
    }
    
    /**
     * Tests the equals method with same object.
     */
    @Test
    public void testEqualsWithSameObject() {
        TestCard card = new TestCard("Test Card");
        assertEquals(card, card, "Card should be equal to itself");
    }
    
    /**
     * Tests the hashCode method.
     */
    @Test
    public void testHashCode() {
        TestCard card1 = new TestCard("Test Card");
        TestCard card2 = new TestCard("Test Card");
        assertEquals(card1.hashCode(), card2.hashCode(), "Cards with the same name should have the same hash code");
    }
} 