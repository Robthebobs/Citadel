package citadels.player;

import citadels.cards.CharacterCard;
import citadels.cards.DistrictCard;

import java.util.List;
import java.util.Scanner;

/**
 * Represents a human player in the Citadels game.
 */
public class HumanPlayer extends Player {
    public HumanPlayer(int id) {
        super(id);
    }

    @Override
    public void takeIncome() {
        addGold(2);
    }

    @Override
    public void takeCards(List<DistrictCard> deck) {
        if (deck.size() >= 2) {
            addCardToHand(deck.remove(0));
            addCardToHand(deck.remove(0));
        }
    }

    @Override
    public int calculateScore() {
        // We now calculate scores in the Game.endGame method
        // This is kept for backward compatibility
        return 0;
    }

    @Override
    public int chooseCharacter(List<CharacterCard> characterDeck) {
        Scanner scanner = new Scanner(System.in);
        while (true) {
            try {
                System.out.print("Enter the number of the character you want to select: ");
                String input = scanner.nextLine().trim();
                int choice = Integer.parseInt(input);
                
                if (choice > 0 && choice <= characterDeck.size()) {
                    return choice - 1; // Convert to 0-based index
                } else {
                    System.out.println("Invalid choice. Please enter a number between 1 and " + characterDeck.size());
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number.");
            }
        }
    }
} 