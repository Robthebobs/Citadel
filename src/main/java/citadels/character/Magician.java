package citadels.character;

import citadels.Game;
import citadels.cards.DistrictCard;
import citadels.player.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * The Magician character in Citadels.
 * Can either exchange their hand with another player's, or discard any number of district cards
 * and draw an equal number of cards from the district deck.
 */
public class Magician extends AbstractCharacter {

    /**
     * Creates a new Magician character.
     */
    public Magician() {
        super(3, "Magician", "Can either exchange hand with another player, " +
                "or discard any number of district cards to draw an equal number from the deck.");
    }

    @Override
    public int getNumber() {
        return 3;
    }

    @Override
    public void beginTurn(Player player, Game game) {
        // No special beginning turn actions for Magician
    }

    @Override
    public boolean useSpecialAbility(Player player, Game game, String[] args) {
        if (args.length < 1) {
            game.getGameUI().showMessage("Usage: action swap <player number> OR action redraw <id1,id2,...>");
            return false;
        }

        String action = args[0].toLowerCase();

        if ("swap".equals(action)) {
            return swapHands(player, game, args);
        } else if ("redraw".equals(action)) {
            return redrawCards(player, game, args);
        } else {
            game.getGameUI().showMessage("Invalid action. Use 'swap' or 'redraw'.");
            return false;
        }
    }

    /**
     * Swaps the player's hand with another player's hand.
     * @param player the player using the ability
     * @param game the current game state
     * @param args the arguments for the ability (should contain the target player number)
     * @return true if the ability was successfully used, false otherwise
     */
    private boolean swapHands(Player player, Game game, String[] args) {
        if (args.length < 2) {
            game.getGameUI().showMessage("Usage: action swap <player number>");
            return false;
        }

        try {
            int targetPlayerIndex = Integer.parseInt(args[1]);

            // Validate the target player
            if (targetPlayerIndex < 1 || targetPlayerIndex > game.getPlayers().size()) {
                game.getGameUI().showMessage("Invalid player number.");
                return false;
            }

            // Adjust index (1-based to 0-based)
            targetPlayerIndex--;

            // Cannot swap with yourself
            if (game.getPlayers().indexOf(player) == targetPlayerIndex) {
                game.getGameUI().showMessage("You cannot swap cards with yourself.");
                return false;
            }

            Player targetPlayer = game.getPlayers().get(targetPlayerIndex);

            // Perform the swap
            List<DistrictCard> playersHand = new ArrayList<>(player.getHand());
            List<DistrictCard> targetHand = new ArrayList<>(targetPlayer.getHand());

            player.getHand().clear();
            player.getHand().addAll(targetHand);

            targetPlayer.getHand().clear();
            targetPlayer.getHand().addAll(playersHand);

            game.getGameUI().showMessage("Swapped hands with Player " + (targetPlayerIndex + 1));
            return true;

        } catch (NumberFormatException e) {
            game.getGameUI().showMessage("Invalid player number.");
            return false;
        }
    }

    /**
     * Discards the specified district cards and draws an equal number from the deck.
     * @param player the player using the ability
     * @param game the current game state
     * @param args the arguments for the ability (should contain the card indices to discard)
     * @return true if the ability was successfully used, false otherwise
     */
    private boolean redrawCards(Player player, Game game, String[] args) {
        if (args.length < 2) {
            game.getGameUI().showMessage("Usage: action redraw <id1,id2,...>");
            return false;
        }

        // Parse the card indices
        String[] cardIndicesStr = args[1].split(",");
        List<Integer> cardIndices = new ArrayList<>();

        try {
            for (String indexStr : cardIndicesStr) {
                int index = Integer.parseInt(indexStr.trim());
                // Adjust index (1-based to 0-based)
                cardIndices.add(index - 1);
            }
        } catch (NumberFormatException e) {
            game.getGameUI().showMessage("Invalid card indices.");
            return false;
        }

        // Validate the card indices
        for (int index : cardIndices) {
            if (index < 0 || index >= player.getHand().size()) {
                game.getGameUI().showMessage("Invalid card index: " + (index + 1));
                return false;
            }
        }

        // Sort indices in descending order to avoid shifting issues when removing
        cardIndices.sort((a, b) -> b - a);

        // Remove the specified cards
        List<DistrictCard> discardedCards = new ArrayList<>();
        for (int index : cardIndices) {
            discardedCards.add(player.getHand().remove(index));
        }

        // Draw an equal number of new cards
        for (int i = 0; i < discardedCards.size(); i++) {
            DistrictCard newCard = game.getDistrictDeck().draw();
            if (newCard != null) {
                player.getHand().add(newCard);
            }
        }

        // Put discarded cards at the bottom of the deck
        for (DistrictCard card : discardedCards) {
            game.getDistrictDeck().returnToBottom(card);
        }

        game.getGameUI().showMessage("Discarded " + discardedCards.size() +
                " cards and drew " + discardedCards.size() + " new cards.");
        return true;
    }

    @Override
    public void endTurn(Player player, Game game) {
        // No special end turn actions for Magician
    }

    @Override
    public void useAbility(Game game) {
        System.out.println("The Magician's ability is used via the action command.");
    }
}