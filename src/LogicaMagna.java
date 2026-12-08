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

    private Frame gameWindow;
    private final CardLayout cards = new CardLayout();
    private final Panel views = new Panel(cards);
    private AppState state = AppState.MENU;

    private final DataManager dataManager;

    /**
     * Basic window setup
     */
    private void setupGameWindow() {
        gameWindow = new Frame("LogicaMagna");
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
                Dialog dialog = new Dialog(gameWindow, "Exit?", true);
                dialog.setLayout(new FlowLayout());
                dialog.add(new Label("Are you sure you want to exit?"));
                Button yes = new Button("Yes");
                Button no = new Button("No");
                dialog.add(yes);
                dialog.add(no);
                yes.addActionListener(event -> {
                    dialog.dispose();
                    gameWindow.dispose();
                    System.exit(0);
                });
                no.addActionListener(event -> {
                    dialog.dispose();
                });

                dialog.pack();
                dialog.setLocationRelativeTo(gameWindow);
                dialog.setVisible(true);
            }
        });
        gameWindow.setVisible(true);
    }

    private Panel buildMenuPanel() {
        Panel p = new Panel(new GridLayout(1, 3));
        p.add(new Panel());

        Panel center = new Panel(new GridBagLayout());
        p.add(center);

        Panel col = new Panel(new GridLayout(4, 1, 0, 20));
        center.add(col);

        Label title = new Label("LogicaMagna", Label.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 48));
        col.add(title);

        Button play = new Button("Play");
        play.addActionListener(e -> setState(AppState.LEVEL_SELECT));
        col.add(play);

        Button settings = new Button("Settings");
        settings.addActionListener(e -> setState(AppState.SETTINGS));
        col.add(settings);

        Button exit = new Button("Exit");
        exit.addActionListener(e -> gameWindow.dispatchEvent(new WindowEvent(gameWindow, WindowEvent.WINDOW_CLOSING)));
        col.add(exit);

        p.add(new Panel());

        return p;
    }

    private Panel buildLevelSelectPanel() {
        Panel p = new Panel(new BorderLayout());

        Label title = new Label("Select a Level", Label.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 36));
        p.add(title, BorderLayout.NORTH);

        Panel levelGrid = new Panel(new GridLayout(0, 7, 20, 20));
        int idx = 0;
        final File[] levels = dataManager.getLevelList();
        for(File level : levels) {
            idx++;
            Button b = new Button(String.valueOf(idx));
            b.addActionListener(e -> {
                //TODO(): Set what level to load and switch to game panel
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

        Panel center = new Panel(new GridBagLayout());
        center.add(levelGrid);
        p.add(center, BorderLayout.CENTER);

        Button back = new Button("Back");
        back.addActionListener(e -> setState(AppState.MENU));
        Panel south = new Panel(new FlowLayout(FlowLayout.LEFT));
        south.add(back);
        p.add(south, BorderLayout.SOUTH);

        // TODO(): implement
        return p;
    }

    private Panel buildGamePanel() {
        Panel p = new Panel();
        // TODO(): implement
        return p;
    }

    private Panel buildSettingsPanel() {
        Panel p = new Panel();
        // TODO(): implement
        return p;
    }

    public void setState(AppState newState) {
        state = newState;
        cards.show(views, state.name());
    }

    public LogicaMagna() {
        dataManager = new DataManager(new File("./data"));
        setupGameWindow();
    }
}
