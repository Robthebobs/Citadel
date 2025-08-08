package citadels.character;

import citadels.Game;
import citadels.player.Player;

/**
 * The Assassin character in Citadels.
 * Can choose to kill another character, preventing them from taking their turn.
 */
public class Assassin extends AbstractCharacter {

    /**
     * Creates a new Assassin character.
     */
    public Assassin() {
        super(1, "Assassin", "Select another character whom you wish to kill. " +
                "The killed character loses their turn.");
    }

    @Override
    public int getNumber() {
        return 1;
    }

    @Override
    public void beginTurn(Player player, Game game) {
        // No special beginning turn actions for Assassin
    }

    @Override
    public boolean useSpecialAbility(Player player, Game game, String[] args) {
        if (args.length < 1) {
            return false;
        }

        try {
            int targetRank = Integer.parseInt(args[0]);

            // Validate the input
            if (targetRank < 2 || targetRank > 8) {
                game.getGameUI().showMessage("You must choose a character with rank 2-8.");
                return false;
            }

            // Find the target character
            Character targetCharacter = game.getCharacter(targetRank);
            if (targetCharacter == null) {
                // No error message needed, ability counts as used
                return true;
            }

            // Kill the target character
            targetCharacter.setKilled(true);

            // Display message with player number for bots
            if (player instanceof citadels.player.HumanPlayer) {
                game.getGameUI().showMessage("You chose to kill the " + game.getCharacterName(targetRank));
            } else {
                int playerNumber = game.getPlayers().indexOf(player) + 1;
                game.getGameUI().showMessage("Player " + playerNumber + " chose to kill the " + game.getCharacterName(targetRank));
            }
            return true;

        } catch (NumberFormatException e) {
            game.getGameUI().showMessage("Invalid character rank.");
            return false;
        }
    }

    @Override
    public void endTurn(Player player, Game game) {
        // No special end turn actions for Assassin
    }

    @Override
    public void useAbility(Game game) {
        // For UI-triggered ability, print a message
        System.out.println("The Assassin's ability is used via the action command.");
    }
}