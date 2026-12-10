import java.util.ArrayList;
import java.util.List;

/**
 * Class structure matches expeced JSON level structure
 */
public class Level {
    public String name;
    public int cols = 24;
    public int rows = 10;
    public List<Port> inputs = new ArrayList<>();
    public List<Port> outputs = new ArrayList<>();

    public static class Port {
        public String label = "";
        public int row;
    }
}
