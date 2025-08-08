package citadels.character;

import citadels.Game;
import citadels.cards.DistrictCard;
import citadels.player.Player;

/**
 * The King character in Citadels.
 * Gains one gold for each yellow (noble) district in their city.
 * Receives the crown token and will be the first to choose characters on the next round.
 */
public class King extends AbstractCharacter {

    /**
     * Creates a new King character.
     */
    public King() {
        super(4, "King", "Gains one gold for each yellow (noble) district in their city. " +
                "Receives the crown token and will be the first to choose characters on the next round.");
    }

    @Override
    public int getNumber() {
        return 4;
    }

    @Override
    public void beginTurn(Player player, Game game) {
        // Count yellow (noble) districts in the player's city
        int yellowDistricts = 0;
        for (DistrictCard district : player.getCity()) {
            if (district.getColor() == DistrictCard.Color.YELLOW) {
                yellowDistricts++;
            }
        }
        if (yellowDistricts > 0) {
            player.addGold(yellowDistricts);
            System.out.println("Player " + (game.getPlayers().indexOf(player) + 1) +
                    " received " + yellowDistricts + " gold from yellow districts.");
        }
    }

    @Override
    public boolean useSpecialAbility(Player player, Game game, String[] args) {
        // The King's special ability is automatically applied,
        // so there's no need for the player to use it manually
        game.getGameUI().showMessage("The King's ability is passive and happens automatically.");
        return false;
    }

    @Override
    public void endTurn(Player player, Game game) {
        // No special end turn actions for King
    }

    @Override
    public void useAbility(Game game) {
        System.out.println("The King's ability is passive and happens automatically.");
    }
}