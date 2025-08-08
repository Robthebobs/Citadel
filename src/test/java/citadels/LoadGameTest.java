package citadels;

import citadels.util.FileHandler;

public class LoadGameTest {
    public static void main(String[] args) {
        try {
            System.out.println("Attempting to load game3.json...");
            FileHandler handler = new FileHandler();
            GameState state = handler.loadGame("game3.json");
            System.out.println("Game loaded successfully!");
            System.out.println("Game state: " + state.getCurrentRound() + " rounds played");
            System.out.println("Number of players: " + state.getPlayers().size());
        } catch (Exception e) {
            System.err.println("Failed to load game: " + e.getMessage());
            e.printStackTrace();
        }
    }
} 