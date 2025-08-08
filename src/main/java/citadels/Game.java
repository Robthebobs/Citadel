package citadels;

import citadels.cards.CharacterCard;
import citadels.cards.Deck;
import citadels.cards.DistrictCard;
import citadels.player.Player;
import citadels.player.HumanPlayer;
import citadels.player.ComputerPlayer;
import citadels.character.Character;
import citadels.ui.GameUI;
import citadels.factory.CharacterFactory;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;
import java.util.stream.Collectors;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;
import java.util.HashMap;

import citadels.config.GameConfig;
import citadels.util.FileHandler;

/**
 * Main game controller class for Citadels.
 * Manages game state, players, and game flow.
 */
public class Game {
    private List<Player> players;
    private Deck<DistrictCard> districtDeck;
    private List<CharacterCard> characterDeck;
    private int crownOwner; // Index of player with the crown
    private int currentRound;
    private boolean gameEnded;
    private Scanner scanner;
    private GameUI ui;
    private int currentPlayerIndex = 0;
    private boolean gameEndsAtSevenDistricts = false; // For Bell Tower
    private DistrictCard.Color chosenColorForHauntedCity = null; // For Haunted City
    private DistrictCard.Color chosenColorForSchoolOfMagic = null; // For School of Magic
    private List<DistrictCard> museumCards = new ArrayList<>(); // For Museum
    private int firstToCompleteCity = -1; // Track the first player to complete their cit

    /**
     * Constructor for the Game class.
     * Initializes decks, players, and game state.
     */
    public Game() {
        this.players = new ArrayList<>();
        this.districtDeck = new Deck<>();
        this.characterDeck = new ArrayList<>();
        this.crownOwner = 0;
        this.currentRound = 0;
        this.gameEnded = false;
        this.scanner = new Scanner(System.in);
        this.ui = new GameUI(this);
    }

    /**
     * Starts the game by initializing components and beginning the game loop.
     */
    public void start() {
        System.out.println("Welcome to Citadels!");
        System.out.println("1. Start New Game");
        System.out.println("2. Load Saved Game");
        System.out.print("> ");
        
        boolean validChoice = false;
        while (!validChoice) {
            String input = scanner.nextLine().trim();
            if (input.equals("1")) {
                initGame();
                gameLoop();
                endGame();
                validChoice = true;
            } else if (input.equals("2")) {
                loadGame();
                validChoice = true;
            } else {
                System.out.print("> ");
            }
        }
    }

    /**
     * Loads a specific game from a filename.
     * @param filename The name of the file to load
     */
    private void loadSpecificGame(String filename) {
        // Create FileHandler instance
        FileHandler fileHandler = new FileHandler();
        
        try {
            // Load game state using FileHandler
            GameState state = fileHandler.loadGame(filename);
            if (state != null) {
                // Restore the game state
                restoreFromState(state);
                
                System.out.println("Game loaded successfully!");
                gameLoop();
                endGame();
            } else {
                System.out.println("Error loading game: File not found or invalid format");
                System.out.println("Starting new game instead.");
                initGame();
                gameLoop();
                endGame();
            }
        } catch (Exception e) {
            System.out.println("Error loading save file: " + e.getMessage());
            System.out.println("Starting new game instead.");
            initGame();
            gameLoop();
            endGame();
        }
    }

    /**
     * Loads a saved game from a JSON file.
     */
    private void loadGame() {
        // Create FileHandler instance
        FileHandler fileHandler = new FileHandler();
        
        // Check if saves directory exists and contains saved games
        File savesDir = new File(GameConfig.SAVES_DIRECTORY);
        if (!savesDir.exists()) {
            System.out.println("No saved games found.");
            System.out.println("Starting new game instead.");
            initGame();
            gameLoop();
            endGame();
            return;
        }

        File[] saveFiles = savesDir.listFiles((dir, name) -> name.endsWith(GameConfig.SAVE_FILE_EXTENSION));
        if (saveFiles == null || saveFiles.length == 0) {
            System.out.println("No saved games found.");
            System.out.println("Starting new game instead.");
            initGame();
            gameLoop();
            endGame();
            return;
        }

        // Display available saves
        System.out.println("\nAvailable saved games:");
        for (int i = 0; i < saveFiles.length; i++) {
            System.out.println("- " + saveFiles[i].getName());
        }
        System.out.println("Type 'load <filename>' or just the filename to load");
        System.out.println("Or type 'n' for new game");
        System.out.print("> ");
        
        boolean validChoice = false;
        while (!validChoice) {
            String input = scanner.nextLine().trim();
            if (input.equalsIgnoreCase("n")) {
                System.out.println("Starting new game.");
                initGame();
                gameLoop();
                endGame();
                validChoice = true;
            } else if (input.toLowerCase().startsWith("load ")) {
                // Extract filename from the load command
                String filename = input.substring(5).trim();
                loadSpecificGame(filename);
                validChoice = true;
            } else {
                // Treat as direct filename
                loadSpecificGame(input);
                validChoice = true;
            }
        }
    }

    /**
     * Saves the current game state to a JSON file.
     */
    public void saveGame() {
        // Create FileHandler instance
        FileHandler fileHandler = new FileHandler();
        
        // Generate timestamp for filename
        String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        String filename = "game_" + timestamp;
        
        // Save game using FileHandler
        try {
            if (fileHandler.saveGame(this, filename)) {
                System.out.println("Game saved successfully to: " + filename + ".json");
            } else {
                System.out.println("Failed to save game.");
            }
        } catch (Exception e) {
            System.out.println("Error saving game: " + e.getMessage());
        }
    }

    /**
     * Initializes the game by setting up decks, players, and initial state.
     */
    private void initGame() {
        System.out.println("Enter how many players [4-7]:");
        int numPlayers = getUserInputAsInt(4, 7);

        System.out.println("Shuffling deck...");
        initializeDistrictDeck();

        System.out.println("Adding characters...");
        initializeCharacterDeck();

        System.out.println("Dealing cards...");
        createPlayers(numPlayers);
        dealInitialCards();

        // Randomly select initial crown owner
        crownOwner = (int)(Math.random() * numPlayers);
        System.out.println("Player " + (crownOwner + 1) + " starts with the crown");
        System.out.println("Starting Citadels with " + numPlayers + " players...");
        System.out.println("You are player 1");
    }

    /**
     * Main game loop that continues until the game ends.
     */
    private void gameLoop() {
        while (!gameEnded) {
            currentRound++;
            playRound();
            checkGameEnd();
        }
    }

    /**
     * Plays a single round of the game (character selection + turn phases).
     */
    private void playRound() {
        System.out.println("================================");
        System.out.println("SELECTION PHASE");
        System.out.println("================================");
        
        // Reinitialize character deck at the start of each round
        characterDeck.clear();
        initializeCharacterDeck();
        
        characterSelectionPhase();

        System.out.println("Character choosing is over, action round will now begin.");
        System.out.println("================================");
        System.out.println("TURN PHASE");
        System.out.println("================================");
        turnPhase();

        // Transfer crown to King's player at the end of the round
        for (Player player : players) {
            if (player.getCharacter() != null && player.getCharacter().getName().equals("King")) {
                crownOwner = players.indexOf(player);
                System.out.println("The crown passes to Player " + (crownOwner + 1) + " (the King)");
                
                // Check for Throne Room
                for (Player p : players) {
                    for (DistrictCard district : p.getCity()) {
                        if (district.getName().equals("Throne Room")) {
                            p.addGold(1);
                            System.out.println("Player " + (players.indexOf(p) + 1) + " receives 1 gold from Throne Room for crown transfer.");
                        }
                    }
                }
                break;
            }
        }

        System.out.println("Everyone is done, new round!");
    }

