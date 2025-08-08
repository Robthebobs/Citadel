package citadels.character;

import citadels.player.Player;
import citadels.Game;

/**
 * Represents a character card in the Citadels game.
 * Each character has a ranke, name, and special ability.
 */
public interface Character {
    /**
     * Gets the rank of the character (1-8).
     * @return the character's rank
     */
    int getRank();

    /**
     * Gets the name of the character.
     * @return the character's name
     */
    String getName();

    /**
     * Gets the number of the character.
     * @return The character's number
     */
    int getNumber();

    /**
     * Gets the description of the character's special ability.
     * @return the description of the special ability
     */
    String getAbilityDescription();

    /**
     * Called at the beginning of the character's turn to perform any automatic
     * actions (like gaining gold for districts of a certain color).
     * @param player the player who chose this character
     * @param game the current game state
     */
    void beginTurn(Player player, Game game);

    /**
     * Called when the player wants to use the character's special ability.
     * @param player the player who chose this character
     * @param game the current game state
     * @param args additional arguments for the ability
     * @return true if the ability was successfully used, false otherwise
     */
    boolean useSpecialAbility(Player player, Game game, String[] args);

    /**
     * Called at the end of the character's turn.
     * @param player the player who chose this character
     * @param game the current game state
     */
    void endTurn(Player player, Game game);

    /**
     * Checks if this character has been killed by the Assassin.
     * @return true if the character has been killed, false otherwise
     */
    boolean isKilled();

    /**
     * Sets whether this character has been killed by the Assassin.
     * @param killed true if the character has been killed, false otherwise
     */
    void setKilled(boolean killed);

    /**
     * Checks if this character has been robbed by the Thief.
     * @return true if the character has been robbed, false otherwise
     */
    boolean isRobbed();

    /**
     * Sets whether this character has been robbed by the Thief.
     * @param robbed true if the character has been robbed, false otherwise
     */
    void setRobbed(boolean robbed);

    /**
     * Uses the character's ability.
     * @param game The game instance
     */
    void useAbility(Game game);
}