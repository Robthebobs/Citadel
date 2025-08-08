package citadels.config;

/**
 * Contains configuration settings for the Citadels game.
 */
public class GameConfig {
    // Game constants
    public static final int MIN_PLAYERS = 4;
    public static final int MAX_PLAYERS = 7;
    public static final int DISTRICTS_FOR_COMPLETION = 8;
    public static final int DISTRICTS_FOR_COMPLETION_WITH_BELL_TOWER = 7;
    
    // Scoring constants
    public static final int POINTS_FOR_ALL_COLORS = 3;
    public static final int POINTS_FOR_FIRST_COMPLETION = 4;
    public static final int POINTS_FOR_COMPLETION = 2;
    
    // Character ranks
    public static final int ASSASSIN_RANK = 1;
    public static final int THIEF_RANK = 2;
    public static final int MAGICIAN_RANK = 3;
    public static final int KING_RANK = 4;
    public static final int BISHOP_RANK = 5;
    public static final int MERCHANT_RANK = 6;
    public static final int ARCHITECT_RANK = 7;
    public static final int WARLORD_RANK = 8;
    
    // Directories
    public static final String SAVES_DIRECTORY = "saves";
    
    // File extensions
    public static final String SAVE_FILE_EXTENSION = ".json";
    
    private GameConfig() {
        // Private constructor to prevent instantiation
    }
} 