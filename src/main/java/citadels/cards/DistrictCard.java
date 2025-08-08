package citadels.cards;

import java.util.Objects;

/**
 * Represents a district card in the Citadels game.
 */
public class DistrictCard extends Card {
    public enum Color {
        YELLOW, // Noble
        BLUE,   // Religious
        GREEN,  // Trade
        RED,    // Military
        PURPLE  // Special
    }

    private Color color;
    private int cost;
    private String specialAbility; // Only for purple cards

    /**
     * Default constructor for Jackson deserialization.
     */
    public DistrictCard() {
        super(); // Use Card's default constructor instead of passing empty string
        this.color = Color.YELLOW; // Default value, will be overridden
        this.cost = 0; // Default value, will be overridden
    }

    /**
     * Constructor for DistrictCard.
     * @param name The name of the district
     * @param color The color of the district
     * @param cost The cost in gold to build this district
     */
    public DistrictCard(String name, Color color, int cost) {
        super(name);
        if (color == null) {
            throw new NullPointerException("District color cannot be null");
        }
        if (cost < 0) {
            throw new IllegalArgumentException("District cost cannot be negative");
        }
        this.color = color;
        this.cost = cost;
        this.specialAbility = null;
    }

    /**
     * Constructor for DistrictCard with special ability.
     * @param name The name of the district
     * @param color The color of the district
     * @param cost The cost in gold to build this district
     * @param specialAbility Description of the special ability
     */
    public DistrictCard(String name, Color color, int cost, String specialAbility) {
        super(name);
        if (color == null) {
            throw new NullPointerException("District color cannot be null");
        }
        if (cost < 0) {
            throw new IllegalArgumentException("District cost cannot be negative");
        }
        this.color = color;
        this.cost = cost;
        this.specialAbility = specialAbility;
    }

    /**
     * Gets the color of the district.
     * @return The district's color
     */
    public Color getColor() {
        return color;
    }

    /**
     * Sets the color of the district. Used by Jackson for deserialization.
     * @param color The color to set
     */
    public void setColor(Color color) {
        this.color = color;
    }

    /**
     * Gets the cost in gold to build this district.
     * @return The cost in gold
     */
    public int getCost() {
        return cost;
    }

    /**
     * Sets the cost in gold to build this district. Used by Jackson for deserialization.
     * @param cost The cost to set
     */
    public void setCost(int cost) {
        this.cost = cost;
    }

    /**
     * Gets the special ability description.
     * @return The special ability or null if none
     */
    public String getSpecialAbility() {
        return specialAbility;
    }

    /**
     * Sets the special ability description. Used by Jackson for deserialization.
     * @param specialAbility The special ability to set
     */
    public void setSpecialAbility(String specialAbility) {
        this.specialAbility = specialAbility;
    }

    /**
     * Checks if this district has a special ability.
     * @return True if it has a special ability (is purple), false otherwise
     */
    public boolean hasSpecialAbility() {
        return color == Color.PURPLE && specialAbility != null;
    }

    /**
     * Returns a string representation of this district card.
     * @return String representation
     */
    @Override
    public String toString() {
        String colorName = color.toString().toLowerCase();
        return getName() + " [" + colorName + cost + "]";
    }

    /**
     * Returns a detailed string representation of this district card.
     * @return Detailed string representation
     */
    public String toDetailedString() {
        String colorName = color.toString().toLowerCase();
        return getName() + " (" + colorName + "), cost: " + cost;
    }
    
    /**
     * Compares this district card to another object for equality.
     * @param obj The object to compare with
     * @return true if the objects are equal, false otherwise
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        if (!super.equals(obj)) return false;
        
        DistrictCard that = (DistrictCard) obj;
        return cost == that.cost && 
               color == that.color && 
               Objects.equals(specialAbility, that.specialAbility);
    }
    
    /**
     * Generates a hash code for this district card.
     * @return The hash code
     */
    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), color, cost, specialAbility);
    }

    public static Color parseColor(String color) {
        switch (color.toLowerCase()) {
            case "yellow": return Color.YELLOW;
            case "blue": return Color.BLUE;
            case "green": return Color.GREEN;
            case "red": return Color.RED;
            case "purple": return Color.PURPLE;
            default: throw new IllegalArgumentException("Unknown color: " + color);
        }
    }
}