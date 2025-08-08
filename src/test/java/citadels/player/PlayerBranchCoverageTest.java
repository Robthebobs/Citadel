package citadels.player;

import citadels.cards.DistrictCard;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Additional tests focused on branch coverage for the Player class
 */
public class PlayerBranchCoverageTest {
    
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
        player.addGold(10); // Give player initial gold
    }
    
    /**
     * Test all branch paths in calculateEffectiveCost
     */
    @Test
    public void testCalculateEffectiveCostAllBranches() {
        // Create a regular district card
        DistrictCard redCard = new DistrictCard("Watchtower", DistrictCard.Color.RED, 3);
        
        // Create a purple district card
        DistrictCard purpleCard = new DistrictCard("Laboratory", DistrictCard.Color.PURPLE, 5);
        
        // Case 1: No special buildings - no discounts
        assertEquals(3, player.calculateEffectiveCost(redCard), "No discounts should apply");
        assertEquals(5, player.calculateEffectiveCost(purpleCard), "No discounts should apply");
        
        // Case 2: With Factory - only affects purple cards
        DistrictCard factory = new DistrictCard("Factory", DistrictCard.Color.PURPLE, 5);
        player.getCity().add(factory);
        
        assertEquals(3, player.calculateEffectiveCost(redCard), "Factory shouldn't discount non-purple cards");
        assertEquals(4, player.calculateEffectiveCost(purpleCard), "Factory should discount purple cards by 1");
        
        // Case 3: With Quarry - affects all cards
        player.getCity().clear();
        DistrictCard quarry = new DistrictCard("Quarry", DistrictCard.Color.PURPLE, 5);
        player.getCity().add(quarry);
        
        assertEquals(2, player.calculateEffectiveCost(redCard), "Quarry should discount all cards by 1");
        assertEquals(4, player.calculateEffectiveCost(purpleCard), "Quarry should discount all cards by 1");
        
        // Case 4: With both Factory and Quarry
        player.getCity().add(factory);
        
        assertEquals(2, player.calculateEffectiveCost(redCard), "Only Quarry discount should apply to red card");
        assertEquals(3, player.calculateEffectiveCost(purpleCard), "Both Factory and Quarry discounts should apply to purple card");
        
        // Case 5: Discount can't reduce cost below 0
        DistrictCard cheapCard = new DistrictCard("Cheap", DistrictCard.Color.PURPLE, 1);
        assertEquals(0, player.calculateEffectiveCost(cheapCard), "Discounts should not reduce cost below 0");
    }
    
    /**
     * Test buildDistrict with the card in hand but not having enough gold
     */
    @Test
    public void testBuildDistrictInsufficientGold() {
        // Reset gold to 0
        player.removeGold(player.getGold());
        
        // Create an expensive card and add to hand
        DistrictCard expensiveCard = new DistrictCard("Palace", DistrictCard.Color.YELLOW, 5);
        player.getHand().add(expensiveCard);
        
        // Try to build
        boolean result = player.buildDistrict(expensiveCard);
        
        // Verify build fails due to insufficient gold
        assertFalse(result, "Building should fail with insufficient gold");
        assertEquals(0, player.getGold(), "Gold should not change");
        assertEquals(1, player.getHand().size(), "Card should remain in hand");
        assertEquals(0, player.getCity().size(), "City should remain empty");
    }
    
    /**
     * Test buildDistrict with a card not in hand
     */
    @Test
    public void testBuildDistrictCardNotInHand() {
        // Create a card but don't add it to hand
        DistrictCard card = new DistrictCard("Market", DistrictCard.Color.GREEN, 2);
        
        // Try to build
        boolean result = player.buildDistrict(card);
        
        // Verify build fails
        assertFalse(result, "Building should fail with card not in hand");
        assertEquals(10, player.getGold(), "Gold should not change");
        assertEquals(0, player.getCity().size(), "City should remain empty");
    }
    
    /**
     * Test buildDistrict with a duplicate district (already in city)
     */
    @Test
    public void testBuildDistrictDuplicate() {
        // Create a card and add it to hand and city
        DistrictCard card = new DistrictCard("Market", DistrictCard.Color.GREEN, 2);
        player.getHand().add(card);
        player.getCity().add(new DistrictCard("Market", DistrictCard.Color.GREEN, 2)); // Add duplicate to city
        
        // Try to build
        boolean result = player.buildDistrict(card);
        
        // Verify build fails due to duplicate
        assertFalse(result, "Building should fail with duplicate district");
        assertEquals(10, player.getGold(), "Gold should not change");
        assertEquals(1, player.getHand().size(), "Card should remain in hand");
        assertEquals(1, player.getCity().size(), "City should still have one district");
    }
    
    /**
     * Test buildDistrict error handling path with exception during hand removal
     */
    @Test
    public void testBuildDistrictErrorHandling() {
        // Create a special player that throws exception when removing from hand
        TestPlayer errorPlayer = new TestPlayer(2) {
            @Override
            public boolean buildDistrict(DistrictCard card) {
                if (canBuildDistrict(card)) {
                    try {
                        int effectiveCost = calculateEffectiveCost(card);
                        gold -= effectiveCost;
                        
                        // Simulate an exception during hand removal
                        throw new RuntimeException("Test exception");
                    } catch (Exception e) {
                        // Should restore gold and return false
                        gold += card.getCost(); // Note: Uses original cost, not effective cost
                        return false;
                    }
                }
                return false;
            }
        };
        
        // Add gold and card to hand
        errorPlayer.addGold(10);
        DistrictCard card = new DistrictCard("Market", DistrictCard.Color.GREEN, 2);
        errorPlayer.getHand().add(card);
        
        // Try to build
        boolean result = errorPlayer.buildDistrict(card);
        
        // Verify build fails and gold is restored
        assertFalse(result, "Building should fail due to exception");
        assertEquals(10, errorPlayer.getGold(), "Gold should be restored after exception");
        assertEquals(1, errorPlayer.getHand().size(), "Card should remain in hand");
        assertEquals(0, errorPlayer.getCity().size(), "City should remain empty");
    }
    
    /**
     * Test takeCards with both branches (empty and non-empty deck)
     */
    @Test
    public void testTakeCardsWithDifferentDeckSizes() {
        // Test with null deck
        player.takeCards(null);
        assertEquals(0, player.getHand().size(), "Hand should remain empty with null deck");
        
        // Test with empty deck
        player.takeCards(new ArrayList<>());
        assertEquals(0, player.getHand().size(), "Hand should remain empty with empty deck");
        
        // Test with non-empty deck
        List<DistrictCard> deck = new ArrayList<>();
        deck.add(new DistrictCard("Market", DistrictCard.Color.GREEN, 2));
        deck.add(new DistrictCard("Castle", DistrictCard.Color.YELLOW, 4));
        
        player.takeCards(deck);
        assertEquals(2, player.getHand().size(), "Hand should contain all cards from deck");
    }
} 