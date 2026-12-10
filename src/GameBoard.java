import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

public class GameBoard extends JPanel {
    /** Cell pixel size*/
    private final int CELL = 32;

    public record PlacedGate(GateType type, int x, int y) {
        boolean covers(int cx, int cy) {
            return cx >= x && cx < x + type.width && cy >= y && cy < y + type.height;
        }
    }

    private Level currentLevel;
    private GateType selectedGate = GateType.AND;
    private final List<PlacedGate> placedGates = new ArrayList<>();
    private Point hover = null;

    /**
     * Constructor
     */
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

        drawPorts(graphics2D, currentLevel.inputs, 0);
        drawPorts(graphics2D, currentLevel.outputs, currentLevel.cols - 1);

        //Gates
        for(PlacedGate gate : placedGates) {
            drawGate(graphics2D, gate.type(), gate.x(), gate.y(), 1.0f);
        }

        graphics2D.dispose();
    }

    private void drawGate(Graphics2D graphics2D, GateType gate, int x, int y, float alpha) {
        Composite old = graphics2D.getComposite();
        graphics2D.setComposite(AlphaComposite.SrcOver.derive(alpha));

        final int px = x * CELL + 4;
        final int py = y * CELL + 4;
        final int pw = gate.width  * CELL - 8;
        final int ph = gate.height * CELL - 8;

        graphics2D.setColor(Color.BLACK);
        graphics2D.fillRoundRect(px, py, pw, ph, 16, 16);

        graphics2D.setFont(getFont().deriveFont(Font.BOLD, 14f));
        FontMetrics fontMetrics = graphics2D.getFontMetrics();
        graphics2D.setColor(Color.WHITE);
        final int textPosX = px + (pw - fontMetrics.stringWidth(gate.name())) / 2;
        final int textPosY = py + ph / 2 + fontMetrics.getAscent() / 2 - 2;
        graphics2D.drawString(gate.name(), textPosX, textPosY);

        graphics2D.setColor(Color.RED);
        for(final int[] pin : gate.inPins) {
            final int pinX = (x + pin[0]) * CELL - 5;
            final int pinY = (y + pin[1]) * CELL + CELL / 2 - 5;
            graphics2D.fillOval(pinX, pinY, 10, 10);
        }
        for(final int[] pin : gate.outPins) {
            final int pinX = (x + pin[0] + 1) * CELL - 5;
            final int pinY = (y + pin[1]) * CELL + CELL / 2 - 5;
            graphics2D.fillOval(pinX, pinY, 10, 10);
        }

        graphics2D.setComposite(old);
    }

    private void drawPorts(Graphics2D graphics2D, List<Level.Port> ports, int col) {
        graphics2D.setFont(getFont().deriveFont(Font.BOLD, 14f));
        FontMetrics fontMetrics = graphics2D.getFontMetrics();
        for(Level.Port port : ports) {
            final int cx = col * CELL + CELL / 2;
            final int cy = port.row * CELL + CELL / 2;
            graphics2D.setColor(Color.RED);
            graphics2D.fillOval(cx - 16, cy - 16, 32, 32);
            graphics2D.setColor(Color.BLACK);
            graphics2D.drawString(port.label, cx - fontMetrics.stringWidth(port.label), cy + fontMetrics.getAscent() / 2 - 1);
        }
    }
}