    /**
     * Handles the character selection phase of the game.
     */
    public void characterSelectionPhase() {
        // Start with the crown owner
        int currentPlayerIndex = crownOwner;
        int numPlayers = players.size();
        
        // Handle card removal based on number of players
        System.out.println("\nRemoving characters...");
        
        // Remove face-up cards first
        int faceUpCards = 0;
        if (numPlayers == 4) {
            faceUpCards = 2;
        } else if (numPlayers == 5) {
            faceUpCards = 1;
        }
        
        for (int i = 0; i < faceUpCards; i++) {
            // Randomly select a card to remove face up
            int randomIndex = (int)(Math.random() * characterDeck.size());
            CharacterCard removedCard = characterDeck.remove(randomIndex);
            
            // If King is removed face up, reshuffle and try again
            if (removedCard.getName().equals("King")) {
                System.out.println("The King cannot be removed face up. Reshuffling...");
                characterDeck.clear();
                initializeCharacterDeck();
                characterSelectionPhase(); // Restart the phase
                return;
            }
            System.out.println("The " + removedCard.getName() + " was removed face up.");
        }
        
        // Remove face-down cards
        int faceDownCards = 1; // Always 1 face-down card except for 7 players
        CharacterCard faceDownCard = null;
        if (numPlayers == 7) {
            // For 7 players, we'll keep track of the face-down card instead of removing it
            int randomIndex = (int)(Math.random() * characterDeck.size());
            faceDownCard = characterDeck.remove(randomIndex);
            System.out.println("A mystery character was removed face down.");
        } else {
            for (int i = 0; i < faceDownCards; i++) {
                // Randomly select a card to remove face down
                int randomIndex = (int)(Math.random() * characterDeck.size());
                characterDeck.remove(randomIndex);
                System.out.println("A mystery character was removed.");
            }
        }
        
        // First round: each player picks one character
        for (int i = 0; i < numPlayers; i++) {
            Player currentPlayer = players.get(currentPlayerIndex);
            
            // Special case for 7 players: last player chooses between last card and face-down card
            if (numPlayers == 7 && i == numPlayers - 1) {
                if (currentPlayer instanceof HumanPlayer) {
                    System.out.println("\nAs the last player, you can choose between:");
                    System.out.println("1. The last remaining character: " + characterDeck.get(0).getName());
                    System.out.println("2. The face-down character: " + faceDownCard.getName());
                    System.out.println("Choose which character you want:");
                    
                    boolean validChoice = false;
                    while (!validChoice) {
                        System.out.print("> ");
                        String input = scanner.nextLine().trim();
                        try {
                            int choice = Integer.parseInt(input);
                            if (choice == 1) {
                                CharacterCard selectedCard = characterDeck.remove(0);
                                currentPlayer.setCharacter(selectedCard);
                                currentPlayer.setActiveCharacter(createCharacterLogic(selectedCard));
                                System.out.println("You chose " + selectedCard.getName());
                                validChoice = true;
                            } else if (choice == 2) {
                                currentPlayer.setCharacter(faceDownCard);
                                currentPlayer.setActiveCharacter(createCharacterLogic(faceDownCard));
                                System.out.println("You chose " + faceDownCard.getName());
                                validChoice = true;
                            } else {
                                System.out.println("Please enter 1 or 2");
                            }
                        } catch (NumberFormatException e) {
                            System.out.println("Please enter 1 or 2");
                        }
                    }
                } else {
                    // Computer player logic for last player in 7-player game
                    // Randomly choose between the last card and face-down card
                    boolean chooseLastCard = Math.random() < 0.5;
                    if (chooseLastCard) {
                        CharacterCard selectedCard = characterDeck.remove(0);
                        currentPlayer.setCharacter(selectedCard);
                        currentPlayer.setActiveCharacter(createCharacterLogic(selectedCard));
                        System.out.println("Player " + (currentPlayerIndex + 1) + " chose " + selectedCard.getName());
                    } else {
                        currentPlayer.setCharacter(faceDownCard);
                        currentPlayer.setActiveCharacter(createCharacterLogic(faceDownCard));
                        System.out.println("Player " + (currentPlayerIndex + 1) + " chose " + faceDownCard.getName());
                    }
                }
            } else if (currentPlayer instanceof HumanPlayer) {
                System.out.println("\nChoose your character. Available characters:");
                StringBuilder characterList = new StringBuilder();
                for (int j = 0; j < characterDeck.size(); j++) {
                    if (j > 0) characterList.append(", ");
                    characterList.append(characterDeck.get(j).getName());
                }
                System.out.println(characterList.toString());
                
                // Get player's choice
                boolean validChoice = false;
                while (!validChoice) {
                    System.out.print("> ");
                    String input = scanner.nextLine().trim();
                    
                    // Find matching character
                    for (int j = 0; j < characterDeck.size(); j++) {
                        CharacterCard card = characterDeck.get(j);
                        if (card.getName().equalsIgnoreCase(input)) {
                            currentPlayer.setCharacter(card);
                            currentPlayer.setActiveCharacter(createCharacterLogic(card));
                            characterDeck.remove(j);
                            System.out.println("Player " + (currentPlayerIndex + 1) + " chose a character.");
                            validChoice = true;
                            break;
                        }
                    }
                    
                    if (!validChoice) {
                        System.out.println("Invalid character name. Please choose from the available characters.");
                    }
                }
            } else {
                // Computer player logic
                CharacterCard selectedCard = ((ComputerPlayer) currentPlayer).selectCharacter(characterDeck);
                characterDeck.remove(selectedCard);
                currentPlayer.setCharacter(selectedCard);
                currentPlayer.setActiveCharacter(createCharacterLogic(selectedCard));
                System.out.println("Player " + (currentPlayerIndex + 1) + " chose a character.");
            }
            
            // Wait for 't' input before next turn
            if (i < players.size() - 1) {
                waitForTInput();
            }
            
            // Move to next player in clockwise order
            currentPlayerIndex = (currentPlayerIndex + 1) % numPlayers;
        }
    }

