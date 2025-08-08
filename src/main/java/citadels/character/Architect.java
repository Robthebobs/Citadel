package citadels.character;

import citadels.Game;
import citadels.cards.DistrictCard;
import citadels.player.Player;

/**
 * The Architect character in Citadels.
 * Gains two extra district cards.
 * Can build up to 3 districts per turn.
 */
public class Architect extends AbstractCharacter {

    private int districtsBuilt;

    /**
     * Creates a new Architect character.
     */
    public Architect() {
        super(7, "Architect", "Gains two extra district cards. " +
                "Can build up to 3 districts per turn.");
        this.districtsBuilt = 0;
    }

    @Override
    public int getNumber() {
        return 7;
    }

    @Override
    public void beginTurn(Player player, Game game) {
        // Reset districts built counter
        this.districtsBuilt = 0;

        // Draw two extra district cards
        for (int i = 0; i < 2; i++) {
            DistrictCard card = game.getDistrictDeck().draw();
            if (card != null) {
                player.getHand().add(card);
            }
        }

        game.getGameUI().showMessage("Player " + (game.getPlayers().indexOf(player) + 1) +
                " drew 2 cards for architect action");
    }

    @Override
    public boolean useSpecialAbility(Player player, Game game, String[] args) {
        // The Architect's special ability is automatically applied,
        // so there's no need for the player to use it manually
        game.getGameUI().showMessage("The Architect's ability is passive and happens automatically.");
        return false;
    }

    @Override
    public void endTurn(Player player, Game game) {
        // Reset districts built counter at the end of turn
        this.districtsBuilt = 0;
    }

    /**
     * Records that a district has been built this turn.
     */
    public void districtBuilt() {
        this.districtsBuilt++;
    }

    /**
     * Checks if the Architect can build another district this turn.
     * @return true if the Architect can build another district, false otherwise
     */
    public boolean canBuildMoreDistricts() {
        return districtsBuilt < 3;
    }

    /**
     * Gets the number of districts the Architect has built this turn.
     * @return the number of districts built
     */
    public int getDistrictsBuilt() {
        return districtsBuilt;
    }

    /**
     * Gets the maximum number of districts the Architect can build per turn.
     * @return the maximum number of districts
     */
    public int getMaxDistrictsPerTurn() {
        return 3;
    }

    @Override
    public void useAbility(Game game) {
        System.out.println("The Architect's ability is passive and happens automatically.");
    }
}