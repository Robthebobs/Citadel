package citadels.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import citadels.Game;
import citadels.GameState;
import citadels.config.GameConfig;
import citadels.player.Player;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;

/**
 * Handles saving and loading game states to/from files.
 */
public class FileHandler {
    private final ObjectMapper objectMapper;

    /**
     * Constructor for FileHandler.
     * Initializes the ObjectMapper with pretty printing enabled.
     */
    public FileHandler() {
        this(true);
    }
    
    /**
     * Constructor for FileHandler with option to skip directory initialization.
     * @param initializeDirectory If true, ensures the save directory exists
     */
    public FileHandler(boolean initializeDirectory) {
        this.objectMapper = new ObjectMapper();
        objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
        if (initializeDirectory) {
            ensureSaveDirectoryExists();
        }
    }
    
    /**
     * Gets the saves directory path. This method can be overridden in tests.
     * @return The saves directory path
     */
    protected String getSavesDirectory() {
        return GameConfig.SAVES_DIRECTORY;
    }

    /**
     * Ensures the save directory exists.
     * @throws RuntimeException if directory creation fails
     */
    public void ensureSaveDirectoryExists() {
        File savesDir = new File(getSavesDirectory());
        if (!savesDir.exists()) {
            boolean created = savesDir.mkdirs();
            if (!created) {
                throw new RuntimeException("Failed to create save directory: " + getSavesDirectory());
            }
        } else if (!savesDir.isDirectory()) {
            throw new RuntimeException("Save path exists but is not a directory: " + getSavesDirectory());
        }
    }

    /**
     * Saves the current game state to a file.
     * @param game The game to save
     * @param filename The name of the file to save to
     * @return True if the save was successful, false otherwise
     */
    public boolean saveGame(Game game, String filename) {
        filename = FileHandlerUtils.validateFilename(filename, GameConfig.SAVE_FILE_EXTENSION);
        
        try {
            GameState state = new GameState();
            state.setCrownOwner(game.getCrownOwner());
            state.setCurrentRound(game.getCurrentRound());
            state.setGameEnded(game.isGameEnded());

            ArrayList<GameState.PlayerState> playerStates = new ArrayList<GameState.PlayerState>();
            for (Player player : game.getPlayers()) {
                playerStates.add(FileHandlerUtils.createPlayerState(player));
            }
            state.setPlayers(playerStates);

            state.setDistrictDeck(new ArrayList<>(game.getDistrictDeck().getCards()));
            state.setCharacterDeck(new ArrayList<>(game.getCharacterDeck()));

            File file = new File(getSavesDirectory(), filename);
            if (file.exists()) {
                throw new IllegalArgumentException("A save file with this name already exists. Please choose a different name.");
            }
            objectMapper.writeValue(file, state);
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Loads a game state from a file.
     * @param filename The name of the file to load from
     * @return The loaded game state, or null if loading failed
     */
    public GameState loadGame(String filename) {
        try {
            File file = new File(getSavesDirectory(), filename);
            return objectMapper.readValue(file, GameState.class);
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }
} 