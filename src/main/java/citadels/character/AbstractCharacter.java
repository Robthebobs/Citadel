package citadels.character;

import citadels.Game;
import citadels.player.Player;

/**
 * Abstract base class for all characters in the Citadels game.
 * Provides common functionality for all characters.
 */
public abstract class AbstractCharacter implements Character {
    private final int rank;
    private final String name;
    private final String abilityDescription;
    private boolean killed;
    private boolean robbed;

    /**
     * Creates a new character with the specified properties.
     * @param rank the rank of the character (1-8)
     * @param name the name of the character
     * @param abilityDescription the description of the character's special ability
     */
    public AbstractCharacter(int rank, String name, String abilityDescription) {
        this.rank = rank;
        this.name = name;
        this.abilityDescription = abilityDescription;
        this.killed = false;
        this.robbed = false;
    }

    @Override
    public int getRank() {
        return rank;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String getAbilityDescription() {
        return abilityDescription;
    }

    @Override
    public boolean isKilled() {
        return killed;
    }

    @Override
    public void setKilled(boolean killed) {
        this.killed = killed;
    }

    @Override
    public boolean isRobbed() {
        return robbed;
    }

    @Override
    public void setRobbed(boolean robbed) {
        this.robbed = robbed;
    }

    @Override
    public void beginTurn(Player player, Game game) {
        // Default implementation does nothing
    }

    @Override
    public void endTurn(Player player, Game game) {
        // Default implementation does nothing
    }

    @Override
    public void useAbility(Game game) {
        // Default: do nothing or print a message
    }

    @Override
    public String toString() {
        return name;
    }
}