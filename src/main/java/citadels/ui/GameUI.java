package citadels.ui;

import citadels.Game;
import citadels.cards.DistrictCard;
import citadels.character.Character;
import citadels.character.Assassin;
import citadels.character.Thief;
import citadels.character.Magician;
import citadels.character.Warlord;
import citadels.config.GameConfig;
import citadels.controller.GameController;
import citadels.player.Player;
import citadels.player.HumanPlayer;

import java.util.List;
import java.util.Scanner;

/**
 * Handles the user interface for the Citadels game.
 * Manages user input and displays information to the user.
 */
public class GameUI {
    private final Game game;
    private final GameController controller;
    private final Scanner scanner;
    private boolean debugMode = false;

    /**
     * Constructor for the GameUI class.
     * @param game The Game instance to interact with
     */
    public GameUI(Game game) {
        this.game = game;
        this.controller = new GameController(game);
        this.scanner = new Scanner(System.in);
    }

    /**
     * Shows a message to the user.
     * @param message The message to show
     */
    public void showMessage(String message) {
        System.out.println(message);
    }

    /**
     * Toggles the debug mode.
     */
    public void toggleDebugMode() {
        debugMode = !debugMode;
        if (debugMode) {
            System.out.println("Enabled debug mode. You can now see all player's hands.");
        } else {
            System.out.println("Disabled debug mode.");
        }
    }

    /**
     * Gets whether debug mode is enabled.
     * @return true if debug mode is enabled, false otherwise
     */
    public boolean isDebugMode() {
        return debugMode;
    }

    /**
     * Processes a command from a player.
     * @param playerIndex The index of the player in the players list
     * @return true if the turn should end, false otherwise
     */
    public boolean processCommand(int playerIndex) {
        String input = scanner.nextLine().trim().toLowerCase();
        Player player = game.getPlayers().get(playerIndex);
        boolean isHumanPlayer = player instanceof HumanPlayer;
        
        // Handle global commands first
        if (input.equals("all")) {
            displayAllPlayersInfo();
            return false;
        }
        
        // For human players, only allow 'end' to end their turn
        if (isHumanPlayer && input.equals("t")) {
            System.out.println("Human players must use 'end' to end their turn.");
            return false;
        }
        
        // For non-human players or during selection phase, 't' advances the turn
        if (!isHumanPlayer && input.equals("t")) {
            return true;
        }
        
        // Handle commands with parameters
        if (input.startsWith("city ") || input.startsWith("list ") || input.startsWith("citadel ")) {
            return handleCityCommand(input, playerIndex);
        } else if (input.startsWith("save ")) {
            return handleSaveCommand(input, playerIndex, isHumanPlayer);
        } else if (input.startsWith("use ")) {
            // Add handling for purple district ability usage
            return handlePurpleDistrictAbility(playerIndex, input);
        } else if (input.startsWith("build ")) {
            return handleBuildWithParameter(input, playerIndex);
        } else if (input.startsWith("action ")) {
            // Handle character ability usage
            String[] parts = input.split(" ", 3); // Split to get action parameters
            return handleCharacterAction(playerIndex, parts);
        } else if (input.startsWith("info ")) {
            return handleInfoCommand(input);
        }
        
        // Handle commands without parameters
        switch (input) {
            case "help":
                displayHelp();
                return false;
            case "status":
            case "all":
                displayAllPlayersInfo();
                return false;
            case "hand":
                displayHand(playerIndex);
                return false;
            case "city":
            case "list":
            case "citadel":
                displayCity(playerIndex);
                return false;
            case "gold":
                displayGold(playerIndex);
                return false;
            case "build":
                handleBuild(playerIndex);
                return false;
            case "action":
                displayInfoCommand(playerIndex);
                return false;
            case "info":
                displayInfoCommand(playerIndex);
                return false;
            case "debug":
                toggleDebugMode();
                return false;
            case "end":
                return true;
            default:
                System.out.println("Unknown command. Type 'help' for available commands.");
                return false;
        }
    }
    
