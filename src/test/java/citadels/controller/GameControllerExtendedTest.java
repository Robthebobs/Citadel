package citadels.controller;

import citadels.Game;
import citadels.GameState;
import citadels.cards.CharacterCard;
import citadels.cards.DistrictCard;
import citadels.character.Character;
import citadels.config.GameConfig;
import citadels.player.Player;
import citadels.util.FileHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Extended tests for GameController class focusing on improving coverage
 */
public class GameControllerExtendedTest {
    
    private GameController controller;
    private Game mockGame;
    private FileHandler mockFileHandler;
    
    @TempDir
    Path tempDir;
    
    @BeforeEach
    public void setup() throws Exception {
        mockGame = mock(Game.class);
        mockFileHandler = mock(FileHandler.class);
        
        controller = new GameController(mockGame);
        
        // Replace the FileHandler with our mock using reflection
        java.lang.reflect.Field fileHandlerField = GameController.class.getDeclaredField("fileHandler");
        fileHandlerField.setAccessible(true);
        fileHandlerField.set(controller, mockFileHandler);
    }
    
    /**
     * Test the getPlayers method
     */
    @Test
    public void testGetPlayers() {
        List<Player> mockPlayers = new ArrayList<>();
        mockPlayers.add(mock(Player.class));
        mockPlayers.add(mock(Player.class));
        
        when(mockGame.getPlayers()).thenReturn(mockPlayers);
        
        List<Player> result = controller.getPlayers();
        
        assertNotNull(result);
        assertEquals(2, result.size());
        assertSame(mockPlayers, result);
        verify(mockGame).getPlayers();
    }
    
    /**
     * Test loading a game with an exception
     */
    @Test
    public void testLoadGameWithException() {
        String filename = "test_game.json";
        
        // Create a test controller that will actually call our mock FileHandler
        GameController testController = new GameController(mockGame) {
            @Override
            protected String getSavesDirectory() {
                return tempDir.toString();
            }
        };
        
        // Replace the FileHandler with our mock using reflection
        try {
            java.lang.reflect.Field fileHandlerField = GameController.class.getDeclaredField("fileHandler");
            fileHandlerField.setAccessible(true);
            fileHandlerField.set(testController, mockFileHandler);
        } catch (Exception e) {
            fail("Failed to set mock file handler: " + e.getMessage());
        }
        
        // Create a file that "exists"
        File testFile = new File(tempDir.toFile(), filename);
        try {
            testFile.getParentFile().mkdirs();
            testFile.createNewFile();
        } catch (Exception e) {
            fail("Failed to create test file: " + e.getMessage());
        }
        
        // Make the FileHandler throw an exception
        when(mockFileHandler.loadGame(anyString())).thenThrow(new RuntimeException("Test exception"));
        
        boolean result = testController.loadGame(filename);
        
        assertFalse(result, "Loading should fail when an exception occurs");
        verify(mockFileHandler).loadGame(anyString());
        verify(mockGame, never()).restoreFromState(any(GameState.class));
    }
    
    /**
     * Test that saveGame handles exceptions properly
     */
    @Test
    public void testSaveGameWithException() {
        String filename = "test_save.json";
        
        // Make the FileHandler throw an exception
        when(mockFileHandler.saveGame(eq(mockGame), anyString())).thenThrow(new RuntimeException("Test exception"));
        
        boolean result = controller.saveGame(filename);
        
        assertFalse(result, "Save should return false when an exception occurs");
        verify(mockFileHandler).saveGame(eq(mockGame), contains(filename));
    }
    
    /**
     * Test that loadGame correctly handles a null GameState
     */
    @Test
    public void testLoadGameWithNullState() {
        String filename = "test_game.json";
        
        // Create a test controller that will actually call our mock FileHandler
        GameController testController = new GameController(mockGame) {
            @Override
            protected String getSavesDirectory() {
                return tempDir.toString();
            }
        };
        
        // Replace the FileHandler with our mock using reflection
        try {
            java.lang.reflect.Field fileHandlerField = GameController.class.getDeclaredField("fileHandler");
            fileHandlerField.setAccessible(true);
            fileHandlerField.set(testController, mockFileHandler);
        } catch (Exception e) {
            fail("Failed to set mock file handler: " + e.getMessage());
        }
        
        // Create a file that "exists"
        File testFile = new File(tempDir.toFile(), filename);
        try {
            testFile.getParentFile().mkdirs();
            testFile.createNewFile();
        } catch (Exception e) {
            fail("Failed to create test file: " + e.getMessage());
        }
        
        // Make the FileHandler return null
        when(mockFileHandler.loadGame(anyString())).thenReturn(null);
        
        boolean result = testController.loadGame(filename);
        
        assertFalse(result, "Loading should fail when GameState is null");
        verify(mockFileHandler).loadGame(anyString());
        verify(mockGame, never()).restoreFromState(any(GameState.class));
    }
    
    /**
     * Test the getSavesDirectory method
     */
    @Test
    public void testGetSavesDirectory() {
        // Using reflection to call the protected method
        try {
            java.lang.reflect.Method method = GameController.class.getDeclaredMethod("getSavesDirectory");
            method.setAccessible(true);
            String result = (String) method.invoke(controller);
            
            assertEquals(GameConfig.SAVES_DIRECTORY, result);
        } catch (Exception e) {
            fail("Exception while testing getSavesDirectory: " + e.getMessage());
        }
    }
    
    /**
     * Test the ensureFileExtension method with an already complete filename
     */
    @Test
    public void testEnsureFileExtensionWithExistingExtension() {
        // Using reflection to call the private method
        try {
            java.lang.reflect.Method method = GameController.class.getDeclaredMethod("ensureFileExtension", String.class);
            method.setAccessible(true);
            
            String filename = "test_file" + GameConfig.SAVE_FILE_EXTENSION;
            String result = (String) method.invoke(controller, filename);
            
            assertEquals(filename, result, "File extension should not be duplicated");
        } catch (Exception e) {
            fail("Exception while testing ensureFileExtension: " + e.getMessage());
        }
    }
    
    /**
     * Test the getSavedGames method when directory doesn't exist
     */
    @Test
    public void testGetSavedGamesWithNonExistentDirectory() {
        // Create a subclass of GameController that returns a non-existent directory
        GameController testController = new GameController(mockGame) {
            @Override
            protected String getSavesDirectory() {
                return tempDir.resolve("non_existent_dir").toString();
            }
        };
        
        File[] saveFiles = testController.getSavedGames();
        
        assertNotNull(saveFiles);
        assertEquals(0, saveFiles.length);
        
        // Directory should have been created
        File dir = new File(tempDir.toFile(), "non_existent_dir");
        assertTrue(dir.exists());
    }
    
    /**
     * Test the getSavedGames method when listFiles returns null
     */
    @Test
    public void testGetSavedGamesWithNullFiles() {
        // Create a mock directory that returns null for listFiles
        File mockDir = mock(File.class);
        when(mockDir.exists()).thenReturn(true);
        when(mockDir.listFiles(any(java.io.FilenameFilter.class))).thenReturn(null);
        
        // Create a subclass of GameController that returns our mock directory path
        // and create the mock directory
        final String mockDirPath = tempDir.resolve("mock_dir").toString();
        File actualMockDir = new File(mockDirPath);
        actualMockDir.mkdirs();
        
        GameController testController = new GameController(mockGame) {
            @Override
            protected String getSavesDirectory() {
                return mockDirPath;
            }
        };
        
        File[] saveFiles = testController.getSavedGames();
        
        assertNotNull(saveFiles);
        assertEquals(0, saveFiles.length);
    }
} 