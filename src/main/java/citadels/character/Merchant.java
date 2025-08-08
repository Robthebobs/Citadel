package citadels.character;

import citadels.Game;
import citadels.cards.DistrictCard;
import citadels.player.Player;

/**
 * The Merchant character in Citadels.
 * Gains one gold for each green (trade) district in their city.
 * Gains one extra gold.
 */
public class Merchant extends AbstractCharacter {

    /**
     * Creates a new Merchant character.
     */
    public Merchant() {
        super(6, "Merchant", "Gains one gold for each green (trade) district in their city. " +
                "Gains one extra gold.");
    }

    @Override
    public int getNumber() {
        return 6;
    }

    @Override
    public void beginTurn(Player player, Game game) {
        // Count green (trade) districts in the player's city
        int greenDistricts = 0;
        for (DistrictCard district : player.getCity()) {
            if (district.getColor() == DistrictCard.Color.GREEN) {
                greenDistricts++;
            }
        }
        if (greenDistricts > 0) {
            player.addGold(greenDistricts);
            System.out.println("Player " + (game.getPlayers().indexOf(player) + 1) +
                    " received " + greenDistricts + " gold from green districts.");
        }
        // Give the player one extra gold
        player.addGold(1);
        System.out.println("Player " + (game.getPlayers().indexOf(player) + 1) +
                " collected 1 gold from merchant action");
    }

    @Override
    public boolean useSpecialAbility(Player player, Game game, String[] args) {
        System.out.println("The Merchant's ability is passive and happens automatically.");
        return false;
    }

    @Override
    public void endTurn(Player player, Game game) {
        // No special end turn actions for Merchant
    }

    @Override
    public void useAbility(Game game) {
        System.out.println("The Merchant's ability is passive and happens automatically.");
    }
} 