    /**
     * Handles the turn phase of a round.
     */
    private void turnPhase() {
        // Process turns in character number order (1-8)
        for (int rank = 1; rank <= 8; rank++) {
            System.out.println(rank + ": " + getCharacterName(rank));
            
            // Find player with this character
            Player currentPlayer = null;
            for (Player player : players) {
                if (player.getCharacter() != null && player.getCharacter().getRank() == rank) {
                    currentPlayer = player;
                    break;
                }
            }
            
            if (currentPlayer != null) {
                System.out.println("Player " + (players.indexOf(currentPlayer) + 1) + " is the " + 
                        currentPlayer.getCharacter().getName());
                
                // Skip turn if character is killed
                if (currentPlayer.getActiveCharacter() != null && currentPlayer.getActiveCharacter().isKilled()) {
                    System.out.println("The " + currentPlayer.getCharacter().getName() + " was killed and skips their turn.");
                    waitForTInput();
                    continue;
                }
                
                // Check if character is robbed by the Thief
                if (currentPlayer.getActiveCharacter() != null && currentPlayer.getActiveCharacter().isRobbed()) {
                    // Find the player with the Thief character
                    Player thiefPlayer = null;
                    for (Player player : players) {
                        if (player.getActiveCharacter() instanceof citadels.character.Thief) {
                            thiefPlayer = player;
                            break;
                        }
                    }
                    
                    if (thiefPlayer != null) {
                        int stolenGold = currentPlayer.getGold();
                        // Transfer gold from the current player to the thief
                        if (stolenGold > 0) {
                            currentPlayer.removeGold(stolenGold);
                            thiefPlayer.addGold(stolenGold);
                            System.out.println("The Thief stole " + stolenGold + " gold from the " + 
                                    currentPlayer.getCharacter().getName() + "!");
                        } else {
                            System.out.println("The Thief tried to steal from the " + 
                                    currentPlayer.getCharacter().getName() + " but they had no gold!");
                        }
                    }
                }
                
                // Process turn
                if (currentPlayer instanceof HumanPlayer) {
                    System.out.println("Your turn.");
                }
                
                boolean turnEnded = false;
                boolean abilitiesUsed = false;
                boolean collectionDone = false;
                
                // Handle Assassin and Thief abilities first (these need to happen before collection)
                if (currentPlayer.getActiveCharacter() != null) {
                    if (currentPlayer.getActiveCharacter() instanceof citadels.character.Assassin) {
                        if (currentPlayer instanceof HumanPlayer) {
                            System.out.println("\nWho do you want to kill? Choose a character from 2-8:");
                            System.out.print("> ");
                            String input = scanner.nextLine().trim();
                            try {
                                int targetRank = Integer.parseInt(input);
                                if (targetRank >= 2 && targetRank <= 8) {
                                    String[] args = {String.valueOf(targetRank)};
                                    currentPlayer.getActiveCharacter().useSpecialAbility(currentPlayer, this, args);
                                } else {
                                    System.out.println("Skipping Assassin's ability.");
                                }
                            } catch (NumberFormatException e) {
                                System.out.println("Skipping Assassin's ability.");
                            }
                        } else {
                            // Computer player Assassin logic
                            int targetRank = 2 + (int)(Math.random() * 7); // Random rank between 2-8
                            String[] args = {String.valueOf(targetRank)};
                            currentPlayer.getActiveCharacter().useSpecialAbility(currentPlayer, this, args);
                        }
                        abilitiesUsed = true;
                    } else if (currentPlayer.getActiveCharacter() instanceof citadels.character.Thief) {
                        if (currentPlayer instanceof HumanPlayer) {
                            System.out.println("\nWho do you want to steal from? Choose a character from 3-8:");
                            System.out.print("> ");
                            String input = scanner.nextLine().trim();
                            try {
                                int targetRank = Integer.parseInt(input);
                                if (targetRank >= 3 && targetRank <= 8) {
                                    String[] args = {String.valueOf(targetRank)};
                                    currentPlayer.getActiveCharacter().useSpecialAbility(currentPlayer, this, args);
                                } else {
                                    System.out.println("Skipping Thief's ability.");
                                }
                            } catch (NumberFormatException e) {
                                System.out.println("Skipping Thief's ability.");
                            }
                        } else {
                            // Computer player Thief logic
                            int targetRank = 3 + (int)(Math.random() * 6); // Random rank between 3-8
                            String[] args = {String.valueOf(targetRank)};
                            currentPlayer.getActiveCharacter().useSpecialAbility(currentPlayer, this, args);
                        }
                        abilitiesUsed = true;
                    } else if (currentPlayer.getActiveCharacter() instanceof citadels.character.King ||
                             currentPlayer.getActiveCharacter() instanceof citadels.character.Bishop ||
                             currentPlayer.getActiveCharacter() instanceof citadels.character.Merchant ||
                             currentPlayer.getActiveCharacter() instanceof citadels.character.Architect) {
                        // Passive abilities are handled in beginTurn
                        currentPlayer.getActiveCharacter().useSpecialAbility(currentPlayer, this, new String[0]);
                        abilitiesUsed = true;
                    }
                }
                
                // Collection phase
                if (!collectionDone) {
                    currentPlayer.getActiveCharacter().beginTurn(currentPlayer, this);
                    handleCollectionPhase(currentPlayer);
                    collectionDone = true;
                    
                    // Handle computer player building phase right after collection
                    if (currentPlayer instanceof ComputerPlayer) {
                        handleComputerPlayerBuildPhase((ComputerPlayer) currentPlayer);
                    }
                    
                    // Show the computer player's hand in debug mode
                    if (!(currentPlayer instanceof HumanPlayer) && ui.isDebugMode()) {
                        System.out.print("Debug: ");
                        List<String> cardDescriptions = new ArrayList<>();
                        for (DistrictCard card : currentPlayer.getHand()) {
                            cardDescriptions.add(card.getName() + " [" + card.getColor().toString().toLowerCase() + card.getCost() + "]");
                        }
                        System.out.println(String.join(", ", cardDescriptions));
                    }
                    
                    // Only wait for input after collection phase for computer players
                    if (!(currentPlayer instanceof HumanPlayer)) {
                        waitForTInput();
                    }
                }
                
                // Handle Magician and Warlord abilities after collection phase
                if (currentPlayer.getActiveCharacter() != null) {
                    if (currentPlayer.getActiveCharacter() instanceof citadels.character.Magician) {
                        if (currentPlayer instanceof HumanPlayer) {
                            System.out.println("\nMagician's turn - Choose an action:");
                            System.out.println("1. Swap hands with another player");
                            System.out.println("2. Discard cards and draw new ones");
                            System.out.println("3. Skip");
                            System.out.print("> ");
                            String input = scanner.nextLine().trim().toLowerCase();
                            if (input.equals("1")) {
                                System.out.println("Enter player number to swap with:");
                                System.out.print("> ");
                                String playerInput = scanner.nextLine().trim();
                                try {
                                    int playerNum = Integer.parseInt(playerInput);
                                    if (playerNum > 0 && playerNum <= players.size() && playerNum != players.indexOf(currentPlayer) + 1) {
                                        String[] args = {"swap", String.valueOf(playerNum)};
                                        currentPlayer.getActiveCharacter().useSpecialAbility(currentPlayer, this, args);
                                    } else {
                                        System.out.println("Skipping Magician's ability.");
                                    }
                                } catch (NumberFormatException e) {
                                    System.out.println("Skipping Magician's ability.");
                                }
                            } else if (input.equals("2")) {
                                System.out.println("Enter card numbers to redraw (comma-separated) or 'skip':");
                                System.out.print("> ");
                                String cardInput = scanner.nextLine().trim();
                                if (!cardInput.equals("skip")) {
                                    String[] args = {"redraw", cardInput};
                                    currentPlayer.getActiveCharacter().useSpecialAbility(currentPlayer, this, args);
                                } else {
                                    System.out.println("Skipping Magician's ability.");
                                }
                            } else {
                                System.out.println("Skipping Magician's ability.");
                            }
                        } else {
                            // Computer player Magician logic
                            boolean useSwap = Math.random() < 0.5;
                            if (useSwap) {
                                // Find a random player to swap with
                                int targetPlayerIndex = (int)(Math.random() * players.size());
                                while (targetPlayerIndex == players.indexOf(currentPlayer)) {
                                    targetPlayerIndex = (int)(Math.random() * players.size());
                                }
                                String[] args = {"swap", String.valueOf(targetPlayerIndex + 1)};
                                currentPlayer.getActiveCharacter().useSpecialAbility(currentPlayer, this, args);
                            } else {
                                // Randomly choose cards to redraw
                                List<Integer> cardsToRedraw = new ArrayList<>();
                                for (int i = 0; i < currentPlayer.getHand().size(); i++) {
                                    if (Math.random() < 0.3) { // 30% chance to redraw each card
                                        cardsToRedraw.add(i + 1);
                                    }
                                }
                                if (!cardsToRedraw.isEmpty()) {
                                    String[] args = {"redraw", cardsToRedraw.stream()
                                        .map(String::valueOf)
                                        .collect(Collectors.joining(","))};
                                    currentPlayer.getActiveCharacter().useSpecialAbility(currentPlayer, this, args);
                                } else {
                                    System.out.println("Magician chose not to use their ability.");
                                }
                            }
                        }
                        abilitiesUsed = true;
                    } else if (currentPlayer.getActiveCharacter() instanceof citadels.character.Warlord) {
                        if (currentPlayer instanceof HumanPlayer) {
                            System.out.println("\nWarlord's turn - You can destroy a district:");
                            System.out.println("Available players and their districts:");
                            for (int i = 0; i < players.size(); i++) {
                                Player targetPlayer = players.get(i);
                                if (targetPlayer != currentPlayer) { // Can't destroy own districts
                                    System.out.println("\nPlayer " + (i + 1) + "'s city:");
                                    List<DistrictCard> city = targetPlayer.getCity();
                                    for (int j = 0; j < city.size(); j++) {
                                        DistrictCard district = city.get(j);
                                        System.out.println((j + 1) + ". " + district.getName() + 
                                            " [" + district.getColor().toString().toLowerCase() + district.getCost() + "]");
                                    }
                                }
                            }
                            System.out.println("\nEnter 'destroy <player> <district>' or 'skip':");
                            System.out.print("> ");
                            String input = scanner.nextLine().trim().toLowerCase();
                            if (!input.equals("skip")) {
                                String[] parts = input.split(" ");
                                if (parts.length == 3 && parts[0].equals("destroy")) {
                                    try {
                                        int playerNum = Integer.parseInt(parts[1]);
                                        int districtNum = Integer.parseInt(parts[2]);
                                        if (playerNum > 0 && playerNum <= players.size() && 
                                            districtNum > 0 && districtNum <= players.get(playerNum - 1).getCity().size()) {
                                            String[] args = {String.valueOf(playerNum), String.valueOf(districtNum)};
                                            currentPlayer.getActiveCharacter().useSpecialAbility(currentPlayer, this, args);
                                        } else {
                                            System.out.println("Skipping Warlord's ability.");
                                        }
                                    } catch (NumberFormatException e) {
                                        System.out.println("Skipping Warlord's ability.");
                                    }
                                } else {
                                    System.out.println("Skipping Warlord's ability.");
                                }
                            } else {
                                System.out.println("Skipping Warlord's ability.");
                            }
                        } else {
                            // Computer player Warlord logic
                            boolean destroyed = false;
                            for (int i = 0; i < players.size() && !destroyed; i++) {
                                Player targetPlayer = players.get(i);
                                if (targetPlayer != currentPlayer) { // Can't destroy own districts
                                    List<DistrictCard> city = targetPlayer.getCity();
                                    for (int j = 0; j < city.size() && !destroyed; j++) {
                                        String[] args = {String.valueOf(i + 1), String.valueOf(j + 1)};
                                        destroyed = currentPlayer.getActiveCharacter().useSpecialAbility(currentPlayer, this, args);
                                    }
                                }
                            }
                            if (!destroyed) {
                                System.out.println("Warlord chose not to destroy any district.");
                            }
                        }
                        abilitiesUsed = true;
                    }
                }
                
                // Add interactive loop for human players
                if (currentPlayer instanceof HumanPlayer) {
                    boolean humanTurnEnded = false;
                    
                    while (!humanTurnEnded) {
                        System.out.print("> ");
                        humanTurnEnded = ui.processCommand(players.indexOf(currentPlayer));
                    }
                }
                
                // End turn
                if (currentPlayer.getActiveCharacter() != null) {
                    currentPlayer.getActiveCharacter().endTurn(currentPlayer, this);
                }
                
                // Reset the district built flag
                currentPlayer.setHasBuiltDistrictThisTurn(false);
            } else {
                System.out.println("No one is the " + getCharacterName(rank));
                waitForTInput();
            }
        }
    }

