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
import citadels.util.TestUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Tests for GameController class which manages game operations.
 */
public class GameControllerTest {

    private TestGameController controller;
    private Game mockGame;
    private FileHandler mockFileHandler;
    private String testSaveDir;

    @TempDir
    Path tempDir;

    /**
     * Setup before each test - creates mocks and controller instance.
     * @throws Exception if there's an error during setup
     */
    @BeforeEach
    public void setUp() throws Exception {
        // Set up test save directory
        testSaveDir = TestUtils.createTempSaveDir(tempDir);
        
        // Create mocks
        mockGame = mock(Game.class);
        mockFileHandler = mock(FileHandler.class);
        
        // Create controller with mock game and custom save directory
        controller = new TestGameController(mockGame, testSaveDir);
        
        // Inject mock file handler using reflection
        java.lang.reflect.Field fileHandlerField = GameController.class.getDeclaredField("fileHandler");
        fileHandlerField.setAccessible(true);
        fileHandlerField.set(controller, mockFileHandler);
    }
    
    /**
     * Test implementation of GameController that uses a specified saves directory.
     */
    private static class TestGameController extends GameController {
        private final String testSaveDir;
        
        public TestGameController(Game game, String testSaveDir) {
            super(game);
            this.testSaveDir = testSaveDir;
        }
        
        @Override
        protected String getSavesDirectory() {
            return testSaveDir;
        }
    }

    /**
     * Tests initialization of game with valid player count.
     */
    @Test
    public void testInitializeGameWithValidPlayerCount() {
        // Test initialization with valid player counts
        controller.initializeGame(4);
        verify(mockGame).initializeGame(4);
        
        controller.initializeGame(7);
        verify(mockGame).initializeGame(7);
    }

