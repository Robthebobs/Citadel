package citadels.player;

import citadels.cards.DistrictCard;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests specifically targeting branch coverage for the hasAllColors method
 * in the Player class.
 */
public class PlayerHasAllColorsTest {

    private TestPlayer player;

    /**
     * Test implementation of the abstract Player class
     */
    private static class TestPlayer extends Player {
        public TestPlayer(int id) {
            super(id);
        }
        
        @Override
        public int calculateScore() {
            return city.stream().mapToInt(DistrictCard::getCost).sum();
        }
        
        @Override
        public int chooseCharacter(List<citadels.cards.CharacterCard> characterDeck) {
            return 0;
        }
    }
    
    @BeforeEach
    public void setup() {
        player = new TestPlayer(1);
    }
    
    /**
     * Tests when player has no districts at all
     */
    @Test
    public void testHasAllColorsWithEmptyCity() {
        // No districts, so shouldn't have all colors
        assertFalse(player.hasAllColors(null, null), "Empty city should not have all colors");
    }
    
    /**
     * Tests with only a subset of colors
     */
    @Test
    public void testHasAllColorsWithMissingColors() {
        // Add only 3 colors
        player.getCity().add(new DistrictCard("Tavern", DistrictCard.Color.GREEN, 1));
        player.getCity().add(new DistrictCard("Church", DistrictCard.Color.BLUE, 2));
        player.getCity().add(new DistrictCard("Watchtower", DistrictCard.Color.RED, 3));
        
        // Missing YELLOW and PURPLE
        assertFalse(player.hasAllColors(null, null), "Missing colors should return false");
    }
    
    /**
     * Tests with all 5 colors normally (without special buildings)
     */
    @Test
    public void testHasAllColorsNormal() {
        // Add all 5 colors
        player.getCity().add(new DistrictCard("Tavern", DistrictCard.Color.GREEN, 1));
        player.getCity().add(new DistrictCard("Church", DistrictCard.Color.BLUE, 2));
        player.getCity().add(new DistrictCard("Watchtower", DistrictCard.Color.RED, 3));
        player.getCity().add(new DistrictCard("Manor", DistrictCard.Color.YELLOW, 3));
        player.getCity().add(new DistrictCard("Laboratory", DistrictCard.Color.PURPLE, 5));
        
        assertTrue(player.hasAllColors(null, null), "Should have all colors");
    }
    
    /**
     * Tests with School of Magic as a wildcard color
     */
    @Test
    public void testHasAllColorsWithSchoolOfMagic() {
        // Add 4 colors, missing RED
        player.getCity().add(new DistrictCard("Tavern", DistrictCard.Color.GREEN, 1));
        player.getCity().add(new DistrictCard("Church", DistrictCard.Color.BLUE, 2));
        player.getCity().add(new DistrictCard("Manor", DistrictCard.Color.YELLOW, 3));
        player.getCity().add(new DistrictCard("School of Magic", DistrictCard.Color.PURPLE, 6));
        
        // Without setting School of Magic color, should not have all colors
        assertFalse(player.hasAllColors(null, null), "Should not have all colors without setting School of Magic");
        
        // Set School of Magic to RED (the missing color)
        assertTrue(player.hasAllColors(DistrictCard.Color.RED, null), "Should have all colors with School of Magic as RED");
        
        // Set School of Magic to a color we already have (GREEN) - still missing RED
        assertFalse(player.hasAllColors(DistrictCard.Color.GREEN, null), "Should not have all colors if School of Magic is set to a duplicate color");
    }
    
