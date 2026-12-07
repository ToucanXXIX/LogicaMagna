import java.io.File;
import java.util.Arrays;
import java.util.stream.Collectors;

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
}
