import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

public class GameBoard extends JPanel {
    private final int CELL = 48;
    public record PlacedGate(GateType type, int x, int y) {
        boolean covers(int cx, int cy) {
            return cx >= x && cx < x + type.width && cy >= y && cy < y + type.height;
        }
    }

    private Level currentLevel;
    private GateType selectedGate = GateType.AND;
    private final List<PlacedGate> placedGates = new ArrayList<>();
    private Point hover = null;

    public GameBoard() {
        MouseAdapter mouse = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                hover = toCell(e);
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hover = null;
            }

            @Override
            public void mousePressed(MouseEvent e) {
                if(currentLevel == null) return; //shouldn't get into this state really
                Point c = toCell(e);
                if(SwingUtilities.isLeftMouseButton(e) && canPlace(selectedGate, c.x, c.y)) {
                    placedGates.add(new PlacedGate(selectedGate, c.x, c.y));
                } else if(SwingUtilities.isRightMouseButton(e)) {
                    placedGates.removeIf(g -> g.covers(c.x, c.y));
                }
                repaint();
            }
        };
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
    }

    /**
     * Loads level and clears board
     * @param level Level to load
     */
    public void setCurrentLevel(Level level) {
        currentLevel = level;
        placedGates.clear();
        repaint();
    }

    /**
     * Sets active gate type
     * @param gate gate type to set as selected
     */
    public void setSelectedGate(GateType gate) {
        selectedGate = gate;
        repaint();
    }

    private int originX() {
        return (getWidth() - currentLevel.cols * CELL) / 2;
    }

    private int originY() {
        return (getHeight() - currentLevel.rows * CELL) / 2;
    }

    /**
     * Converts mouse position to a grid-aligned one
     * @param e Mouse event from which to extract coordinates
     * @return Grid-aligned position
     */
    private Point toCell(MouseEvent e) {
        if (currentLevel == null) return new Point(-1, -1);
        return new Point(
                Math.floorDiv(e.getX() - originX(), CELL),
                Math.floorDiv(e.getY() - originY(), CELL)
        );
    }

    /**
     * Checks whether the point is inside the grid.
     * @param c Point to check
     * @return Result
     */
    private boolean inGrid(Point c ) {
        return c.x >= 0 && c.y >= 0 && c.x < currentLevel.cols && c.y < currentLevel.rows;
    }

    /**
     * Checks wether a gate can be placed, without collisions
     * @param gate Gate type to test
     * @param x Upper left coordiante
     * @param y Upper left coordiante
     * @return Check result
     */
    private boolean canPlace(GateType gate, int x, int y) {
        for(PlacedGate placedGate : placedGates) {
            boolean overlap = x < placedGate.x() + placedGate.type().width  && placedGate.x() < x + gate.width
                           && y < placedGate.y() + placedGate.type().height && placedGate.y() < y + gate.height;
            if(overlap) return false;
        }
        return true;
    }


    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        if(currentLevel == null) return;

        Graphics2D graphics2D = (Graphics2D)graphics.create();
        graphics2D.translate(originX(), originY());
        graphics2D.setColor(Color.DARK_GRAY);
        //Draw grid
        for(int column = 0; column <= currentLevel.cols; column++) {
            graphics2D.drawLine(column * CELL, 0, column * CELL, currentLevel.rows * CELL);
        }
        for(int row = 0; row <= currentLevel.rows; row++) {
            graphics2D.drawLine(0, row * CELL, currentLevel.cols * CELL, row * CELL);
        }

        //Gates
        for(PlacedGate gate : placedGates) {
            //TODO(): draw gates :)
        }

        graphics2D.dispose();
    }
}
