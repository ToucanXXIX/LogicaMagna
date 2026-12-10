import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;

/**
 * Main application class
 */
public class LogicaMagna {
    public enum AppState {
        MENU,
        LEVEL_SELECT,
        GAME,
        SETTINGS
    }

    private JFrame gameWindow;
    private final CardLayout cards = new CardLayout();
    private final JPanel views = new JPanel(cards);
    private AppState state = AppState.MENU;

    private final DataManager dataManager;

    private GamePanel gamePanel;

    /**
     * Basic window setup
     */
    private void setupGameWindow() {
        gameWindow = new JFrame("LogicaMagna");
        gameWindow.setSize(1280, 720);
        gameWindow.setLayout(new BorderLayout());
        gameWindow.add(views, BorderLayout.CENTER);

        //Register panels
        views.add(buildMenuPanel(), AppState.MENU.name());
        views.add(buildLevelSelectPanel(), AppState.LEVEL_SELECT.name());
        views.add(buildGamePanel(), AppState.GAME.name());
        views.add(buildSettingsPanel(), AppState.SETTINGS.name());

        gameWindow.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                int choice = JOptionPane.showConfirmDialog(
                        gameWindow,
                        "Are you sure you want to exit?",
                        "Exit?",
                        JOptionPane.YES_NO_OPTION
                        );
                if(choice == JOptionPane.YES_OPTION) {
                    gameWindow.dispose();
                    System.exit(0);
                }
            }
        });
        gameWindow.setVisible(true);
    }

    /**
     * Sets up main menu
     * @return main menu panel
     */
    private JPanel buildMenuPanel() {
        JPanel p = new JPanel(new GridLayout(1, 3));
        p.add(new JPanel());

        JPanel center = new JPanel(new GridBagLayout());
        p.add(center);

        JPanel col = new JPanel(new GridLayout(4, 1, 0, 20));
        center.add(col);

        JLabel title = new JLabel("LogicaMagna", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 48));
        col.add(title);

        JButton play = new JButton("Play");
        play.addActionListener(e -> setState(AppState.LEVEL_SELECT));
        col.add(play);

        JButton settings = new JButton("Settings");
        settings.addActionListener(e -> setState(AppState.SETTINGS));
        col.add(settings);

        JButton exit = new JButton("Exit");
        exit.addActionListener(e -> gameWindow.dispatchEvent(new WindowEvent(gameWindow, WindowEvent.WINDOW_CLOSING)));
        col.add(exit);

        p.add(new JPanel());

        return p;
    }

    /**
     * Sets up level selection panel
     * @return Level selection panel
     */
    private JPanel buildLevelSelectPanel() {
        JPanel p = new JPanel(new BorderLayout());

        Label title = new Label("Select a Level", Label.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 36));
        p.add(title, BorderLayout.NORTH);

        JPanel levelGrid = new JPanel(new GridLayout(0, 7, 20, 20));
        final File[] levels = dataManager.getLevelList();
        for(File level : levels) {
            JButton b = new JButton(DataManager.getLevelName(level));
            b.addActionListener(e -> {
                gamePanel.loadLevel(DataManager.loadLevel(level));
                setState(AppState.GAME);
            });
            levelGrid.add(b);
        }

        final int cols = 7;
        final int rows = Math.max(1, (levels.length + cols - 1) / cols);
        final int buttonWidth = 120, buttonHeight = 80, gap = 20;
        final Dimension dimension = new Dimension(
                cols * buttonWidth + (cols - 1) * gap,
                rows * buttonHeight + (rows - 1) * gap
        );
        levelGrid.setPreferredSize(dimension);

        JPanel center = new JPanel(new GridBagLayout());
        center.add(levelGrid);
        p.add(center, BorderLayout.CENTER);

        JButton back = new JButton("Back");
        back.addActionListener(e -> setState(AppState.MENU));
        JPanel south = new JPanel(new FlowLayout(FlowLayout.LEFT));
        south.add(back);
        p.add(south, BorderLayout.SOUTH);

        // TODO(): implement
        return p;
    }

    /**
     * Sets up game panel
     * @return game panel
     */
    private JPanel buildGamePanel() {
        gamePanel = new GamePanel(() -> setState(AppState.LEVEL_SELECT));
        return gamePanel;
    }

    /**
     * Sets up settings panel
     * @return settings panel
     */
    private JPanel buildSettingsPanel() {
        JPanel p = new JPanel();
        // TODO(): implement
        return p;
    }

    /**
     * Sets current app state, changing currently shown panel
     * @param newState state and panel to switch to
     */
    public void setState(AppState newState) {
        state = newState;
        cards.show(views, state.name());
    }

    public LogicaMagna() {
        dataManager = new DataManager(new File("./data"));
        setupGameWindow();
    }
}
