package citadels.player;

import citadels.Game;
import citadels.cards.CharacterCard;
import citadels.cards.DistrictCard;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a computer-controlled player in the Citadels game.
 */
public class ComputerPlayer extends Player {
    public ComputerPlayer(int id) {
        super(id);
    }

    @Override
    public void takeIncome() {
        addGold(2);
    }

    @Override
    public void takeCards(List<DistrictCard> deck) {
        if (!deck.isEmpty()) {
            // Draw two cards and keep the one the bot wants
            if (deck.size() >= 2) {
                DistrictCard card1 = deck.remove(0);
                DistrictCard card2 = deck.remove(0);
                
                // Add both cards to hand - giving bots more options
                addCardToHand(card1);
                addCardToHand(card2);
            } else if (deck.size() == 1) {
                // Only one card left in the deck
                addCardToHand(deck.remove(0));
            }
        }
    }

    @Override
    public int calculateScore() {
        // Calculate total points from districts (sum of costs)
        int totalPoints = 0;
        for (DistrictCard card : city) {
            totalPoints += card.getCost();
            
            // Special district handling
            if (card.getColor() == DistrictCard.Color.PURPLE) {
                // Imperial Treasury special ability: 1 point per gold coin
                if (card.getName().equals("Imperial Treasury")) {
                    totalPoints += getGold();
                }
            }
        }
        
        // Check for all colors bonus (3 points)
        if (hasAllColors(null, null)) {
            totalPoints += 3;
        }
        
        // Check for city completion bonus (2 points)
        if (city.size() >= 8) {
            totalPoints += 2;
        }
        
        // Special district scoring is handled in Game.endGame()
        
        return totalPoints;
    }

    @Override
    public int chooseCharacter(List<CharacterCard> characterDeck) {
        // Always select the first available character
        return 0;
    }

    /**
     * Returns a string representation of this player.
     * @return String representation
     */
    @Override
    public String toString() {
        return "Player " + id + " (" + name + ")";
    }

    public CharacterCard selectCharacter(List<CharacterCard> availableCharacters) {
        return availableCharacters.get(0);
    }

    /**
     * Performs an action for the computer player.
     * @param game The current game state
     */
    public void performAction(Game game) {
        // 1. If we have less than 2 cards, take cards
        // 2. If we can build a district aAnd have enough gold, build it
        // 3. Otherwise, take income
        
        // First check if we need cards
        if (hand.size() < 2) {
            takeCards(game.getDistrictDeck().getCards());
            System.out.println("Player " + id + " drew cards");
            return;
        }
        
        // Find affordable districts to build
        List<DistrictCard> affordableCards = new ArrayList<>();
        
        for (DistrictCard card : hand) {
            if (canBuildDistrict(card)) {
                affordableCards.add(card);
            }
        }
        
        // If we can build, choose the most strategic one
        if (!affordableCards.isEmpty()) {
            // Prioritize by cost (higher cost is better if we can afford it)
            DistrictCard bestCard = affordableCards.get(0);
            for (DistrictCard card : affordableCards) {
                if (card.getCost() > bestCard.getCost()) {
                    bestCard = card;
                }
            }
            
            buildDistrict(bestCard);
            System.out.println("Player " + id + " built " + bestCard.getName());
        } else {
            // No affordable cards, take income
            takeIncome();
            System.out.println("Player " + id + " took income");
        }
    }
} 