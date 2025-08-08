package citadels.cards;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for the DistrictCard class.
 */
public class DistrictCardTest {
    
    /**
     * Test creating a district card with valid parameters
     */
    @Test
    public void testCreateDistrictCard() {
        DistrictCard card = new DistrictCard("Test District", DistrictCard.Color.BLUE, 3);
        
        assertEquals("Test District", card.getName());
        assertEquals(DistrictCard.Color.BLUE, card.getColor());
        assertEquals(3, card.getCost());
        assertNull(card.getSpecialAbility());
        assertFalse(card.hasSpecialAbility());
    }
    
    /**
     * Test creating a district card with a special ability
     */
    @Test
    public void testCreateDistrictCardWithSpecialAbility() {
        DistrictCard card = new DistrictCard("Special District", DistrictCard.Color.PURPLE, 5, "This is a special ability");
        
        assertEquals("Special District", card.getName());
        assertEquals(DistrictCard.Color.PURPLE, card.getColor());
        assertEquals(5, card.getCost());
        assertEquals("This is a special ability", card.getSpecialAbility());
        assertTrue(card.hasSpecialAbility());
    }
    
    /**
     * Test creating a non-purple card with a special ability
     */
    @Test
    public void testNonPurpleCardWithSpecialAbility() {
        DistrictCard card = new DistrictCard("Red District", DistrictCard.Color.RED, 4, "This ability should be ignored");
        
        assertEquals("Red District", card.getName());
        assertEquals(DistrictCard.Color.RED, card.getColor());
        assertEquals(4, card.getCost());
        assertEquals("This ability should be ignored", card.getSpecialAbility());
        // Even though the card has a special ability text, hasSpecialAbility should return false
        // because the card is not purple
        assertFalse(card.hasSpecialAbility());
    }
    
    /**
     * Test creating a district card with null color (should throw exception)
     */
    @Test
    public void testCreateDistrictCardWithNullColor() {
        assertThrows(NullPointerException.class, () -> {
            new DistrictCard("Test District", null, 3);
        });
    }
    
    /**
     * Test creating a district card with negative cost (should throw exception)
     */
    @Test
    public void testCreateDistrictCardWithNegativeCost() {
        assertThrows(IllegalArgumentException.class, () -> {
            new DistrictCard("Test District", DistrictCard.Color.BLUE, -1);
        });
    }
    
    /**
     * Test the toString method
     */
    @Test
    public void testToString() {
        DistrictCard card = new DistrictCard("Test District", DistrictCard.Color.BLUE, 3);
        String toString = card.toString();
        
        assertTrue(toString.contains("Test District"));
        assertTrue(toString.contains("blue"));
        assertTrue(toString.contains("3"));
    }
    
    /**
     * Test the toDetailedString method
     */
    @Test
    public void testToDetailedString() {
        DistrictCard card = new DistrictCard("Test District", DistrictCard.Color.BLUE, 3);
        String detailedString = card.toDetailedString();
        
        assertTrue(detailedString.contains("Test District"));
        assertTrue(detailedString.contains("blue"));
        assertTrue(detailedString.contains("cost: 3"));
    }
    
    /**
     * Test equality between district cards
     */
    @Test
    public void testEquals() {
        DistrictCard card1 = new DistrictCard("Test District", DistrictCard.Color.BLUE, 3);
        DistrictCard card2 = new DistrictCard("Test District", DistrictCard.Color.BLUE, 3);
        DistrictCard card3 = new DistrictCard("Different District", DistrictCard.Color.BLUE, 3);
        DistrictCard card4 = new DistrictCard("Test District", DistrictCard.Color.RED, 3);
        DistrictCard card5 = new DistrictCard("Test District", DistrictCard.Color.BLUE, 4);
        DistrictCard card6 = new DistrictCard("Test District", DistrictCard.Color.BLUE, 3, "Special");
        
        assertEquals(card1, card2); // Same name, color, cost
        assertNotEquals(card1, card3); // Different name
        assertNotEquals(card1, card4); // Different color
        assertNotEquals(card1, card5); // Different cost
        assertNotEquals(card1, card6); // One has special ability
        assertNotEquals(card1, null); // Null comparison
        assertNotEquals(card1, "Not a card"); // Different type
    }
    
    /**
     * Test hashCode consistency with equals
     */
    @Test
    public void testHashCode() {
        DistrictCard card1 = new DistrictCard("Test District", DistrictCard.Color.BLUE, 3);
        DistrictCard card2 = new DistrictCard("Test District", DistrictCard.Color.BLUE, 3);
        
        assertEquals(card1.hashCode(), card2.hashCode());
    }
    
    /**
     * Test parseColor with valid color names
     */
    @Test
    public void testParseColorValid() {
        assertEquals(DistrictCard.Color.YELLOW, DistrictCard.parseColor("yellow"));
        assertEquals(DistrictCard.Color.BLUE, DistrictCard.parseColor("BLUE"));
        assertEquals(DistrictCard.Color.GREEN, DistrictCard.parseColor("Green"));
        assertEquals(DistrictCard.Color.RED, DistrictCard.parseColor("red"));
        assertEquals(DistrictCard.Color.PURPLE, DistrictCard.parseColor("PURPLE"));
    }
    
    /**
     * Test parseColor with invalid color name
     */
    @Test
    public void testParseColorInvalid() {
        assertThrows(IllegalArgumentException.class, () -> {
            DistrictCard.parseColor("orange");
        });
    }
    
    /**
     * Test self equality (a card equals itself)
     */
    @Test
    public void testSelfEquality() {
        DistrictCard card = new DistrictCard("Test District", DistrictCard.Color.BLUE, 3);
        assertEquals(card, card);
    }
} 