    /**
     * Gets the name of a character by rank.
     * @param rank The rank of the character (1-8)
     * @return The name of the character
     */
    public String getCharacterName(int rank) {
        switch (rank) {
            case 1: return "Assassin";
            case 2: return "Thief";
            case 3: return "Magician";
            case 4: return "King";
            case 5: return "Bishop";
            case 6: return "Merchant";
            case 7: return "Architect";
            case 8: return "Warlord";
            default: return "Unknown";
        }
    }

    /**
     * Checks if the game end conditions have been met and updates the game state accordingly.
     * Sets gameEnded to true if a player has built enough districts.
     */
    public void checkGameEnd() {
        for (Player player : players) {
            int requiredDistricts = gameEndsAtSevenDistricts ? 7 : 8;
            if (player.getCity().size() >= requiredDistricts) {
                gameEnded = true;
                
                // If this is the first player to complete their city, record it
                if (firstToCompleteCity == -1) {
                    firstToCompleteCity = players.indexOf(player);
                }
                
                return;
            }
        }
    }

    /**
     * Handles the end of the game, including score calculation and winner determination.
     */
    private void endGame() {
        ui.showMessage("\nGame Over! Calculating final scores...\n");
        
        // Calculate scores
        int[] scores = new int[players.size()];
        int maxScore = 0;
        int winnerIndex = 0;
        
        // Store detailed score breakdown for each player
        List<Map<String, Integer>> scoreBreakdowns = new ArrayList<>();
        
        for (int i = 0; i < players.size(); i++) {
            Player player = players.get(i);
            int score = 0;
            
            // Create map for score breakdown
            Map<String, Integer> breakdown = new HashMap<>();
            breakdown.put("base", 0);
            breakdown.put("all_colors", 0);
            breakdown.put("complete_city", 0);
            breakdown.put("special_districts", 0);
            
            // Base score from districts
            int baseScore = 0;
            for (DistrictCard district : player.getCity()) {
                if (district.getName().equals("Dragon Gate") || district.getName().equals("University")) {
                    baseScore += 8; // These are worth 8 points
                } else {
                    // All other districts (including Haunted City) score their cost
                    baseScore += district.getCost();
                }
            }
            score += baseScore;
            breakdown.put("base", baseScore);
            
            // Bonus for having all 5 colors
            if (player.hasAllColors(chosenColorForSchoolOfMagic, chosenColorForHauntedCity)) {
                score += 3;
                breakdown.put("all_colors", 3);
            }
            
            // Bonus for completing city (8 or more districts)
            int requiredDistricts = gameEndsAtSevenDistricts ? 7 : 8;
            if (player.getCity().size() >= requiredDistricts) {
                if (i == firstToCompleteCity) {
                    // First player to complete gets 4 points
                    score += 4;
                    breakdown.put("complete_city", 4);
                } else {
                    // Other players who completed get 2 points
                    score += 2;
                    breakdown.put("complete_city", 2);
                }
            }

            // Special district bonuses
            int specialPoints = 0;
            
            // Imperial Treasury bonus
            for (DistrictCard district : player.getCity()) {
                if (district.getName().equals("Imperial Treasury")) {
                    specialPoints += player.getGold();
                    break;
                }
            }

            // Map Room bonus
            for (DistrictCard district : player.getCity()) {
                if (district.getName().equals("Map Room")) {
                    specialPoints += player.getHand().size();
                    break;
                }
            }

            // Wishing Well bonus
            for (DistrictCard district : player.getCity()) {
                if (district.getName().equals("Wishing Well")) {
                    int purpleCount = 0;
                    for (DistrictCard otherDistrict : player.getCity()) {
                        if (otherDistrict.getColor() == DistrictCard.Color.PURPLE && 
                            !otherDistrict.getName().equals("Wishing Well")) {
                            purpleCount++;
                        }
                    }
                    specialPoints += purpleCount;
                    break;
                }
            }

            // Museum bonus
            for (DistrictCard district : player.getCity()) {
                if (district.getName().equals("Museum")) {
                    specialPoints += museumCards.size();
                    break;
                }
            }
            
            score += specialPoints;
            breakdown.put("special_districts", specialPoints);
            
            scores[i] = score;
            scoreBreakdowns.add(breakdown);
            
            if (score > maxScore) {
                maxScore = score;
                winnerIndex = i;
            } else if (score == maxScore) {
                // Tiebreaker: highest character rank in the last round
                Player currentWinner = players.get(winnerIndex);
                Player challenger = players.get(i);
                
                if (challenger.getCharacter() != null && currentWinner.getCharacter() != null) {
                    int challengerRank = challenger.getCharacter().getRank();
                    int winnerRank = currentWinner.getCharacter().getRank();
                    
                    if (challengerRank > winnerRank) {
                        winnerIndex = i;
                    }
                }
            }
        }
        
        // Display detailed score breakdown
        ui.showMessage("Score Breakdown:");
        for (int i = 0; i < players.size(); i++) {
            Player player = players.get(i);
            Map<String, Integer> breakdown = scoreBreakdowns.get(i);
            
            ui.showMessage("Player " + (i + 1) + ":");
            ui.showMessage("- Base district points: " + breakdown.get("base"));
            ui.showMessage("- All colors bonus: " + breakdown.get("all_colors"));
            ui.showMessage("- Completed city bonus: " + breakdown.get("complete_city"));
            ui.showMessage("- Special district points: " + breakdown.get("special_districts"));
            ui.showMessage("- Total: " + scores[i] + " points");
            ui.showMessage("");
        }
        
        // Display final scores (keeping original format)
        ui.showMessage("Final Scores:");
        for (int i = 0; i < players.size(); i++) {
            ui.showMessage("Player " + (i + 1) + ": " + scores[i] + " points");
        }
        
        // Announce winner
        ui.showMessage("\nPlayer " + (winnerIndex + 1) + " wins with " + maxScore + " points!");
    }

