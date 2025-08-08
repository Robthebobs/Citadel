package citadels.controller;

import citadels.Game;
import citadels.GameState;
import citadels.cards.CharacterCard;
import citadels.cards.DistrictCard;
import citadels.character.Character;
import citadels.config.GameConfig;
import citadels.factory.CharacterFactory;
import citadels.player.ComputerPlayer;
import citadels.player.HumanPlayer;
import citadels.player.Player;
import citadels.util.FileHandler;

import java.io.File;
import java.util.List;

/**
 * The controller for game operations, mediating between the Game model and UI.
 */
public class GameController {
    private Game game;
    private FileHandler fileHandler;
    
    /**
     * Creates a new GameController.
     * @param game The Game instance to control
     */
    public GameController(Game game) {
        this.game = game;
        this.fileHandler = new FileHandler();
    }
    
    /**
     * Gets the saves directory path. This method can be overridden in tests.
     * @return The saves directory path
     */
    protected String getSavesDirectory() {
        return GameConfig.SAVES_DIRECTORY;
    }
    
    /**
     * Initializes a new game with the specified number of players.
     * @param numPlayers The number of players to create
     */
    public void initializeGame(int numPlayers) {
        if (numPlayers < GameConfig.MIN_PLAYERS || numPlayers > GameConfig.MAX_PLAYERS) {
            throw new IllegalArgumentException("Number of players must be between " + 
                GameConfig.MIN_PLAYERS + " and " + GameConfig.MAX_PLAYERS);
        }
        
        game.initializeGame(numPlayers);
    }
    
    /**
     * Loads a game from a save file.
     * @param filename The name of the save file
     * @return true if the game was loaded successfully, false otherwise
     */
    public boolean loadGame(String filename) {
        filename = ensureFileExtension(filename);
        validateFilename(filename);
        
        File saveFile = new File(getSavesDirectory() + "/" + filename);
        if (!saveFile.exists()) {
            return false;
        }
        
        try {
            GameState state = fileHandler.loadGame(filename);
            if (state != null) {
                game.restoreFromState(state);
                return true;
            }
        } catch (Exception e) {
            System.err.println("Error loading game: " + e.getMessage());
        }
        
        return false;
    }
    
    /**
     * Saves the current game state.
     * @param filename The name of the save file
     * @return true if the game was saved successfully, false otherwise
     */
    public boolean saveGame(String filename) {
        filename = ensureFileExtension(filename);
        validateFilename(filename);
        
        try {
            return fileHandler.saveGame(game, filename);
        } catch (Exception e) {
            System.err.println("Error saving game: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Ensures the filename has the correct extension.
     * @param filename The filename to check
     * @return The filename with the correct extension
     */
    private String ensureFileExtension(String filename) {
        if (!filename.endsWith(GameConfig.SAVE_FILE_EXTENSION)) {
            filename += GameConfig.SAVE_FILE_EXTENSION;
        }
        return filename;
    }
    
    /**
     * Validates a filename to prevent path traversal.
     * @param filename The filename to validate
     * @throws IllegalArgumentException if the filename contains invalid characters
     */
    private void validateFilename(String filename) {
        if (filename.contains("/") || filename.contains("\\") || filename.contains("..")) {
            throw new IllegalArgumentException("Invalid filename. Filenames cannot contain path separators or parent directory references.");
        }
    }
    
    /**
     * Gets the list of saved games.
     * @return An array of save files, sorted alphabetically
     */
    public File[] getSavedGames() {
        File savesDir = new File(getSavesDirectory());
        if (!savesDir.exists()) {
            savesDir.mkdir();
            return new File[0];
        }
        
        File[] saveFiles = savesDir.listFiles((dir, name) -> name.endsWith(GameConfig.SAVE_FILE_EXTENSION));
        if (saveFiles != null) {
            java.util.Arrays.sort(saveFiles);
        }
        return saveFiles != null ? saveFiles : new File[0];
    }
    
    /**
     * Processes the next player's turn.
     * @return true if the turn was processed, false otherwise
     */
    public boolean processPlayerTurn() {
        return game.processNextTurn();
    }
    
    /**
     * Gets the character logic for a given character card.
     * @param card The character card
     * @return The character logic instance
     */
    public Character createCharacterLogic(CharacterCard card) {
        return CharacterFactory.createCharacter(card);
    }
    
    /**
     * Gets the list of players in the game.
     * @return The list of players
     */
    public List<Player> getPlayers() {
        return game.getPlayers();
    }
    
    /**
     * Gets the specified player.
     * @param playerIndex The index of the player
     * @return The player at the specified index
     */
    public Player getPlayer(int playerIndex) {
        List<Player> players = game.getPlayers();
        if (playerIndex >= 0 && playerIndex < players.size()) {
            return players.get(playerIndex);
        }
        return null;
    }
    
    /**
     * Gets the human player (always at index 0).
     * @return The human player
     */
    public HumanPlayer getHumanPlayer() {
        List<Player> players = game.getPlayers();
        if (!players.isEmpty() && players.get(0) instanceof HumanPlayer) {
            return (HumanPlayer) players.get(0);
        }
        return null;
    }
    
    /**
     * Checks if the game has ended.
     * @return true if the game has ended, false otherwise
     */
    public boolean isGameEnded() {
        return game.isGameEnded();
    }
    
    /**
     * Gets the winner of the game.
     * @return The winning player
     */
    public Player getWinner() {
        return game.getWinner();
    }
} 