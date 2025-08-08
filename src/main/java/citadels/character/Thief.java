package citadels.character;

import citadels.Game;
import citadels.player.Player;

/**
 * The Thief character in Citadels.
 * Can choose to rob another character, taking all their gold when they take their turn.
 */
public class Thief extends AbstractCharacter {

    private int targetRank;

    /**
     * Creates a new Thief character.
     */
    public Thief() {
        super(2, "Thief", "Select another character whom you wish to rob. " +
                "When a player reveals that character to take his turn, " +
                "you immediately take all of his gold. " +
                "You cannot rob the Assassin or the killed character.");
        this.targetRank = -1;
    }

    @Override
    public void beginTurn(Player player, Game game) {
        // No special beginning turn actions for Thief
    }

    @Override
    public boolean useSpecialAbility(Player player, Game game, String[] args) {
        if (args.length < 1) {
            return false;
        }

        try {
            int rank = Integer.parseInt(args[0]);

            // Validate the input
            if (rank < 3 || rank > 8) {
                game.getGameUI().showMessage("You must choose a character with rank 3-8.");
                return false;
            }

            // Cannot steal from the Assassin or the killed character
            Character targetCharacter = game.getCharacter(rank);
            if (targetCharacter == null) {
                // No error message needed, ability counts as used
                return true;
            }

            if (rank == 1) {
                game.getGameUI().showMessage("The Thief cannot target the Assassin.");
                return false;
            }

            if (targetCharacter.isKilled()) {
                game.getGameUI().showMessage("The Thief cannot target a character that has been killed.");
                return false;
            }

            // Set the target character to be robbed
            targetCharacter.setRobbed(true);
            this.targetRank = rank;

            // Display message with player number for bots
            if (player instanceof citadels.player.HumanPlayer) {
                game.getGameUI().showMessage("You chose to steal from the " + game.getCharacterName(rank));
            } else {
                int playerNumber = game.getPlayers().indexOf(player) + 1;
                game.getGameUI().showMessage("Player " + playerNumber + " chose to steal from the " + game.getCharacterName(rank));
            }
            return true;

        } catch (NumberFormatException e) {
            game.getGameUI().showMessage("Invalid character rank.");
            return false;
        }
    }

    @Override
    public void endTurn(Player player, Game game) {
        // No special end turn actions for Thief
    }

    /**
     * Gets the rank of the character that the Thief has chosen to rob.
     * @return the rank of the target character, or -1 if no target has been chosen
     */
    public int getTargetRank() {
        return targetRank;
    }

    @Override
    public void useAbility(Game game) {
        System.out.println("The Thief's ability is used via the action command.");
    }

    @Override
    public int getNumber() {
        return 2;
    }
}