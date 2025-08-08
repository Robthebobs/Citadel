package citadels.util;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.UUID;

/**
 * Utility class for test helpers
 */
public class TestUtils {
    
    /**
     * Creates a temporary directory for tests
     * @return The path to the temporary directory
     * @throws IOException If an IO error occurs
     */
    public static Path createTempDirectory() throws IOException {
        return Files.createTempDirectory("citadels-test");
    }
    
    /**
     * Recursively deletes a directory and all its contents
     * @param directory The directory to delete
     * @throws IOException If an IO error occurs
     */
    public static void deleteDirectory(File directory) throws IOException {
        if (directory.exists()) {
            Files.walk(directory.toPath())
                .sorted(Comparator.reverseOrder())
                .map(Path::toFile)
                .forEach(File::delete);
        }
    }
    
    /**
     * Create a directory if it doesn't exist
     * @param directory The directory to create
     * @throws IOException If an IO error occurs
     */
    public static void createDirectoryIfNotExists(File directory) throws IOException {
        if (!directory.exists()) {
            Files.createDirectories(directory.toPath());
        }
    }
    
    /**
     * Creates a temporary directory for test saves.
     * @param tempDir The JUnit temp directory
     * @return The path to the temporary directory
     */
    public static String createTempSaveDir(Path tempDir) {
        String uniqueDirName = "test_saves_" + UUID.randomUUID().toString().substring(0, 8);
        File saveDir = new File(tempDir.toFile(), uniqueDirName);
        saveDir.mkdirs();
        return saveDir.getAbsolutePath();
    }
} 