    /**
     * Checks if the player has districts of all five colors.
     * @param player The player to check
     * @return true if the player has all colors, false otherwise
     */
    private boolean hasAllColors(Player player) {
        return player.hasAllColors(chosenColorForSchoolOfMagic, chosenColorForHauntedCity);
    }

    /**
     * Gets user input as an integer within the specified range.
     * @param min Minimum acceptable value
     * @param max Maximum acceptable value
     * @return User input as integer
     */
    private int getUserInputAsInt(int min, int max) {
        int value = -1;
        do {
            System.out.print("> ");
            try {
                String input = scanner.nextLine().trim().toLowerCase();
                
                // Handle special commands
                if (input.equals("help")) {
                    ui.displayHelp();
                    continue;
                } else if (input.equals("all")) {
                    ui.displayAllPlayersInfo();
                    continue;
                }
                
                value = Integer.parseInt(input);
                if (value < min || value > max) {
                    System.out.println("Please enter a number between " + min + " and " + max);
                    value = -1;
                }
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number");
            }
        } while (value < min || value > max);
        return value;
    }

    /**
     * Initializes the district deck from the cards.tsv file.
     */
    private void initializeDistrictDeck() {
        try {
            // Get the resource file from the classpath
            InputStream inputStream = getClass().getClassLoader().getResourceAsStream("citadels/cards.tsv");
            if (inputStream == null) {
                throw new FileNotFoundException("cards.tsv not found in resources");
            }

            // Read the TSV file
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {
                String line;
                // Skip header line
                reader.readLine();
                
                while ((line = reader.readLine()) != null) {
                    String[] parts = line.split("\t");
                    if (parts.length >= 4) {
                        String name = parts[0].trim();
                        int quantity = Integer.parseInt(parts[1].trim());
                        String color = parts[2].trim().toLowerCase();
                        int cost = Integer.parseInt(parts[3].trim());
                        String specialAbility = parts.length > 4 ? parts[4].trim() : "";
                        
                        // Add the card to the deck the specified number of times
                        for (int i = 0; i < quantity; i++) {
                            DistrictCard card;
                            if (!specialAbility.isEmpty()) {
                                card = new DistrictCard(name, DistrictCard.parseColor(color), cost, specialAbility);
                            } else {
                                card = new DistrictCard(name, DistrictCard.parseColor(color), cost);
                            }
                            districtDeck.addCard(card);
                        }
                    }
                }
            }
            
            // Shuffle the deck after loading all cards
            districtDeck.shuffle();
            
        } catch (IOException e) {
            System.err.println("Error loading district cards: " + e.getMessage());
            throw new RuntimeException("Failed to load district cards from cards.tsv", e);
        }
    }

    /**
     * Initializes the character deck with the 8 character cards.
     */
    private void initializeCharacterDeck() {
        characterDeck.add(new CharacterCard("Assassin", 1));
        characterDeck.add(new CharacterCard("Thief", 2));
        characterDeck.add(new CharacterCard("Magician", 3));
        characterDeck.add(new CharacterCard("King", 4));
        characterDeck.add(new CharacterCard("Bishop", 5));
        characterDeck.add(new CharacterCard("Merchant", 6));
        characterDeck.add(new CharacterCard("Architect", 7));
        characterDeck.add(new CharacterCard("Warlord", 8));
    }

    /**
     * Creates the players for the game.
     * @param numPlayers Number of players (4-7)
     */
    private void createPlayers(int numPlayers) {
        // Create human player (always player 1)
        players.add(new HumanPlayer(1));

        // Create computer players
        for (int i = 2; i <= numPlayers; i++) {
            players.add(new ComputerPlayer(i));
        }
    }

    /**
     * Deals initial cards and gold to all players.
     */
    private void dealInitialCards() {
        // Give each player 2 gold and 4 district cards
        for (Player player : players) {
            player.addGold(2);
            for (int i = 0; i < 4; i++) {
                player.addCardToHand(districtDeck.draw());
            }
        }
    }

    /**
     * Gets the list of players in the game.
     * @return The list of players
     */
    public List<Player> getPlayers() {
        return players;
    }

    /**
     * Gets the district deck.
     * @return The district deck
     */
    public Deck<DistrictCard> getDistrictDeck() {
        return districtDeck;
    }

    /**
     * Gets the character deck.
     * @return The character deck
     */
    public List<CharacterCard> getCharacterDeck() {
        return characterDeck;
    }

    /**
     * Gets the index of the player with the crown.
     * @return The crown owner index
     */
    public int getCrownOwner() {
        return crownOwner;
    }

    /**
     * Gets the current round number.
     * @return The current round
     */
    public int getCurrentRound() {
        return currentRound;
    }

    /**
     * Checks if the game has ended.
     * @return True if the game has ended, false otherwise
     */
    public boolean isGameEnded() {
        return gameEnded;
    }

    /**
     * Restores the game state from a saved state.
     * @param state The game state to restore from
     */
    public void restoreFromState(GameState state) {
        // Clear current state
        players.clear();
        districtDeck = new Deck<>();
        characterDeck.clear();

        // Restore basic game state
        crownOwner = state.getCrownOwner();
        currentRound = state.getCurrentRound();
        gameEnded = state.isGameEnded();

        // Restore players
        for (GameState.PlayerState playerState : state.getPlayers()) {
            Player player;
            if (playerState.getId() == 1) {
                player = new HumanPlayer(playerState.getId());
            } else {
                player = new ComputerPlayer(playerState.getId());
            }

            // Restore player state
            player.addGold(playerState.getGold());
            for (DistrictCard card : playerState.getHand()) {
                player.addCardToHand(card);
            }
            for (DistrictCard card : playerState.getCity()) {
                player.buildDistrict(card);
            }
            player.setCharacter(playerState.getCharacter());
            if (playerState.getCharacter() != null) {
                player.setActiveCharacter(createCharacterLogic(playerState.getCharacter()));
            }

            players.add(player);
        }

        // Restore decks
        for (DistrictCard card : state.getDistrictDeck()) {
            districtDeck.addCard(card);
        }
        characterDeck.addAll(state.getCharacterDeck());
    }

    /**
     * Gets the current state of debug mode.
     * @return True if debug mode is enabled, false otherwise
     */
    public boolean isDebugMode() {
        return false;
    }

    public GameUI getGameUI() {
        return ui;
    }

    /**
     * Gets a character by rank (1-8) from active players' characters or the character deck.
     * @param rank The rank of the character
     * @return The Character object, or null if not found
     */
    public citadels.character.Character getCharacter(int rank) {
        // First check active characters assigned to players
        for (Player player : players) {
            if (player.getCharacter() != null && 
                player.getCharacter().getRank() == rank && 
                player.getActiveCharacter() != null) {
                return player.getActiveCharacter();
            }
        }
        
        // Character with this rank not found among players
        return null;
    }

    /**
     * Initializes a new game with the specified number of players.
     * @param numPlayers The number of players (4-7)
     */
    public void initializeGame(int numPlayers) {
        if (numPlayers < 4 || numPlayers > 7) {
            throw new IllegalArgumentException("Number of players must be between 4 and 7");
        }

        players.clear();
        players.add(new HumanPlayer(1));
        for (int i = 2; i <= numPlayers; i++) {
            players.add(new ComputerPlayer(i));
        }

        initializeDistrictDeck();
        initializeCharacterDeck();
        
        // Randomly select crowned player (index 3 for 6 players)
        crownOwner = 3;
        System.out.println("Player " + (crownOwner + 1) + " is the crowned player and goes first.");
        
        currentRound = 1;
        gameEnded = false;
        currentPlayerIndex = crownOwner;
    }

