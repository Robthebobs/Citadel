package citadels.factory;

import citadels.cards.CharacterCard;
import citadels.character.*;

/**
 * Factory class for creating character instances based on character cards.
 * This centralizes character creation logic and makes it easier to maintain.
 */
public class CharacterFactory {
    
    /**
     * Creates a character logic instance based on a character card.
     * 
     * @param card The character card to create a logic instance for
     * @return The appropriate character logic instance, or null if no match is found
     */
    public static citadels.character.Character createCharacter(CharacterCard card) {
        if (card == null) {
            return null;
        }
        
        switch (card.getName().toLowerCase()) {
            case "assassin": return new Assassin();
            case "thief": return new Thief();
            case "magician": return new Magician();
            case "king": return new King();
            case "bishop": return new Bishop();
            case "merchant": return new Merchant();
            case "architect": return new Architect();
            case "warlord": return new Warlord();
            default: return null;
        }
    }
} 