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

    void setDataPath(File path) {
        dataPath = path;
    }

    File getDataPath() {
        return dataPath;
    }

    File[] getLevelList() {
        File[] levels = new File(dataPath.getPath() + "/levels").listFiles();
        return Arrays.stream(levels).filter(file -> file.canRead() /* TODO(): check if level file is valid */).toArray(File[]::new);
    }

    public static String getLevelName(File path) {
        try (Reader reader = new FileReader(path)) {
            Level level = new Gson().fromJson(reader, Level.class);
            return level.name;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