    /**
     * Gets the list of available character cards.
     * @return The list of available character cards
     */
    public List<CharacterCard> getAvailableCharacters() {
        return new ArrayList<>(characterDeck);
    }

    /**
     * Gets the winner of the game.
     * @return The winning player
     */
    public Player getWinner() {
        if (!gameEnded) {
            return null;
        }

        Player winner = players.get(0);
        int maxScore = winner.calculateScore();
        int winnerCharacterRank = winner.getCharacter() != null ? winner.getCharacter().getRank() : 0;

        for (int i = 1; i < players.size(); i++) {
            Player player = players.get(i);
            int score = player.calculateScore();
            int characterRank = player.getCharacter() != null ? player.getCharacter().getRank() : 0;
            
            if (score > maxScore) {
                maxScore = score;
                winner = player;
                winnerCharacterRank = characterRank;
            } else if (score == maxScore && characterRank > winnerCharacterRank) {
                // Use character rank as tiebreaker
                winner = player;
                winnerCharacterRank = characterRank;
            }
        }

        return winner;
    }

    /**
     * Processes the next turn in the game.
     * @return true if the turn was processed, false if it's not the player's turn
     */
    public boolean processNextTurn() {
        if (currentPlayerIndex >= players.size()) {
            currentPlayerIndex = 0;
        }

        Player currentPlayer = players.get(currentPlayerIndex);
        if (currentPlayer.getCharacter() == null) {
            currentPlayerIndex++;
            return false;
        }

        System.out.println("\nIt is Player " + (currentPlayerIndex + 1) + "'s turn (" + 
                currentPlayer.getCharacter().getName() + ")");
        
        // Process turn
        boolean turnEnded = false;
        boolean lastCommandWasBuild = false;
        
        while (!turnEnded) {
            // Get the input from the UI
            turnEnded = ui.processCommand(currentPlayerIndex);
            
            // Skip the 'Press t to continue' prompt if the player just built a district
            if (turnEnded && currentPlayer instanceof HumanPlayer) {
                // Human player ended their turn, no need to show 'Press t to continue'
                break;
            }
        }
        
        currentPlayerIndex++;
        return true;
    }

    // Helper method to map CharacterCard to the correct logic class instance
    public citadels.character.Character createCharacterLogic(CharacterCard card) {
        // Delegate to the factory method for character creation
        return CharacterFactory.createCharacter(card);
    }

    /**
     * Handles the special ability of a purple district.
     * @param player The player using the ability
     * @param district The purple district being used
     * @param args Additional arguments for the ability
     * @return true if the ability was successfully used, false otherwise
     */
    public boolean usePurpleDistrictAbility(Player player, DistrictCard district, String[] args) {
        if (district.getColor() != DistrictCard.Color.PURPLE) {
            System.out.println("This district does not have a special ability.");
            return false;
        }

        switch (district.getName()) {
            case "Laboratory":
                return useLaboratoryAbility(player);
            case "Smithy":
                return useSmithyAbility(player);
            case "Observatory":
                return useObservatoryAbility(player);
            case "Graveyard":
                return useGraveyardAbility(player, args);
            case "Dragon Gate":
            case "University":
                // These are handled in endGame() for scoring
                return true;
            case "Library":
                // This is handled in the collection phase
                return true;
            case "Great Wall":
                // This is handled in Warlord's destroy ability
                return true;
            case "School of Magic":
                return useSchoolOfMagicAbility(player, args);
            case "Haunted City":
                return useHauntedCityAbility(player, args);
            case "Lighthouse":
                return useLighthouseAbility(player);
            case "Armory":
                return useArmoryAbility(player, args);
            case "Museum":
                return useMuseumAbility(player, args);
            case "Imperial Treasury":
                // Handled in endGame() for scoring
                return true;
            case "Map Room":
                // Handled in endGame() for scoring
                return true;
            case "Wishing Well":
                // Handled in endGame() for scoring
                return true;
            case "Quarry":
                // Handled in buildDistrict() method
                return true;
            case "Poor House":
                return usePoorHouseAbility(player);
            case "Bell Tower":
                return useBellTowerAbility(player);
            case "Factory":
                // Handled in buildDistrict() method
                return true;
            case "Park":
                return useParkAbility(player);
            case "Hospital":
                // Handled in turn processing
                return true;
            case "Keep":
                // This is handled in Warlord's destroy ability
                return true;
            case "Throne Room":
                // This is handled in crown transfer
                return true;
            default:
                System.out.println("Unknown purple district: " + district.getName());
                return false;
        }
    }

