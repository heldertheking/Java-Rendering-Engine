import lombok.Getter;
import lombok.Setter;
import polyhedron.*;
import util.ProjectionUtils;
import util.Vector3;

import java.awt.*;
import java.io.File;

@Getter
@Setter
public class App {
    // Constants
    private static final int WINDOW_WIDTH = AppConfigLoader.getInt("app.window.width", 1200);
    private static final int WINDOW_HEIGHT = AppConfigLoader.getInt("app.window.height", 800);
    private static final Color FOREGROUND = Color.decode(AppConfigLoader.getString("app.color.foreground", "#FFAC1C"));
    private static final Color BACKGROUND = Color.decode(AppConfigLoader.getString("app.color.background", "#FFFFFF"));

    // Settings
    private static int FPS = 60;
    private static int POINT_SIZE = 10;

    private static double speed = .5;
    private static boolean showVertices = false;

    // Delta Time constant
    private static final double DT = 1.0 / FPS;

    // Members
    private final Canvas3D canvas;
    private final RenderObjectManager renderObjectManager;

    private App() {
        this.canvas = new Canvas3D("3D canvas window", WINDOW_WIDTH, WINDOW_HEIGHT, BACKGROUND, FOREGROUND);
        this.renderObjectManager = RenderObjectManager.getInstance();
    }

    public void run() {
        canvas.setCurrentColor(FOREGROUND);

        cleanup();

        // Add render Objects
//        renderObjectManager.addRenderObject(
//                new Cube(Cube.generateVertices(Vector3.of(1, 0, 2), .25), Cube.generateFaces())
//        );

        try {
            renderObjectManager.addRenderObject(
                    new STLPolyhedron(
                            new File("C:\\Users\\HOL\\dev\\renderingEngine\\src\\main\\resources\\stl\\bunny.stl"),
                            Vector3.of(0, 0, 1),
                            Vector3.of(11.5, 0, 0),
                            1
                    )
            );
        } catch (Exception e) {
            e.printStackTrace();
        }

        new Thread(() -> {
            double angle = 0;
            while (true) {
                canvas.clear();
                angle += 1 * speed * DT;

                double finalAngle = angle;
                renderObjectManager.getAllRenderObjects().forEach(renderObject -> {

                    renderObject
                            .setRotationY(finalAngle)
//                            .setRotationX(finalAngle * 2)
                            ;

                    draw(renderObject, showVertices);
                });

                // Keep Thread alive at a fixed FPS rate
                try {
                    //noinspection BusyWait - Intelij busy-wait warning fix
                    Thread.sleep((long) (DT * 1000));
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }).start();
    }

    private void cleanup() {
        canvas.clear();
        renderObjectManager.clear();
    }

    private void draw(Polyhedron polyhedron, boolean showVertices) {
//        drawEdges(polyhedron.getEdges());
        drawFaces(polyhedron);
        if (showVertices) {
            drawVertices(polyhedron.getTransformedVertices());
        }
    }

    private void drawVertices(Vector3[] vertices) {
        for (Vector3 vertex : vertices) {
            Vector3 projected = ProjectionUtils.perspective(vertex, WINDOW_WIDTH, WINDOW_HEIGHT);
            Point screenPoint = ProjectionUtils.ndcToScreenCoordinates(projected, WINDOW_WIDTH, WINDOW_HEIGHT);
            canvas.drawPoint(screenPoint, POINT_SIZE);
        }
    }

    private void drawEdges(Vector3[][] edges) {
        for (Vector3[] edge : edges) {
            Point start = ProjectionUtils.projectToScreen(edge[0], WINDOW_WIDTH, WINDOW_HEIGHT);
            Point end = ProjectionUtils.projectToScreen(edge[1], WINDOW_WIDTH, WINDOW_HEIGHT);
            canvas.drawLine(start, end);
        }
    }

    private void drawFaces(Polyhedron polyhedron) {
        Vector3[][] faces = polyhedron.getFaces();
        Vector3[] transformedVertices = polyhedron.getTransformedVertices();

        for (Vector3[] face : faces) {
            Point[] screenPoints = new Point[face.length];
            for (int i = 0; i < face.length; i++) {
                screenPoints[i] = ProjectionUtils.projectToScreen(face[i], WINDOW_WIDTH, WINDOW_HEIGHT);
            }
            canvas.drawFilledFace(screenPoints);
        }
    }


    public static void main(String[] args) {
        new App().run();
    }
}
