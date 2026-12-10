import java.io.File;
import java.io.Reader;
import java.io.FileReader;
import java.io.IOException;
import java.util.Arrays;
import com.google.gson.Gson;

public class DataManager {
    private File dataPath;

    public DataManager() {
        dataPath = new File("./data");
    }

    public DataManager(File path) {
        dataPath = path;
    }

    /**
     * Set path for data folder
     * @param path path
     */
    void setDataPath(File path) {
        dataPath = path;
    }

    /**
     * Get path to data folder
     * @return Path
     */
    File getDataPath() {
        return dataPath;
    }

    /**
     * Lists all levels found in the level directory
     * @return List of levels available in level directory
     */
    File[] getLevelList() {
        File[] levels = new File(dataPath.getPath() + "/levels").listFiles();
        return Arrays.stream(levels).filter(file -> file.canRead() /* TODO(): check if level file is valid */).toArray(File[]::new);
    }

    /**
     * Loads level from JSON
     * @param path Level to load
     * @return loaded level
     */
    public static Level loadLevel(File path) {
        try (Reader reader = new FileReader(path)) {
            return new Gson().fromJson(reader, Level.class);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Retrieve level name from JSON
     * @param path Level for which to load name
     * @return Name
     */
    public static String getLevelName(File path) {
        try (Reader reader = new FileReader(path)) {
            Level level = new Gson().fromJson(reader, Level.class);
            return level.name;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