    private boolean useLaboratoryAbility(Player player) {
        if (player.getHand().isEmpty()) {
            System.out.println("You have no cards to discard.");
            return false;
        }
        System.out.println("Choose a card to discard (1-" + player.getHand().size() + "):");
        try {
            int cardIndex = Integer.parseInt(scanner.nextLine().trim()) - 1;
            if (cardIndex >= 0 && cardIndex < player.getHand().size()) {
                player.getHand().remove(cardIndex);
                player.addGold(1);
                System.out.println("Discarded a card and received 1 gold.");
                return true;
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid input.");
        }
        return false;
    }

    private boolean useSmithyAbility(Player player) {
        if (player.getGold() < 2) {
            System.out.println("Not enough gold. Need 2 gold to use this ability.");
            return false;
        }
        player.removeGold(2);
        for (int i = 0; i < 3; i++) {
            DistrictCard card = districtDeck.draw();
            if (card != null) {
                player.addCardToHand(card);
            }
        }
        System.out.println("Paid 2 gold and drew 3 cards.");
        return true;
    }

    private boolean useObservatoryAbility(Player player) {
        // This is handled in the collection phase when drawing cards
        return true;
    }

    private boolean useGraveyardAbility(Player player, String[] args) {
        if (args.length < 2) {
            System.out.println("Usage: graveyard <player number> <district number>");
            return false;
        }
        try {
            int targetPlayerIndex = Integer.parseInt(args[0]);
            int districtIndex = Integer.parseInt(args[1]);
            if (targetPlayerIndex < 0 || targetPlayerIndex >= players.size()) {
                System.out.println("Invalid player number.");
                return false;
            }
            Player targetPlayer = players.get(targetPlayerIndex);
            if (districtIndex < 0 || districtIndex >= targetPlayer.getCity().size()) {
                System.out.println("Invalid district number.");
                return false;
            }
            if (player.getGold() < 1) {
                System.out.println("Not enough gold. Need 1 gold to use this ability.");
                return false;
            }
            DistrictCard destroyedDistrict = targetPlayer.getCity().get(districtIndex);
            player.removeGold(1);
            player.addCardToHand(destroyedDistrict);
            targetPlayer.getCity().remove(districtIndex);
            System.out.println("Paid 1 gold to take " + destroyedDistrict.getName() + " into your hand.");
            return true;
        } catch (NumberFormatException e) {
            System.out.println("Invalid input.");
            return false;
        }
    }

    private boolean useSchoolOfMagicAbility(Player player, String[] args) {
        if (args.length < 1) {
            System.out.println("Usage: school <color>");
            return false;
        }
        try {
            DistrictCard.Color color = DistrictCard.parseColor(args[0]);
            chosenColorForSchoolOfMagic = color;
            System.out.println("School of Magic is now considered " + color.toString().toLowerCase() + " for income purposes.");
            return true;
        } catch (IllegalArgumentException e) {
            System.out.println("Invalid color. Choose from: yellow, blue, green, red, purple");
            return false;
        }
    }

    private boolean useHauntedCityAbility(Player player, String[] args) {
        if (args.length < 1) {
            System.out.println("Usage: haunted <color>");
            return false;
        }
        try {
            DistrictCard.Color color = DistrictCard.parseColor(args[0]);
            chosenColorForHauntedCity = color;
            System.out.println("Haunted City is now considered " + color.toString().toLowerCase() + " for victory points.");
            return true;
        } catch (IllegalArgumentException e) {
            System.out.println("Invalid color. Choose from: yellow, blue, green, red, purple");
            return false;
        }
    }

    private boolean useLighthouseAbility(Player player) {
        System.out.println("Looking through the deck...");
        List<DistrictCard> deck = new ArrayList<>(districtDeck.getCards());
        Collections.shuffle(deck);
        System.out.println("Choose a card (1-" + deck.size() + "):");
        try {
            int cardIndex = Integer.parseInt(scanner.nextLine().trim()) - 1;
            if (cardIndex >= 0 && cardIndex < deck.size()) {
                DistrictCard chosenCard = deck.get(cardIndex);
                player.addCardToHand(chosenCard);
                deck.remove(cardIndex);
                districtDeck = new Deck<>();
                districtDeck.addCards(deck);
                System.out.println("Added " + chosenCard.getName() + " to your hand.");
                return true;
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid input.");
        }
        return false;
    }

    private boolean useArmoryAbility(Player player, String[] args) {
        if (args.length < 2) {
            System.out.println("Usage: armory <player number> <district number>");
            return false;
        }
        try {
            int targetPlayerIndex = Integer.parseInt(args[0]);
            int districtIndex = Integer.parseInt(args[1]);
            if (targetPlayerIndex < 0 || targetPlayerIndex >= players.size()) {
                System.out.println("Invalid player number.");
                return false;
            }
            Player targetPlayer = players.get(targetPlayerIndex);
            if (districtIndex < 0 || districtIndex >= targetPlayer.getCity().size()) {
                System.out.println("Invalid district number.");
                return false;
            }
            // Find and remove the Armory
            boolean foundArmory = false;
            for (int i = 0; i < player.getCity().size(); i++) {
                if (player.getCity().get(i).getName().equals("Armory")) {
                    player.getCity().remove(i);
                    foundArmory = true;
                    break;
                }
            }
            if (!foundArmory) {
                System.out.println("You don't have an Armory in your city.");
                return false;
            }
            // Destroy the target district
            DistrictCard destroyedDistrict = targetPlayer.getCity().get(districtIndex);
            targetPlayer.getCity().remove(districtIndex);
            System.out.println("Destroyed " + destroyedDistrict.getName() + " in player " + (targetPlayerIndex + 1) + "'s city.");
            return true;
        } catch (NumberFormatException e) {
            System.out.println("Invalid input.");
            return false;
        }
    }

    private boolean useMuseumAbility(Player player, String[] args) {
        if (args.length < 1) {
            System.out.println("Usage: museum <card number>");
            return false;
        }
        try {
            int cardIndex = Integer.parseInt(args[0]) - 1;
            if (cardIndex < 0 || cardIndex >= player.getHand().size()) {
                System.out.println("Invalid card number.");
                return false;
            }
            DistrictCard card = player.getHand().remove(cardIndex);
            museumCards.add(card); // Store the card under the Museum
            System.out.println("Placed " + card.getName() + " under the Museum.");
            return true;
        } catch (NumberFormatException e) {
            System.out.println("Invalid input.");
            return false;
        }
    }

    private boolean usePoorHouseAbility(Player player) {
        if (player.getGold() == 0) {
            player.addGold(1);
            System.out.println("Received 1 gold from Poor House.");
            return true;
        }
        System.out.println("You have gold, so Poor House's ability cannot be used.");
        return false;
    }

    private boolean useBellTowerAbility(Player player) {
        gameEndsAtSevenDistricts = true;
        System.out.println("Game will now end when a player builds their 7th district.");
        return true;
    }

    private boolean useParkAbility(Player player) {
        if (player.getHand().isEmpty()) {
            for (int i = 0; i < 2; i++) {
                DistrictCard card = districtDeck.draw();
                if (card != null) {
                    player.addCardToHand(card);
                }
            }
            System.out.println("Drew 2 cards from the deck.");
            return true;
        }
        System.out.println("You have cards in your hand, so Park's ability cannot be used.");
        return false;
    }

    // Modify the collection phase to handle Library and Observatory
    private void handleCollectionPhase(Player player) {
        if (player instanceof HumanPlayer) {
            System.out.println("\nCollect 2 gold or draw two cards and pick one [gold/cards]:");
            boolean validChoice = false;
            while (!validChoice) {
                System.out.print("> ");
                String input = scanner.nextLine().trim().toLowerCase();
                if (input.equals("gold")) {
                    player.takeIncome();
                    System.out.println("Player " + (players.indexOf(player) + 1) + " received 2 gold.");
                    validChoice = true;
                } else if (input.equals("cards")) {
                    // Check for Library
                    boolean hasLibrary = false;
                    for (DistrictCard district : player.getCity()) {
                        if (district.getName().equals("Library")) {
                            hasLibrary = true;
                            break;
                        }
                    }

                    // Check for Observatory
                    boolean hasObservatory = false;
                    for (DistrictCard district : player.getCity()) {
                        if (district.getName().equals("Observatory")) {
                            hasObservatory = true;
                            break;
                        }
                    }

                    List<DistrictCard> drawnCards = new ArrayList<>();
                    if (hasObservatory) {
                        // Draw 3 cards for Observatory
                        for (int i = 0; i < 3; i++) {
                            if (!districtDeck.getCards().isEmpty()) {
                                DistrictCard card = districtDeck.draw();
                                if (card != null) {
                                    drawnCards.add(card);
                                }
                            }
                        }
                    } else {
                        // Draw 2 cards normally
                        for (int i = 0; i < 2; i++) {
                            if (!districtDeck.getCards().isEmpty()) {
                                DistrictCard card = districtDeck.draw();
                                if (card != null) {
                                    drawnCards.add(card);
                                }
                            }
                        }
                    }
                    
                    if (drawnCards.isEmpty()) {
                        System.out.println("No cards available to draw. Taking gold instead.");
                        player.takeIncome();
                        System.out.println("Player " + (players.indexOf(player) + 1) + " received 2 gold.");
                    } else {
                        if (hasLibrary) {
                            // Keep both cards with Library
                            for (DistrictCard card : drawnCards) {
                                player.addCardToHand(card);
                            }
                            System.out.println("Player " + (players.indexOf(player) + 1) + " kept both cards.");
                        } else {
                            System.out.println("Pick one of the following cards: 'collect card <option>'");
                            for (int i = 0; i < drawnCards.size(); i++) {
                                DistrictCard card = drawnCards.get(i);
                                System.out.println((i + 1) + ". " + card.getName() + " [" + card.getColor() + "], cost: " + card.getCost());
                            }
                            
                            boolean validCardChoice = false;
                            while (!validCardChoice) {
                                System.out.print("> ");
                                try {
                                    String cardInput = scanner.nextLine().trim();
                                    int cardChoice;
                                    // Check if input starts with "collect card " prefix
                                    if (cardInput.toLowerCase().startsWith("collect card ")) {
                                        cardChoice = Integer.parseInt(cardInput.substring("collect card ".length()).trim());
                                    } else {
                                        // Also accept direct number input for backward compatibility
                                        cardChoice = Integer.parseInt(cardInput);
                                    }
                                    
                                    if (cardChoice > 0 && cardChoice <= drawnCards.size()) {
                                        DistrictCard selectedCard = drawnCards.get(cardChoice - 1);
                                        player.addCardToHand(selectedCard);
                                        System.out.println("Player " + (players.indexOf(player) + 1) + " chose " + selectedCard.getName());
                                        validCardChoice = true;
                                    }
                                } catch (NumberFormatException e) {
                                    // Invalid input, just continue
                                }
                            }
                        }
                    }
                    validChoice = true;
                }
            }
        } else {
            // Computer player collection logic
            if (player.getHand().size() < 2) {
                player.takeCards(districtDeck.getCards());
                System.out.println("Player " + (players.indexOf(player) + 1) + " drew cards.");
            } else {
                player.takeIncome();
                System.out.println("Player " + (players.indexOf(player) + 1) + " received 2 gold.");
            }
        }
    }

    // Modify the Warlord's destroy ability to handle Keep
    public int canDestroyDistrict(Player warlord, Player target, DistrictCard district) {
        // Check if the district is the Keep
        if (district.getName().equals("Keep")) {
            ui.showMessage("The Keep cannot be destroyed by the Warlord.");
            return -1;
        }

        // Check for Great Wall
        boolean hasGreatWall = false;
        for (DistrictCard d : target.getCity()) {
            if (d.getName().equals("Great Wall")) {
                hasGreatWall = true;
                break;
            }
        }

        int cost = district.getCost();
        if (hasGreatWall) {
            cost++; // Great Wall increases the cost by 1
        }

        int destructionCost = cost - 1; // Warlord pays 1 less than the cost
        
        if (warlord.getGold() < destructionCost) {
            // Only show the message for human players
            if (warlord instanceof citadels.player.HumanPlayer) {
                ui.showMessage("The Warlord needs " + destructionCost + " gold to destroy this district.");
            }
            return -1;
        }
        
        return destructionCost;
    }

    private boolean buildDistrict(Player player, DistrictCard card) {
        // Calculate effective cost with Factory discount for output message
        int effectiveCost = player.calculateEffectiveCost(card);
        
        // Check if player has enough gold
        if (player.getGold() < effectiveCost) {
            // Only show the message for human players
            if (player instanceof HumanPlayer) {
                System.out.println("Not enough gold to build this district.");
            }
            return false;
        }

        // Check if player already has this district
        for (DistrictCard builtCard : player.getCity()) {
            if (builtCard.getName().equals(card.getName())) {
                if (player instanceof HumanPlayer) {
                    System.out.println("You already have this district in your city.");
                }
                return false;
            }
        }

        // Check if player is the Architect and has already built 3 districts this turn
        if (player.getActiveCharacter() instanceof citadels.character.Architect) {
            citadels.character.Architect architect = (citadels.character.Architect) player.getActiveCharacter();
            if (!architect.canBuildMoreDistricts()) {
                if (player instanceof HumanPlayer) {
                    System.out.println("You have already built 3 districts this turn.");
                }
                return false;
            }
        }
        // Check if a non-Architect player has already built a district this turn
        else if (player.hasBuiltDistrictThisTurn()) {
            if (player instanceof HumanPlayer) {
                System.out.println("Can only build 1 district");
            }
            return false;
        }

        // Build the district - remove gold deduction since Player.buildDistrict handles it
        if (player.buildDistrict(card)) {
            // If player is the Architect, increment the districts built counter
            if (player.getActiveCharacter() instanceof citadels.character.Architect) {
                citadels.character.Architect architect = (citadels.character.Architect) player.getActiveCharacter();
                architect.districtBuilt();
            }
            // For non-Architect players, mark that they've built a district this turn
            else {
                player.setHasBuiltDistrictThisTurn(true);
            }
            
            // Only print the built message for human players
            if (player instanceof HumanPlayer) {
                // Show the effective cost in the output message
                System.out.println("Built " + card.getName() + " [" + card.getColor().toString().toLowerCase() + effectiveCost + "]");
            }
            
            // Don't wait for 't' input after building - this is the key change
            return true;
        } else {
            // If building failed, no need to restore gold since we didn't deduct it here
            if (player instanceof HumanPlayer) {
                System.out.println("Failed to build " + card.getName());
            }
            return false;
        }
    }

    /**
     * Helper method to wait for 't' input, but also handle other commands
     * @return true if 't' was pressed, false for other valid commands
     */
    private boolean waitForTInput() {
        System.out.print("> ");
        String input = scanner.nextLine().trim().toLowerCase();
        
        // Process commands other than 't'
        while (!input.equals("t")) {
            if (input.equals("help")) {
                ui.displayHelp();
            } else if (input.equals("all")) {
                ui.displayAllPlayersInfo();
            } else if (input.equals("hand")) {
                ui.displayHand(0); // Always show human player's hand
            } else if (input.equals("gold")) {
                ui.displayGold(0); // Show human player's gold
            } else if (input.equals("city") || input.equals("list") || input.equals("citadel")) {
                ui.displayCity(0); // Show human player's city by default
            } else if (input.equals("debug")) {
                ui.toggleDebugMode(); // Allow debug command during any turn
            } else if (input.startsWith("city ") || input.startsWith("list ") || input.startsWith("citadel ")) {
                try {
                    String[] parts = input.split(" ", 2);
                    if (parts.length > 1) {
                        int playerNum = Integer.parseInt(parts[1]) - 1;
                        if (playerNum >= 0 && playerNum < players.size()) {
                            ui.displayCity(playerNum);
                        } else {
                            System.out.println("Invalid player number. Must be between 1 and " + players.size());
                        }
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Invalid player number. Must be a number between 1 and " + players.size());
                }
            } else if (input.startsWith("save ")) {
                String[] parts = input.split(" ", 2);
                if (parts.length == 2) {
                    String filename = parts[1].trim();
                    try {
                        if (ui.saveGame(filename)) {
                            System.out.println("Game saved successfully to: " + filename);
                            return false; // Continue game after saving
                        }
                    } catch (Exception e) {
                        System.out.println("Error saving game: " + e.getMessage());
                    }
                } else {
                    System.out.println("Please specify a filename.");
                }
            } else if (input.startsWith("build ")) {
                // For build commands, forward to the UI to handle
                String[] parts = input.split(" ", 2);
                if (parts.length == 2) {
                    try {
                        int cardIndex = Integer.parseInt(parts[1]) - 1;
                        Player player = players.get(0); // Human player is always at index 0
                        
                        // Check if the card index is valid
                        if (cardIndex >= 0 && cardIndex < player.getHand().size()) {
                            DistrictCard card = player.getHand().get(cardIndex);
                            
                            // Check if player can build this district
                            if (player.canBuildDistrict(card)) {
                                buildDistrict(player, card);
                                System.out.println("You built " + card.getName());
                            } else {
                                System.out.println("Cannot build " + card.getName() + ". Not enough gold or already built.");
                            }
                        } else {
                            System.out.println("Invalid card index. Please choose a card from 1 to " + player.getHand().size());
                        }
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid input. Please use 'build X' where X is the card number.");
                    }
                }
                return false; // Continue turn after attempt to build
            } else {
                System.out.println("Invalid input. Press 't' to continue or 'help' for commands");
            }
            
            System.out.print("> ");
            input = scanner.nextLine().trim().toLowerCase();
        }
        
        return true; // User pressed 't' to continue
    }

    // Add computer player district building logic
    private void handleComputerPlayerBuildPhase(ComputerPlayer player) {
        // Implement computer player district building logic here
        List<DistrictCard> affordableDistricts = new ArrayList<>();
        
        // Find districts the bot can afford to build
        for (DistrictCard card : player.getHand()) {
            if (player.getGold() >= card.getCost()) {
                // Check if player already has this district
                boolean alreadyBuilt = false;
                for (DistrictCard built : player.getCity()) {
                    if (built.getName().equals(card.getName())) {
                        alreadyBuilt = true;
                        break;
                    }
                }
                
                if (!alreadyBuilt) {
                    affordableDistricts.add(card);
                }
            }
        }
        
        // If no affordable districts, skip building
        if (affordableDistricts.isEmpty()) {
            return;
        }
        
        // Sort by cost (highest first) for basic strategy
        Collections.sort(affordableDistricts, (a, b) -> Integer.compare(b.getCost(), a.getCost()));
        
        // Determine max districts to build
        int maxToBuild = 1;
        if (player.getActiveCharacter() instanceof citadels.character.Architect) {
            maxToBuild = 3;
        }
        
        // Build districts
        int built = 0;
        for (DistrictCard card : affordableDistricts) {
            if (built >= maxToBuild) {
                break;
            }
            
            // Build district
            boolean success = buildDistrict(player, card);
            if (success) {
                built++;
                System.out.println("Player " + (players.indexOf(player) + 1) + " built a " + card.getName() + " [" + card.getColor().toString().toLowerCase() + card.getCost() + "] in their city.");
            }
        }
    }
}