    /**
     * Handles the city/list/citadel command with a player parameter.
     * @param input The command input
     * @param playerIndex The current player's index
     * @return true if the turn should end, false otherwise
     */
    private boolean handleCityCommand(String input, int playerIndex) {
        String[] parts = input.split(" ", 2);
        if (parts.length == 2) {
            try {
                int targetPlayer = Integer.parseInt(parts[1]) - 1; // Convert to 0-based index
                if (targetPlayer >= 0 && targetPlayer < game.getPlayers().size()) {
                    displayCity(targetPlayer);
                } else {
                    System.out.println("Invalid player number. Must be between 1 and " + game.getPlayers().size());
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid player number. Must be a number between 1 and " + game.getPlayers().size());
            }
        } else {
            // If no player number specified, show current player's city
            displayCity(playerIndex);
        }
        return false;
    }
    
    /**
     * Handles the save command.
     * @param input The command input
     * @param playerIndex The current player's index
     * @param isHumanPlayer Whether the player is human
     * @return true if the turn should end, false otherwise
     */
    private boolean handleSaveCommand(String input, int playerIndex, boolean isHumanPlayer) {
        String[] parts = input.split(" ", 2);
        if (parts.length == 2) {
            String filename = parts[1].trim();
            try {
                if (controller.saveGame(filename)) {
                    System.out.println("Game saved successfully to: " + filename);
                    // Don't end turn after saving for human players
                    return !isHumanPlayer;
                } else {
                    System.out.println("Failed to save game.");
                }
            } catch (IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
                if (e.getMessage().contains("already exists")) {
                    System.out.println("Please try again with a different filename.");
                }
            }
        } else {
            System.out.println("Please specify a filename to save the game (must end with .json)");
        }
        return false;
    }

    /**
     * Handles activation of purple district abilities.
     * @param playerIndex The index of the player
     * @param input The command input
     * @return true if the turn should end, false otherwise
     */
    private boolean handlePurpleDistrictAbility(int playerIndex, String input) {
        Player player = game.getPlayers().get(playerIndex);
        String[] parts = input.split(" ", 3); // Split into "use", district name, and optional args
        
        if (parts.length < 2) {
            System.out.println("Invalid command. Usage: use <district name> [args]");
            return false;
        }
        
        String districtName = parts[1].trim();
        String[] args = parts.length > 2 ? parts[2].split(" ") : new String[0];
        
        // Find the district in the player's city
        DistrictCard foundDistrict = null;
        for (DistrictCard district : player.getCity()) {
            if (district.getName().equalsIgnoreCase(districtName)) {
                foundDistrict = district;
                break;
            }
        }
        
        if (foundDistrict == null) {
            System.out.println("You don't have a " + districtName + " in your city.");
            return false;
        }
        
        if (foundDistrict.getColor() != DistrictCard.Color.PURPLE) {
            System.out.println(districtName + " is not a purple district and has no special ability to use.");
            return false;
        }
        
        // Use the district's ability
        boolean success = game.usePurpleDistrictAbility(player, foundDistrict, args);
        if (!success) {
            System.out.println("Failed to use " + districtName + "'s ability.");
        }
        
        return false;
    }

    /**
     * Displays a player's hand.
     * @param playerIndex The index of the player (0-based)
     */
    public void displayHand(int playerIndex) {
        Player player = game.getPlayers().get(playerIndex);
        if (playerIndex == 0 || isDebugMode()) {
            System.out.println("You have " + player.getGold() + " gold. Cards in hand:");
            List<DistrictCard> hand = player.getHand();
            if (hand.isEmpty()) {
                System.out.println("No cards in hand.");
            } else {
                for (int i = 0; i < hand.size(); i++) {
                    DistrictCard card = hand.get(i);
                    System.out.println((i + 1) + ". " + card.getName() + " (" + card.getColor().toString().toLowerCase() + "), cost: " + card.getCost());
                }
            }
        } else {
            System.out.println("You can only see your own hand.");
        }
    }

    /**
     * Displays a player's city.
     * @param playerIndex The index of the player (0-based)
     */
    public void displayCity(int playerIndex) {
        Player player = game.getPlayers().get(playerIndex);
        System.out.println("Player " + (playerIndex + 1) + "'s city:");
        if (player.getCity().isEmpty()) {
            System.out.println("No districts built yet.");
        } else {
            for (int i = 0; i < player.getCity().size(); i++) {
                DistrictCard card = player.getCity().get(i);
                System.out.println((i + 1) + ". " + card.getName() + " (" + card.getColor().toString().toLowerCase() + "), cost: " + card.getCost());
            }
        }
    }

    /**
     * Displays a player's gold.
     * @param playerIndex The index of the player (0-based)
     */
    public void displayGold(int playerIndex) {
        Player player = game.getPlayers().get(playerIndex);
        System.out.println("Player " + (playerIndex + 1) + " has " + player.getGold() + " gold.");
    }

    /**
     * Displays information about character special actions.
     */
    private void displayInfoCommand(int playerIndex) {
        Player currentPlayer = game.getPlayers().get(playerIndex); // Assuming this is called during player's turn
        Character character = currentPlayer.getActiveCharacter();
        if (character != null) {
            System.out.println("\nYour character: " + character.getName());
            System.out.println("Special ability: " + character.getAbilityDescription());
            
            // Display specific usage instructions based on character
            if (character instanceof Assassin) {
                System.out.println("Usage: action <character rank (2-8)>");
            } else if (character instanceof Thief) {
                System.out.println("Usage: action <character rank (3-8)>");
            } else if (character instanceof Magician) {
                System.out.println("Usage: action swap <player number> OR action redraw <id1,id2,...>");
            } else if (character instanceof Warlord) {
                System.out.println("Usage: action <player index> <district index>");
            } else {
                System.out.println("This character's ability is passive and happens automatically.");
            }
        } else {
            System.out.println("You don't have a character selected yet.");
        }
    }

    /**
     * Handles character ability usage.
     * @param playerIndex The index of the player
     * @param parts The action parameters
     * @return true if the turn should end, false otherwise
     */
    private boolean handleCharacterAction(int playerIndex, String[] parts) {
        Player player = game.getPlayers().get(playerIndex);
        if (player.getActiveCharacter() == null) {
            System.out.println("You don't have an active character.");
            return false;
        }
        
        if (player.getActiveCharacter() instanceof Assassin) {
            return handleAssassinAction(player, parts);
        } else if (player.getActiveCharacter() instanceof Thief) {
            return handleThiefAction(player, parts);
        } else if (player.getActiveCharacter() instanceof Magician) {
            return handleMagicianAction(player, parts);
        } else if (player.getActiveCharacter() instanceof Warlord) {
            return handleWarlordAction(player, parts);
        } else {
            // For characters with passive abilities
            System.out.println("This character's ability is passive and happens automatically.");
        }
        
        return false;
    }

    /**
     * Handles the Assassin's special action.
     * @param player The player using the action
     * @param parts The command parts
     * @return true if the turn should end, false otherwise
     */
    private boolean handleAssassinAction(Player player, String[] parts) {
        if (parts.length < 2) {
            System.out.println("Invalid command. Usage: action <character rank (2-8)>");
            return false;
        }
        try {
            int targetRank = Integer.parseInt(parts[1]);
            if (targetRank >= 2 && targetRank <= 8) {
                String[] args = {String.valueOf(targetRank)};
                player.getActiveCharacter().useSpecialAbility(player, game, args);
                return false;
            } else {
                System.out.println("Invalid character rank. Must be between 2 and 8.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid character rank. Must be a number between 2 and 8.");
        }
        return false;
    }
    
    /**
     * Handles the Thief's special action.
     * @param player The player using the action
     * @param parts The command parts
     * @return true if the turn should end, false otherwise
     */
    private boolean handleThiefAction(Player player, String[] parts) {
        if (parts.length < 2) {
            System.out.println("Invalid command. Usage: action <character rank (3-8)>");
            return false;
        }
        try {
            int targetRank = Integer.parseInt(parts[1]);
            if (targetRank >= 3 && targetRank <= 8) {
                String[] args = {String.valueOf(targetRank)};
                player.getActiveCharacter().useSpecialAbility(player, game, args);
                return false;
            } else {
                System.out.println("Invalid character rank. Must be between 3 and 8.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid character rank. Must be a number between 3 and 8.");
        }
        return false;
    }
    
    /**
     * Handles the Magician's special action.
     * @param player The player using the action
     * @param parts The command parts
     * @return true if the turn should end, false otherwise
     */
    private boolean handleMagicianAction(Player player, String[] parts) {
        if (parts.length < 2) {
            System.out.println("Invalid command. Usage: action swap <player number> OR action redraw <id1,id2,...>");
            return false;
        }
        
        if (parts[1].equals("swap") && parts.length >= 3) {
            try {
                int targetPlayerNum = Integer.parseInt(parts[2]);
                if (targetPlayerNum > 0 && targetPlayerNum <= game.getPlayers().size() && 
                    targetPlayerNum != game.getPlayers().indexOf(player) + 1) {
                    String[] args = {"swap", String.valueOf(targetPlayerNum)};
                    player.getActiveCharacter().useSpecialAbility(player, game, args);
                    return false;
                } else {
                    System.out.println("Invalid player number or trying to swap with yourself.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid player number. Must be a number.");
            }
        } else if (parts[1].equals("redraw") && parts.length >= 3) {
            String[] args = {"redraw", parts[2]};
            player.getActiveCharacter().useSpecialAbility(player, game, args);
            return false;
        } else {
            System.out.println("Invalid Magician command. Use 'action swap <player>' or 'action redraw <cards>'");
        }
        return false;
    }
    
    /**
     * Handles the Warlord's special action.
     * @param player The player using the action
     * @param parts The command parts
     * @return true if the turn should end, false otherwise
     */
    private boolean handleWarlordAction(Player player, String[] parts) {
        if (parts.length < 3) {
            System.out.println("Invalid command. Usage: action <player> <district>");
            return false;
        }
        try {
            int targetPlayerNum = Integer.parseInt(parts[1]);
            int districtNum = Integer.parseInt(parts[2]);
            if (targetPlayerNum > 0 && targetPlayerNum <= game.getPlayers().size() && 
                districtNum > 0 && districtNum <= game.getPlayers().get(targetPlayerNum - 1).getCity().size()) {
                String[] args = {String.valueOf(targetPlayerNum), String.valueOf(districtNum)};
                player.getActiveCharacter().useSpecialAbility(player, game, args);
                return false;
            } else {
                System.out.println("Invalid player or district number.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid input. Player and district must be numbers.");
        }
        return false;
    }

    /**
     * Displays information about a character or building.
     * @param entityName The name of the character or building
     */
    private void displayInfoForEntity(String entityName) {
        try {
            // Check if the input is a number (card index in hand)
            int cardIndex = Integer.parseInt(entityName) - 1;
            Player currentPlayer = game.getPlayers().get(0); // Human player is always at index 0
            
            // Display info for the card at that index
            if (cardIndex >= 0 && cardIndex < currentPlayer.getHand().size()) {
                DistrictCard card = currentPlayer.getHand().get(cardIndex);
                System.out.println("\n" + formatDistrictCard(card));
                
                if (card.getColor() == DistrictCard.Color.PURPLE && card.getSpecialAbility() != null) {
                    displayPurpleDistrictInfo(card);
                } else {
                    System.out.println("This is a standard district with no special abilities.");
                }
                return;
            } else {
                System.out.println("Invalid card number. Must be between 1 and " + currentPlayer.getHand().size());
                return;
            }
        } catch (NumberFormatException e) {
            // Input is not a number, proceed with character/building lookup
        }

        // Check if it's the current character
        Player currentPlayer = game.getPlayers().get(0);
        Character character = currentPlayer.getActiveCharacter();
        if (character != null && character.getName().equalsIgnoreCase(entityName)) {
            displayInfoCommand(0); // Reuse existing method to show character info
        } else {
            System.out.println("No character or building found with the name: " + entityName);
        }
    }
    
    /**
     * Displays information about a purple district's special ability.
     * @param card The purple district card
     */
    private void displayPurpleDistrictInfo(DistrictCard card) {
        if (card.getColor() != DistrictCard.Color.PURPLE || card.getSpecialAbility() == null) {
            return;
        }
        
        System.out.println("Special ability: " + card.getSpecialAbility());
        
        // Display usage information based on the purple district type
        switch (card.getName()) {
            case "Laboratory":
                System.out.println("Usage: use laboratory");
                break;
            case "Smithy":
                System.out.println("Usage: use smithy");
                break;
            case "Observatory":
                System.out.println("Pasive: When drawing cards, draw 3 and choose 1");
                break;
            case "Graveyard":
                System.out.println("Usage: use graveyard <player> <district>");
                break;
            case "School of Magic":
                System.out.println("Usage: use school <color>");
                break;
            case "Haunted City":
                System.out.println("Usage: use haunted <color>");
                break;
            case "Lighthouse":
                System.out.println("Usage: use lighthouse");
                break;
            case "Armory":
                System.out.println("Usage: use armory <player> <district>");
                break;
            case "Museum":
                System.out.println("Usage: use museum <card number>");
                break;
            default:
                if (card.getSpecialAbility() != null && !card.getSpecialAbility().isEmpty()) {
                    System.out.println("This district has a passive effect.");
                }
        }
    }

    /**
     * Displays information about all players.
     */
    public void displayAllPlayersInfo() {
        for (int i = 0; i < game.getPlayers().size(); i++) {
            Player player = game.getPlayers().get(i);
            StringBuilder info = new StringBuilder();
            info.append("Player ").append(player.getId());
            if (player.getId() == 1) {
                info.append(" (you)");
            }
            info.append(": cards=").append(player.getHand().size())
                .append(" gold=").append(player.getGold())
                .append(" city=");
            
            if (player.getCity().isEmpty()) {
                info.append("");
            } else {
                for (DistrictCard card : player.getCity()) {
                    info.append(formatDistrictCard(card)).append(" ");
                }
            }
            System.out.println(info.toString().trim());
        }
    }

    /**
     * Displays help information.
     */
    public void displayHelp() {
        System.out.println("Available commands:");
        System.out.println("info : show information about a character or building");
        System.out.println("t : processes turns");
        System.out.println("all : shows all current game info");
        System.out.println("citadel/list/city : shows districts built by a player");
        System.out.println("hand : shows cards in hand");
        System.out.println("gold [p] : shows gold of a player");
        System.out.println("build <place in hand> : Builds a building into your city");
        System.out.println("action : Gives info about your special action and how to");
        System.out.println("perform it");
        System.out.println("end : Ends your turn");
    }

    /**
     * Saves the game to a file.
     * @param filename The name of the file to save to
     * @return true if the game was saved successfully, false otherwise
     */
    public boolean saveGame(String filename) {
        if (!filename.endsWith(".json")) {
            filename += ".json";
        }
        try {
            return controller.saveGame(filename);
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
        return false;
    }

    /**
     * Handles the build command with parameter (build X).
     * @param input The command input
     * @param playerIndex The current player's index
     * @return true if the turn should end, false otherwise
     */
    private boolean handleBuildWithParameter(String input, int playerIndex) {
        String[] parts = input.split(" ", 2);
        if (parts.length == 2) {
            try {
                int cardIndex = Integer.parseInt(parts[1].trim());
                // Don't allow turn to end after building
                handleBuild(playerIndex, cardIndex);
                return false;
            } catch (NumberFormatException e) {
                System.out.println("Invalid card number. Please use the format: build <number>");
            }
        }
        return false;
    }

    /**
     * Handles the info command with parameter.
     * @param input The command input
     * @return true if the turn should end, false otherwise
     */
    private boolean handleInfoCommand(String input) {
        String[] parts = input.split(" ", 2);
        if (parts.length == 2) {
            displayInfoForEntity(parts[1].trim());
        }
        return false;
    }

    /**
     * Format a district card for display.
     * @param card The card to format
     * @return Formatted string
     */
    private String formatDistrictCard(DistrictCard card) {
        return card.getName() + " [" + card.getColor().toString().toLowerCase() + card.getCost() + "]";
    }

    /**
     * Handles the build command with a card index.
     * @param playerIndex The index of the player
     * @param cardIndex The index of the card to build
     * @return true if the turn should end, false otherwise
     */
    private boolean handleBuild(int playerIndex, int cardIndex) {
        Player player = game.getPlayers().get(playerIndex);
        if (cardIndex > 0 && cardIndex <= player.getHand().size()) {
            DistrictCard card = player.getHand().get(cardIndex - 1);
            
            // First check if the player has already built a district this turn (unless they're Architect)
            if (!(player.getActiveCharacter() instanceof citadels.character.Architect) && 
                player.hasBuiltDistrictThisTurn()) {
                System.out.println("Can only build 1 district");
                return false;
            }
            
            // Use the player's canBuildDistrict method which now handles Factory discount
            if (player.canBuildDistrict(card)) {
                // Let the player's buildDistrict method handle building with the proper discount
                if (player.buildDistrict(card)) {
                    player.setHasBuiltDistrictThisTurn(true);
                    
                    // Calculate effective cost for the display message
                    int effectiveCost = card.getCost();
                    if (card.getColor() == DistrictCard.Color.PURPLE) {
                        // Check if player has Factory
                        for (DistrictCard built : player.getCity()) {
                            if (built.getName().equals("Factory")) {
                                // Factory reduces cost of other purple districts by 1
                                effectiveCost = Math.max(0, effectiveCost - 1);
                                break;
                            }
                        }
                    }
                    
                    System.out.println("Built " + card.getName() + " [" + card.getColor().toString().toLowerCase() + effectiveCost + "]");
                    
                    // We've built the district, now continue the turn
                    return false;
                } else {
                    System.out.println("Failed to build the district.");
                    return false;
                }
            } else {
                System.out.println("Cannot build this district. Not enough gold or already built.");
            }
        } else {
            System.out.println("Invalid card number.");
        }
        return false;
    }

    /**
     * Handles the build command.
     * @param playerIndex The index of the player
     * @return true if the turn should end, false otherwise
     */
    private boolean handleBuild(int playerIndex) {
        System.out.println("Enter the number of the card to build:");
        try {
            int cardIndex = Integer.parseInt(scanner.nextLine().trim());
            return handleBuild(playerIndex, cardIndex);
        } catch (NumberFormatException e) {
            System.out.println("Invalid input.");
            return false;
        }
    }
} 