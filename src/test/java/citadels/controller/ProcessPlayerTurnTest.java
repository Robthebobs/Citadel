package citadels.controller;

import citadels.Game;
import citadels.player.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Tests for GameController methods related to player turn processing
 */
public class ProcessPlayerTurnTest {
    
    private GameController controller;
    private Game mockGame;
    
    @BeforeEach
    public void setup() {
        mockGame = mock(Game.class);
        controller = new GameController(mockGame);
    }
    
    /**
     * Test processing a player turn that succeeds
     */
    @Test
    public void testProcessPlayerTurnSuccess() {
        when(mockGame.processNextTurn()).thenReturn(true);
        
        boolean result = controller.processPlayerTurn();
        
        assertTrue(result);
        verify(mockGame).processNextTurn();
    }
    
    /**
     * Test processing a player turn that fails
     */
    @Test
    public void testProcessPlayerTurnFailure() {
        when(mockGame.processNextTurn()).thenReturn(false);
        
        boolean result = controller.processPlayerTurn();
        
        assertFalse(result);
        verify(mockGame).processNextTurn();
    }
    
    /**
     * Test that the method delegates to Game correctly
     */
    @Test
    public void testProcessPlayerTurnDelegation() {
        when(mockGame.processNextTurn()).thenReturn(true);
        
        boolean result = controller.processPlayerTurn();
        
        assertTrue(result);
        verify(mockGame).processNextTurn();
    }
} 