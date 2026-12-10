import javax.swing.*;
import java.awt.*;

public class GamePanel extends JPanel {
    private final GameBoard gameBoard = new GameBoard();
    private final JPanel palette = new JPanel(new FlowLayout(FlowLayout.LEFT));
    private final JButton back = new JButton("back");

    /**
     * Constructor
     * @param backCallback callback to run when back button is pressed
     */
    public GamePanel(Runnable backCallback) {
        super(new BorderLayout());
        back.addActionListener(e -> backCallback.run());
        add(palette, BorderLayout.NORTH);
        add(gameBoard, BorderLayout.CENTER);
    }

    /**
     * Loads level
     * @param level level to load
     */
    public void loadLevel(Level level) {
        gameBoard.setCurrentLevel(level);
        palette.removeAll();
        palette.add(back);

        //TODO(): add gate selection

        palette.revalidate();
        palette.repaint();
    }
}
