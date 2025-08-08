package citadels.character;

import citadels.Game;
import citadels.cards.DistrictCard;
import citadels.player.Player;

/**
 * The Bishop character in Citadels.
 * Gains one gold for each blue (religious) district in their city.
 * Buildings cannot be destroyed by the Warlord, unless killed by the Assassin.
 */
public class Bishop extends AbstractCharacter {

    /**
     * Creates a new Bishop character.
     */
    public Bishop() {
        super(5, "Bishop", "Gains one gold for each blue (religious) district in their city. " +
                "Buildings cannot be destroyed by the Warlord, unless killed by the Assassin.");
    }

    @Override
    public int getNumber() {
        return 5;
    }

    @Override
    public void beginTurn(Player player, Game game) {
        // Count blue (religious) districts in the player's city
        int blueDistricts = 0;
        for (DistrictCard district : player.getCity()) {
            if (district.getColor() == DistrictCard.Color.BLUE) {
                blueDistricts++;
            }
        }
        if (blueDistricts > 0) {
            player.addGold(blueDistricts);
            System.out.println("Player " + (game.getPlayers().indexOf(player) + 1) +
                    " received " + blueDistricts + " gold from blue districts.");
        }
    }

    @Override
    public boolean useSpecialAbility(Player player, Game game, String[] args) {
        System.out.println("The Bishop's ability is passive and happens automatically.");
        return false;
    }

    @Override
    public void endTurn(Player player, Game game) {
        // No special end turn actions for Bishop
    }

    /**
     * Checks if the Bishop's city is protected from the Warlord.
     * @return true if the Bishop is alive (not killed), false otherwise
     */
    public boolean isCityProtected() {
        // City is protected unless the Bishop was killed by the Assassin
        return !isKilled();
    }

    @Override
    public void useAbility(Game game) {
        System.out.println("The Bishop's ability is passive and happens automatically.");
    }
}