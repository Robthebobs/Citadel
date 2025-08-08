package citadels.util;

import citadels.GameState;
import citadels.player.Player;
import java.util.ArrayList;
import java.util.List;

/**
 * Utility class with static methods that can be shared between FileHandler implementations.
 * This helps reduce code duplication while maintaining backward compatibility.
 */
public class FileHandlerUtils {
    
    /**
     * Creates a GameState.PlayerState from a Player object.
     * This method is used by both FileHandler implementations.
     * 
     * @param player The player to create a state for
     * @return The created PlayerState
     */
    public static GameState.PlayerState createPlayerState(Player player) {
        GameState.PlayerState playerState = new GameState.PlayerState();
        playerState.setId(player.getId());
        playerState.setName(player.getName());
        playerState.setGold(player.getGold());
        playerState.setHand(new ArrayList<>(player.getHand()));
        playerState.setCity(new ArrayList<>(player.getCity()));
        playerState.setCharacter(player.getCharacter());
        return playerState;
    }
    
    /**
     * Validates a filename and ensures it has a json extension.
     * 
     * @param filename The filename to validate
     * @param extension The extension to ensure (including the dot, e.g. ".json")
     * @return The validated filename with extension
     */
    public static String validateFilename(String filename, String extension) {
        if (filename == null) {
            throw new NullPointerException("Filename cannot be null");
        }
        
        if (!filename.toLowerCase().endsWith(extension)) {
            return filename + extension;
        }
        
        return filename;
    }
} 