    /**
     * Tests that initialization fails with invalid player count (too few).
     */
    @Test
    public void testInitializeGameWithTooFewPlayers() {
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            controller.initializeGame(3); // Minimum is 4
        });
        
        assertTrue(exception.getMessage().contains("Number of players must be between"), 
                "Exception should mention valid player range");
    }

    /**
     * Tests that initialization fails with invalid player count (too many).
     */
    @Test
    public void testInitializeGameWithTooManyPlayers() {
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            controller.initializeGame(8); // Maximum is 7
        });
        
        assertTrue(exception.getMessage().contains("Number of players must be between"), 
                "Exception should mention valid player range");
    }

    /**
     * Tests loading a game that exists.
     */
    @Test
    public void testLoadExistingGame() {
        // Create a mock file that "exists"
        String filename = "test_game.json";
        File mockFile = new File(testSaveDir, filename);
        try {
            Files.createFile(mockFile.toPath());
        } catch (Exception e) {
            fail("Failed to create test file: " + e.getMessage());
        }
        
        // Mock successful load
        GameState mockState = mock(GameState.class);
        when(mockFileHandler.loadGame(filename)).thenReturn(mockState);
        
        boolean result = controller.loadGame(filename);
        
        assertTrue(result, "Loading existing game should return true");
        verify(mockGame).restoreFromState(mockState);
    }

    /**
     * Tests loading a game that doesn't exist.
     */
    @Test
    public void testLoadNonExistentGame() {
        String filename = "nonexistent_game.json";
        
        boolean result = controller.loadGame(filename);
        
        assertFalse(result, "Loading non-existent game should return false");
        verify(mockFileHandler, never()).loadGame(anyString());
        verify(mockGame, never()).restoreFromState(any(GameState.class));
    }

    /**
     * Tests saving a game successfully.
     */
    @Test
    public void testSaveGame() {
        String filename = "test_save.json";
        when(mockFileHandler.saveGame(eq(mockGame), anyString())).thenReturn(true);
        
        boolean result = controller.saveGame(filename);
        
        assertTrue(result, "Save should return true when successful");
        
        // Verify filename was properly handled (extension added if needed)
        ArgumentCaptor<String> filenameCaptor = ArgumentCaptor.forClass(String.class);
        verify(mockFileHandler).saveGame(eq(mockGame), filenameCaptor.capture());
        
        String capturedFilename = filenameCaptor.getValue();
        assertTrue(capturedFilename.endsWith(GameConfig.SAVE_FILE_EXTENSION), 
                "Filename should have proper extension");
    }

    /**
     * Tests filename extension handling in saveGame method.
     */
    @Test
    public void testSaveGameFilenameHandling() {
        // Test with filename that already has extension
        String filenameWithExt = "test_save" + GameConfig.SAVE_FILE_EXTENSION;
        when(mockFileHandler.saveGame(eq(mockGame), anyString())).thenReturn(true);
        
        controller.saveGame(filenameWithExt);
        
        // Verify the extension wasn't duplicated
        ArgumentCaptor<String> filenameCaptor = ArgumentCaptor.forClass(String.class);
        verify(mockFileHandler).saveGame(eq(mockGame), filenameCaptor.capture());
        
        assertEquals(filenameWithExt, filenameCaptor.getValue(), 
                "Filename with extension should not be modified");
    }

    /**
     * Tests validation of filenames to prevent path traversal.
     */
    @Test
    public void testFilenameValidation() {
        when(mockFileHandler.saveGame(eq(mockGame), anyString())).thenReturn(true);
        
        // Test with invalid filenames (path traversal attempts)
        String[] invalidFilenames = {
            "../malicious.json",
            "..\\malicious.json",
            "/tmp/malicious.json",
            "C:\\malicious.json"
        };
        
        for (String invalidName : invalidFilenames) {
            Exception exception = assertThrows(IllegalArgumentException.class, () -> {
                controller.saveGame(invalidName);
            });
            
            assertTrue(exception.getMessage().contains("Invalid filename"), 
                    "Should reject filename with path separators: " + invalidName);
        }
    }

    /**
     * Tests retrieval of saved games list.
     */
    @Test
    public void testGetSavedGames() {
        // Create some mock save files
        try {
            Files.createFile(new File(testSaveDir, "save1.json").toPath());
            Files.createFile(new File(testSaveDir, "save2.json").toPath());
            Files.createFile(new File(testSaveDir, "not_a_save.txt").toPath()); // Should be ignored
        } catch (Exception e) {
            fail("Failed to create test files: " + e.getMessage());
        }
        
        File[] saveFiles = controller.getSavedGames();
        
        assertEquals(2, saveFiles.length, "Should return only .json files");
        
        // Check that files are sorted alphabetically
        assertTrue(saveFiles[0].getName().compareTo(saveFiles[1].getName()) < 0, 
                "Files should be sorted alphabetically");
    }

    /**
     * Tests getting player by index.
     */
    @Test
    public void testGetPlayer() {
        // Setup mock players
        List<Player> mockPlayers = new ArrayList<>();
        Player mockPlayer1 = mock(Player.class);
        Player mockPlayer2 = mock(Player.class);
        mockPlayers.add(mockPlayer1);
        mockPlayers.add(mockPlayer2);
        
        when(mockGame.getPlayers()).thenReturn(mockPlayers);
        
        // Test valid indices
        assertEquals(mockPlayer1, controller.getPlayer(0), "Should return player at index 0");
        assertEquals(mockPlayer2, controller.getPlayer(1), "Should return player at index 1");
        
        // Test invalid indices
        assertNull(controller.getPlayer(-1), "Should return null for negative index");
        assertNull(controller.getPlayer(2), "Should return null for out of bounds index");
    }

    /**
     * Tests getting the human player.
     */
    @Test
    public void testGetHumanPlayer() {
        // Setup mock players with human player at index 0
        List<Player> mockPlayers = new ArrayList<>();
        HumanPlayer mockHumanPlayer = mock(HumanPlayer.class);
        ComputerPlayer mockComputerPlayer = mock(ComputerPlayer.class);
        mockPlayers.add(mockHumanPlayer);
        mockPlayers.add(mockComputerPlayer);
        
        when(mockGame.getPlayers()).thenReturn(mockPlayers);
        
        // Test getting human player
        assertEquals(mockHumanPlayer, controller.getHumanPlayer(), "Should return human player at index 0");
        
        // Test with non-human player at index 0
        mockPlayers.clear();
        mockPlayers.add(mockComputerPlayer);
        
        assertNull(controller.getHumanPlayer(), "Should return null if no human player at index 0");
    }

    /**
     * Tests character logic creation.
     */
    @Test
    public void testCreateCharacterLogic() {
        // Setup
        CharacterCard mockCard = mock(CharacterCard.class);
        citadels.character.Character mockCharacter = mock(citadels.character.Character.class);
        
        // Use mockStatic for CharacterFactory since we're using static methods
        try (MockedStatic<CharacterFactory> mockedFactory = mockStatic(CharacterFactory.class)) {
            // Configure the mock
            mockedFactory.when(() -> CharacterFactory.createCharacter(mockCard)).thenReturn(mockCharacter);
            
            // Execute
            citadels.character.Character result = controller.createCharacterLogic(mockCard);
            
            // Verify
            assertEquals(mockCharacter, result, "Should return character from CharacterFactory");
            mockedFactory.verify(() -> CharacterFactory.createCharacter(mockCard));
        }
    }

    /**
     * Tests game end and winner checks.
     */
    @Test
    public void testGameEndAndWinner() {
        Player mockWinner = mock(Player.class);
        
        when(mockGame.isGameEnded()).thenReturn(true);
        when(mockGame.getWinner()).thenReturn(mockWinner);
        
        assertTrue(controller.isGameEnded(), "Should return game ended state from game");
        assertEquals(mockWinner, controller.getWinner(), "Should return winner from game");
    }
} 