    /**
     * Tests with Haunted City as a wildcard color
     */
    @Test
    public void testHasAllColorsWithHauntedCity() {
        // Add 4 colors, missing YELLOW
        player.getCity().add(new DistrictCard("Tavern", DistrictCard.Color.GREEN, 1));
        player.getCity().add(new DistrictCard("Church", DistrictCard.Color.BLUE, 2));
        player.getCity().add(new DistrictCard("Watchtower", DistrictCard.Color.RED, 3));
        player.getCity().add(new DistrictCard("Haunted City", DistrictCard.Color.PURPLE, 6));
        
        // Without setting Haunted City color, should not have all colors
        assertFalse(player.hasAllColors(null, null), "Should not have all colors without setting Haunted City");
        
        // Set Haunted City to YELLOW (the missing color)
        assertTrue(player.hasAllColors(null, DistrictCard.Color.YELLOW), "Should have all colors with Haunted City as YELLOW");
        
        // Set Haunted City to a color we already have (GREEN) - still missing YELLOW
        assertFalse(player.hasAllColors(null, DistrictCard.Color.GREEN), "Should not have all colors if Haunted City is set to a duplicate color");
    }
    
    /**
     * Tests with both School of Magic and Haunted City
     */
    @Test
    public void testHasAllColorsWithBothSpecialBuildings() {
        // Add 3 colors, missing RED and YELLOW
        player.getCity().add(new DistrictCard("Tavern", DistrictCard.Color.GREEN, 1));
        player.getCity().add(new DistrictCard("Church", DistrictCard.Color.BLUE, 2));
        player.getCity().add(new DistrictCard("School of Magic", DistrictCard.Color.PURPLE, 6));
        player.getCity().add(new DistrictCard("Haunted City", DistrictCard.Color.PURPLE, 6));
        
        // Both special buildings with no colors set
        assertFalse(player.hasAllColors(null, null), "Should not have all colors without setting special buildings");
        
        // Set only School of Magic to RED - still missing YELLOW
        assertFalse(player.hasAllColors(DistrictCard.Color.RED, null), "Should not have all colors with only one special color set");
        
        // Set only Haunted City to YELLOW - still missing RED
        assertFalse(player.hasAllColors(null, DistrictCard.Color.YELLOW), "Should not have all colors with only one special color set");
        
        // Set both special buildings to the missing colors
        assertTrue(player.hasAllColors(DistrictCard.Color.RED, DistrictCard.Color.YELLOW), 
                 "Should have all colors with both special buildings set to missing colors");
        
        // Set both special buildings to the same missing color
        assertFalse(player.hasAllColors(DistrictCard.Color.RED, DistrictCard.Color.RED), 
                  "Should not have all colors when both set to same color (still missing YELLOW)");
    }
    
    /**
     * Test with School of Magic but without the building in city
     */
    @Test
    public void testHasAllColorsWithNonExistentSchoolOfMagic() {
        // Add 4 colors, missing RED but no School of Magic in city
        player.getCity().add(new DistrictCard("Tavern", DistrictCard.Color.GREEN, 1));
        player.getCity().add(new DistrictCard("Church", DistrictCard.Color.BLUE, 2));
        player.getCity().add(new DistrictCard("Manor", DistrictCard.Color.YELLOW, 3));
        player.getCity().add(new DistrictCard("Laboratory", DistrictCard.Color.PURPLE, 5));
        
        // Setting a SchoolOfMagic color should have no effect if building isn't present
        assertFalse(player.hasAllColors(DistrictCard.Color.RED, null), 
                  "Should not consider School of Magic color if building not in city");
    }
    
    /**
     * Test with Haunted City but without the building in city
     */
    @Test
    public void testHasAllColorsWithNonExistentHauntedCity() {
        // Add 4 colors, missing YELLOW but no Haunted City in city
        player.getCity().add(new DistrictCard("Tavern", DistrictCard.Color.GREEN, 1));
        player.getCity().add(new DistrictCard("Church", DistrictCard.Color.BLUE, 2));
        player.getCity().add(new DistrictCard("Watchtower", DistrictCard.Color.RED, 3));
        player.getCity().add(new DistrictCard("Laboratory", DistrictCard.Color.PURPLE, 5));
        
        // Setting a HauntedCity color should have no effect if building isn't present
        assertFalse(player.hasAllColors(null, DistrictCard.Color.YELLOW), 
                  "Should not consider Haunted City color if building not in city");
    }
} 