package citadels.util;

import citadels.Game;
import citadels.GameState;
import citadels.cards.DistrictCard;
import citadels.config.GameConfig;
import citadels.player.Player;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Tests for the FileHandler class that handles saving and loading game states.
 */
public class FileHandlerTest {

    private TestFileHandler fileHandler;
    private Game mockGame;
    private String testSaveDir;
    private static final String TEST_FILENAME = "test_save.json";

    @TempDir
    Path tempDir;

    /**
     * Setup for tests - creates temporary directory and mocks.
     * @throws Exception if there's an error during setup
     */
    @BeforeEach
    public void setUp() throws Exception {
        // Create a temporary directory for test saves
        testSaveDir = TestUtils.createTempSaveDir(tempDir);
        
        fileHandler = new TestFileHandler(testSaveDir);
        mockGame = mock(Game.class);
        
        // Setup game mock with basic data
        when(mockGame.getCrownOwner()).thenReturn(1);
        when(mockGame.getCurrentRound()).thenReturn(2);
        when(mockGame.isGameEnded()).thenReturn(false);
        
        List<Player> mockPlayers = new ArrayList<>();
        Player mockPlayer = mock(Player.class);
        when(mockPlayer.getId()).thenReturn(1);
        when(mockPlayer.getName()).thenReturn("Test Player");
        when(mockPlayer.getGold()).thenReturn(10);
        when(mockPlayer.getHand()).thenReturn(new ArrayList<>());
        when(mockPlayer.getCity()).thenReturn(new ArrayList<>());
        mockPlayers.add(mockPlayer);
        
        when(mockGame.getPlayers()).thenReturn(mockPlayers);
        
        // Mock district deck
        when(mockGame.getDistrictDeck()).thenReturn(mock(citadels.cards.DistrictDeck.class));
        when(mockGame.getDistrictDeck().getCards()).thenReturn(new ArrayList<>());
        
        // Mock character deck
        when(mockGame.getCharacterDeck()).thenReturn(new ArrayList<>());
    }

    /**
     * Custom FileHandler for testing that uses a specified saves directory.
     */
    private static class TestFileHandler extends FileHandler {
        private final String savesDirectory;
        
        public TestFileHandler(String savesDirectory) {
            super(false); // Don't initialize in constructor
            this.savesDirectory = savesDirectory;
            ensureSaveDirectoryExists(); // Call manually after field is set
        }
        
        @Override
        protected String getSavesDirectory() {
            return savesDirectory;
        }
    }

    /**
     * Tests that the save directory is created properly when it doesn't exist.
     */
    @Test
    public void testEnsureSaveDirectoryExists() {
        File savesDir = new File(testSaveDir);
        assertTrue(savesDir.exists(), "Save directory should be created");
        assertTrue(savesDir.isDirectory(), "Save path should be a directory");
    }

    /**
     * Tests that saving a game works properly and creates a file.
     */
    @Test
    public void testSaveGame() {
        boolean result = fileHandler.saveGame(mockGame, TEST_FILENAME);
        
        assertTrue(result, "Save operation should succeed");
        
        File saveFile = new File(testSaveDir, TEST_FILENAME);
        assertTrue(saveFile.exists(), "Save file should exist");
        assertTrue(saveFile.length() > 0, "Save file should have content");
    }

    /**
     * Tests that saving with the same filename twice fails due to file already existing.
     */
    @Test
    public void testSaveGameWithExistingFile() {
        // First save should succeed
        assertTrue(fileHandler.saveGame(mockGame, TEST_FILENAME), "First save should succeed");
        
        // Second save with same name should fail
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            fileHandler.saveGame(mockGame, TEST_FILENAME);
        });
        
        assertTrue(exception.getMessage().contains("already exists"), 
                "Exception message should mention file already exists");
    }

    /**
     * Tests that loading a saved game properly restores the game state.
     */
    @Test
    public void testLoadGame() {
        // Save the game first
        assertTrue(fileHandler.saveGame(mockGame, TEST_FILENAME), "Save should succeed");
        
        // Load the game
        GameState loadedState = fileHandler.loadGame(TEST_FILENAME);
        
        // Verify the loaded state matches what we saved
        assertNotNull(loadedState, "Loaded state should not be null");
        assertEquals(1, loadedState.getCrownOwner(), "Crown owner should match");
        assertEquals(2, loadedState.getCurrentRound(), "Current round should match");
        assertFalse(loadedState.isGameEnded(), "Game ended flag should match");
        assertEquals(1, loadedState.getPlayers().size(), "Number of players should match");
        assertEquals(1, loadedState.getPlayers().get(0).getId(), "Player ID should match");
        assertEquals("Test Player", loadedState.getPlayers().get(0).getName(), "Player name should match");
        assertEquals(10, loadedState.getPlayers().get(0).getGold(), "Player gold should match");
    }

    /**
     * Tests that loading a non-existent file returns null.
     */
    @Test
    public void testLoadGameNonExistentFile() {
        // Try to load a file that doesn't exist
        GameState loadedState = fileHandler.loadGame("nonexistent_file.json");
        
        // Should return null for a non-existent file
        assertNull(loadedState, "Loading non-existent file should return null");
    }

    /**
     * Tests that trying to load a corrupted/invalid save file returns null.
     * @throws IOException if there's an I/O error when creating the test file
     */
    @Test
    public void testLoadGameCorruptedFile() throws IOException {
        // Create a file with invalid JSON content
        File invalidFile = new File(testSaveDir, "invalid.json");
        Files.write(invalidFile.toPath(), "This is not valid JSON".getBytes());
        
        // Try to load the invalid file
        GameState loadedState = fileHandler.loadGame("invalid.json");
        
        // Should return null for an invalid file
        assertNull(loadedState, "Loading corrupted file should return null");
    }

    /**
     * Tests that file extension is automatically added if missing.
     */
    @Test
    public void testSaveGameWithoutExtension() {
        String filenameWithoutExtension = "test_save_no_extension";
        
        // Save with filename that doesn't have extension
        boolean result = fileHandler.saveGame(mockGame, filenameWithoutExtension);
        
        assertTrue(result, "Save should succeed");
        
        // Check that file was created with the extension added
        File saveFile = new File(testSaveDir, filenameWithoutExtension + GameConfig.SAVE_FILE_EXTENSION);
        assertTrue(saveFile.exists(), "Save file with added extension should exist");
    }
    
    /**
     * Tests validation of the .json extension requirement.
     */
    @Test
    public void testSaveWithInvalidExtension() {
        String filenameWithInvalidExtension = "test_save.txt";
        
        // Save should add .json extension even if another extension was provided
        boolean result = fileHandler.saveGame(mockGame, filenameWithInvalidExtension);
        
        assertTrue(result, "Save should succeed");
        
        // The file should be saved with .json extension
        File saveFile = new File(testSaveDir, "test_save.txt" + GameConfig.SAVE_FILE_EXTENSION);
        assertTrue(saveFile.exists(), "Save file should exist with .json extension appended");
        
        // Original filename without json extension should not exist
        File invalidFile = new File(testSaveDir, filenameWithInvalidExtension);
        assertFalse(invalidFile.exists(), "File with invalid extension should not exist");
    }
} 