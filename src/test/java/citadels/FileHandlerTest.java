package citadels;

import citadels.cards.CharacterCard;
import citadels.cards.Deck;
import citadels.cards.DistrictCard;
import citadels.player.Player;
import citadels.player.HumanPlayer;
import citadels.util.FileHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Tests for the FileHandler class.
 */
public class FileHandlerTest {
    
    private FileHandler fileHandler;
    private Game game;
    
    @TempDir
    Path tempDir;
    
    @BeforeEach
    public void setup() {
        // Create a subclass of FileHandler that overrides getSavesDirectory to use our temp directory
        fileHandler = new FileHandler(false) {
            @Override
            protected String getSavesDirectory() {
                return tempDir.toString();
            }
        };
        
        // Initialize the save directory
        fileHandler.ensureSaveDirectoryExists();
        
        // Mock Game and its dependencies
        game = mock(Game.class);
    }
    
    /**
     * Test ensuring save directory exists
     */
    @Test
    public void testEnsureSaveDirectoryExists() {
        // Create a FileHandler that uses a subdirectory of our temp directory
        File subDir = new File(tempDir.toFile(), "subdir");
        assertFalse(subDir.exists()); // Verify it doesn't exist yet
        
        FileHandler subDirHandler = new FileHandler(false) {
            @Override
            protected String getSavesDirectory() {
                return subDir.getAbsolutePath();
            }
        };
        
        // Call the method to create the directory
        subDirHandler.ensureSaveDirectoryExists();
        
        // Verify directory was created
        assertTrue(subDir.exists());
        assertTrue(subDir.isDirectory());
    }
    
    /**
     * Test saving a game to a file (basic test)
     */
    @Test
    public void testSaveGameBasic() {
        // Setup minimal game data
        List<Player> players = new ArrayList<>();
        Player player = new HumanPlayer(1);
        players.add(player);
        when(game.getPlayers()).thenReturn(players);
        
        // Mock crown owner (an integer in the Game class)
        when(game.getCrownOwner()).thenReturn(0);
        when(game.getCurrentRound()).thenReturn(1);
        when(game.isGameEnded()).thenReturn(false);
        
        // Create mock district deck
        Deck<DistrictCard> districtDeck = new Deck<>();
        when(game.getDistrictDeck()).thenReturn(districtDeck);
        
        // Create mock character deck
        List<CharacterCard> characterDeck = new ArrayList<>();
        characterDeck.add(new CharacterCard("Assassin", 1));
        when(game.getCharacterDeck()).thenReturn(characterDeck);
        
        // Test saving the game
        boolean result = fileHandler.saveGame(game, "testSave");
        assertTrue(result);
        
        // Verify the file exists
        File savedFile = new File(tempDir.toFile(), "testSave.json");
        assertTrue(savedFile.exists());
    }
    
    /**
     * Test saving a game with existing filename
     */
    @Test
    public void testSaveGameExistingFile() {
        // Setup minimal game data
        List<Player> players = new ArrayList<>();
        Player player = new HumanPlayer(1);
        players.add(player);
        when(game.getPlayers()).thenReturn(players);
        
        // Mock other game state
        when(game.getCrownOwner()).thenReturn(0);
        when(game.getCurrentRound()).thenReturn(1);
        when(game.isGameEnded()).thenReturn(false);
        
        // Mock empty decks
        Deck<DistrictCard> emptyDeck = new Deck<>();
        when(game.getDistrictDeck()).thenReturn(emptyDeck);
        when(game.getCharacterDeck()).thenReturn(new ArrayList<>());
        
        // Save the game first time (should succeed)
        boolean firstSave = fileHandler.saveGame(game, "duplicate");
        assertTrue(firstSave);
        
        // Now try to save with the same name (should fail)
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            fileHandler.saveGame(game, "duplicate");
        });
        
        assertTrue(exception.getMessage().contains("already exists"));
    }
    
    /**
     * Test constructor with default parameters
     */
    @Test
    public void testConstructor() {
        // Just create a standard FileHandler and ensure it doesn't throw exceptions
        FileHandler handler = new FileHandler();
        assertNotNull(handler);
    }
    
    /**
     * Test loading a game from a file
     * @throws IOException if there's an error reading or writing files
     */
    @Test
    public void testLoadGame() throws IOException {
        // First save a game
        List<Player> players = new ArrayList<>();
        Player player1 = new HumanPlayer(1);
        player1.setName("LoadTestPlayer");
        players.add(player1);
        when(game.getPlayers()).thenReturn(players);
        
        Deck<DistrictCard> emptyDeck = new Deck<>();
        when(game.getDistrictDeck()).thenReturn(emptyDeck);
        when(game.getCharacterDeck()).thenReturn(new ArrayList<>());
        
        fileHandler.saveGame(game, "loadTest");
        
        // Now load the game
        GameState loadedState = fileHandler.loadGame("loadTest.json");
        
        // Verify basic game state
        assertNotNull(loadedState);
        assertFalse(loadedState.isGameEnded());
        assertEquals(1, loadedState.getPlayers().size());
        assertEquals("LoadTestPlayer", loadedState.getPlayers().get(0).getName());
    }
    
    /**
     * Test loading a non-existent file
     */
    @Test
    public void testLoadNonExistentFile() {
        GameState loadedState = fileHandler.loadGame("nonexistent.json");
        assertNull(loadedState);
    }
}