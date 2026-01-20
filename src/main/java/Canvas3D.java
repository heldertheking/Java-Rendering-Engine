import lombok.Getter;
import lombok.Setter;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

/**
 * Canvas3D provides a simple drawing surface for 2D graphics, optimized for lines and points.
 * It supports drawing, erasing, color management and is extensible for 3D projection logic.
 */
@Getter
@Setter
public class Canvas3D extends JPanel {
    // Constants
    private final JFrame frame;
    private final java.util.List<DrawableShape> shapes = new ArrayList<>();

    private Color currentColor = Color.BLACK;

    public Canvas3D(String title, int width, int height, Color BACKGROUND, Color FOREGROUND) {
        frame = new JFrame(title);
        init(width, height, BACKGROUND, FOREGROUND);
    }

    private void init(int width, int height, Color BACKGROUND, Color FOREGROUND) {
        setBackground(BACKGROUND);
        setPreferredSize(new Dimension(width, height));
        setDoubleBuffered(true);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setContentPane(this);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);

        this.setCurrentColor(FOREGROUND);
    }

    /**
     * Draws a line between the given coordinates.
     *
     * @param start The start point of the line.
     * @param end   The end point of the line.
     */
    public void drawLine(Point start, Point end) {
        synchronized (shapes) {
            shapes.add(new DrawableShape(
                    DrawableShape.Type.LINE,
                    start.x,
                    start.y,
                    end.x,
                    end.y,
                    currentColor
            ));
        }
        repaint();
    }

    /**
     * Draws a single point at the given coordinates.
     *
     * @param point The point to draw.
     */
    public void drawPoint(Point point) {
        synchronized (shapes) {
            shapes.add(new DrawableShape(DrawableShape.Type.POINT, point.x, point.y, point.x, point.y, currentColor));
        }
        repaint();
    }

    /**
     * Draws a point with a given size.
     *
     * @param point The point to draw.
     * @param size  The size of the point.
     */
    public void drawPoint(Point point, int size) {
        for (int dx = 0; dx < size; dx++) {
            for (int dy = 0; dy < size; dy++) {
                drawPoint(
                        new Point(point.x - size / 2 + dx, point.y - size / 2 + dy)
                );
            }
        }
    }

    /**
     * Draws a filled polygon (face) with the given vertices.
     *
     * @param vertices Array of Point objects representing the vertices of the face.
     */
    public void drawFilledFace(Point[] vertices) {
        synchronized (shapes) {
            shapes.add(new DrawableShape(
                    DrawableShape.Type.FILLED_FACE,
                    0, 0, 0, 0,
                    currentColor,
                    vertices
            ));
        }
        repaint();
    }

    /**
     * Clears all shapes from the canvas.
     */
    public void clear() {
        synchronized (shapes) {
            shapes.clear();
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        synchronized (shapes) {
            for (DrawableShape ds : shapes) {
                g2.setColor(ds.color);
                if (ds.type == DrawableShape.Type.LINE) {
                    g2.drawLine(ds.x1, ds.y1, ds.x2, ds.y2);
                } else if (ds.type == DrawableShape.Type.POINT) {
                    g2.fillRect(ds.x1, ds.y1, 2, 2);
                } else if (ds.type == DrawableShape.Type.FILLED_FACE) {
                    int[] xPoints = new int[ds.vertices.length];
                    int[] yPoints = new int[ds.vertices.length];
                    for (int i = 0; i < ds.vertices.length; i++) {
                        xPoints[i] = ds.vertices[i].x;
                        yPoints[i] = ds.vertices[i].y;
                    }
                    g2.fillPolygon(xPoints, yPoints, ds.vertices.length);
                }
            }
        }
    }

    public record DrawableShape(Type type, int x1, int y1, int x2, int y2, Color color, Point[] vertices) {
        public enum Type {LINE, POINT, FILLED_FACE}

        public DrawableShape(Type type, int x1, int y1, int x2, int y2, Color color) {
            this(type, x1, y1, x2, y2, color, null);
        }
    }
}
