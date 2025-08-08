package citadels.character;

import citadels.Game;
import citadels.cards.DistrictCard;
import citadels.player.Player;

import java.util.List;

/**
 * Represents the Warlord character in Citadels.
 * The Warlord can destroy a district by paying its cost minus 1.
 */
public class Warlord extends AbstractCharacter {

    /**
     * Creates a new Warlord character.
     */
    public Warlord() {
        super(8, "Warlord", "Can destroy a district by paying its cost minus 1. " +
                "Cannot destroy completed cities or certain districts.");
    }

    @Override
    public int getNumber() {
        return 8;
    }

    @Override
    public void beginTurn(Player player, Game game) {
        // The Warlord earns one gold for each military (red) district in their city
        int militaryDistricts = 0;
        for (citadels.cards.DistrictCard district : player.getCity()) {
            if (district.getColor() == citadels.cards.DistrictCard.Color.RED) {
                militaryDistricts++;
            }
        }
        if (militaryDistricts > 0) {
            player.addGold(militaryDistricts);
            System.out.println("The Warlord receives " + militaryDistricts +
                    " gold for military (red) districts.");
        }
    }

    @Override
    public boolean useSpecialAbility(Player player, Game game, String[] args) {
        if (isKilled()) {
            game.getGameUI().showMessage("The Warlord is dead and cannot use their ability.");
            return false;
        }

        // Check if enough arguments are provided
        if (args.length < 2) {
            game.getGameUI().showMessage("Specify target player and district to destroy. " +
                    "Usage: ability warlord <player_index> <district_index>");
            return false;
        }

        try {
            // Parse target player and district indices
            int targetPlayerIndex = Integer.parseInt(args[0]);
            int districtIndex = Integer.parseInt(args[1]);
            
            // Convert from 1-indexed to 0-indexed for internal use
            targetPlayerIndex = targetPlayerIndex - 1;
            districtIndex = districtIndex - 1;

            List<Player> players = game.getPlayers();

            // Validate target player index
            if (targetPlayerIndex < 0 || targetPlayerIndex >= players.size()) {
                game.getGameUI().showMessage("The Warlord chose player " + (targetPlayerIndex + 1) + ", " +
                        "but that player is not in the game.");
                return false;
            }

            Player targetPlayer = players.get(targetPlayerIndex);
            List<DistrictCard> targetCity = targetPlayer.getCity();

            // Validate district index
            if (districtIndex < 0 || districtIndex >= targetCity.size()) {
                game.getGameUI().showMessage("The Warlord chose district " + (districtIndex + 1) + ", " +
                        "but that district is not in the target city.");
                return false;
            }

            DistrictCard targetDistrict = targetCity.get(districtIndex);

            // Use Game's canDestroyDistrict method to check if destruction is allowed
            int destructionCost = game.canDestroyDistrict(player, targetPlayer, targetDistrict);
            if (destructionCost < 0) {
                return false;
            }

            // Execute the destruction
            player.removeGold(destructionCost);
            targetCity.remove(districtIndex);

            game.getGameUI().showMessage("The Warlord destroyed " + targetDistrict.getName() +
                    " in " + targetPlayer.getName() + "'s city for " + destructionCost + " gold.");

            return true;

        } catch (NumberFormatException e) {
            game.getGameUI().showMessage("Invalid arguments. Usage: ability warlord <player_index> <district_index>");
            return false;
        }
    }

    @Override
    public void endTurn(Player player, Game game) {
        // Default implementation does nothing
    }

    @Override
    public void useAbility(Game game) {
        System.out.println("The Warlord's ability is used via the action command.");
    }
}