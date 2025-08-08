package citadels.player;

import citadels.cards.CharacterCard;
import citadels.cards.DistrictCard;
import citadels.character.Character;

import java.util.ArrayList;
import java.util.List;

/**
 * Base class for players in the Citadels game.D
 */
public abstract class Player {
    protected int id;
    protected String name;
    protected int gold;
    protected List<DistrictCard> hand;
    protected List<DistrictCard> city;
    protected CharacterCard character;
    protected Character activeCharacter;
    protected boolean hasBuiltDistrictThisTurn;

    public Player(int id) {
        this.id = id;
        this.name = "Player " + id;
        this.gold = 0;
        this.hand = new ArrayList<>();
        this.city = new ArrayList<>();
        this.character = null;
        this.activeCharacter = null;
        this.hasBuiltDistrictThisTurn = false;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getGold() {
        return gold;
    }

    public void addGold(int amount) {
        this.gold += amount;
    }

    public void removeGold(int amount) {
        this.gold = Math.max(0, this.gold - amount);
    }

    public List<DistrictCard> getHand() {
        return hand;
    }

    public void addCardToHand(DistrictCard card) {
        hand.add(card);
    }

    public void removeCardFromHand(DistrictCard card) {
        hand.remove(card);
    }

    public List<DistrictCard> getCity() {
        return city;
    }

    /**
     * Takes income (2 gold) from the treasury.
     */
    public void takeIncome() {
        gold += 2;
    }

    /**
     * Takes cards from the district deck.
     * @param deck The district deck to draw from
     */
    public void takeCards(List<DistrictCard> deck) {
        if (deck != null && !deck.isEmpty()) {
            hand.addAll(deck);
        }
    }

    /**
     * Checks if the player can build a district.
     * @param card The district card to check
     * @return true if the player can build the district, false otherwise
     */
    public boolean canBuildDistrict(DistrictCard card) {
        // Calculate effective cost after applying any discounts
        int effectiveCost = calculateEffectiveCost(card);
        
        // Check if player has enough gold for the effective cost
        if (gold < effectiveCost) {
            return false;
        }
        
        // Check for duplicates
        for (DistrictCard builtCard : city) {
            if (builtCard.getName().equals(card.getName())) {
                return false;
            }
        }
        
        return true;
    }

    /**
     * Builds a district from the player's hand.
     * @param card The district card to build
     * @return true if the district was built successfully, false otherwise
     */
    public boolean buildDistrict(DistrictCard card) {
        if (canBuildDistrict(card)) {
            try {
                // Calculate effective cost with Factory discount
                int effectiveCost = calculateEffectiveCost(card);
                
                gold -= effectiveCost;
                if (hand.remove(card)) {
                    city.add(card);
                    return true;
                }
                // If card removal failed, restore the gold
                gold += effectiveCost;
            } catch (Exception e) {
                // If any error occurs, restore the gold (using original cost for safety)
                gold += card.getCost();
            }
        }
        return false;
    }

    /**
     * Calculates the effective cost of a district after applying any discounts.
     * @param card The district card to calculate cost for
     * @return The effective cost after all discounts
     */
    public int calculateEffectiveCost(DistrictCard card) {
        // Calculate the cost accounting for any discounts like Factory
        int effectiveCost = card.getCost();
        
        // Apply Factory discount for purple districts
        if (card.getColor() == DistrictCard.Color.PURPLE) {
            // Check if player has Factory
            for (DistrictCard built : city) {
                if (built.getName().equals("Factory")) {
                    // Factory reduces cost of other purple districts by 1
                    effectiveCost = Math.max(0, effectiveCost - 1);
                    break;
                }
            }
        }
        
        // Apply Quarry discount for all districts
        for (DistrictCard built : city) {
            if (built.getName().equals("Quarry")) {
                // Quarry reduces cost of all districts by 1
                effectiveCost = Math.max(0, effectiveCost - 1);
                break;
            }
        }
        
        return effectiveCost;
    }

    public CharacterCard getCharacter() {
        return character;
    }

    public void setCharacter(CharacterCard character) {
        this.character = character;
    }

    /**
     * Gets the player's active character.
     * @return The player's active character, or null if none
     */
    public Character getActiveCharacter() {
        return activeCharacter;
    }

    /**
     * Sets the player's active character.
     * @param activeCharacter The character to set as active
     */
    public void setActiveCharacter(Character activeCharacter) {
        this.activeCharacter = activeCharacter;
    }

    /**
     * Checks if the player has already built a district in the current turn.
     * @return true if the player has built a district this turn, false otherwise
     */
    public boolean hasBuiltDistrictThisTurn() {
        return hasBuiltDistrictThisTurn;
    }

    /**
     * Sets whether the player has built a district in the current turn.
     * @param hasBuiltDistrictThisTurn Whether the player has built a district
     */
    public void setHasBuiltDistrictThisTurn(boolean hasBuiltDistrictThisTurn) {
        this.hasBuiltDistrictThisTurn = hasBuiltDistrictThisTurn;
    }

    /**
     * Checks if the player has districts of all five colors.
     * This handles special district cases like School of Magic and Haunted City.
     *
     * @param chosenColorForSchoolOfMagic The color chosen for School of Magic, or null if not applicable
     * @param chosenColorForHauntedCity The color chosen for Haunted City, or null if not applicable
     * @return true if the player has all colors, false otherwise
     */
    public boolean hasAllColors(DistrictCard.Color chosenColorForSchoolOfMagic, DistrictCard.Color chosenColorForHauntedCity) {
        boolean[] colors = new boolean[5]; // red, blue, green, yellow, purple
        boolean hasSchoolOfMagic = false;
        boolean hasHauntedCity = false;
        
        // First pass: check regular districts and identify special ones
        for (DistrictCard district : city) {
            switch (district.getColor()) {
                case RED: colors[0] = true; break;
                case BLUE: colors[1] = true; break;
                case GREEN: colors[2] = true; break;
                case YELLOW: colors[3] = true; break;
                case PURPLE: colors[4] = true; break;
            }
            
            // Check for special districts that can count as any color
            if (district.getName().equals("School of Magic")) {
                hasSchoolOfMagic = true;
            } else if (district.getName().equals("Haunted City")) {
                hasHauntedCity = true;
            }
        }
        
        // Apply School of Magic color choice if set
        if (hasSchoolOfMagic && chosenColorForSchoolOfMagic != null) {
            switch (chosenColorForSchoolOfMagic) {
                case RED: colors[0] = true; break;
                case BLUE: colors[1] = true; break;
                case GREEN: colors[2] = true; break;
                case YELLOW: colors[3] = true; break;
                case PURPLE: colors[4] = true; break;
            }
        }
        
        // Apply Haunted City color choice if set
        if (hasHauntedCity && chosenColorForHauntedCity != null) {
            switch (chosenColorForHauntedCity) {
                case RED: colors[0] = true; break;
                case BLUE: colors[1] = true; break;
                case GREEN: colors[2] = true; break;
                case YELLOW: colors[3] = true; break;
                case PURPLE: colors[4] = true; break;
            }
        }
        
        return colors[0] && colors[1] && colors[2] && colors[3] && colors[4];
    }

    public abstract int calculateScore();
    public abstract int chooseCharacter(List<CharacterCard> characterDeck);
} 