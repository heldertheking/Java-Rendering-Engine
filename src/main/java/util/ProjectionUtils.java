package util;

import java.awt.*;

public class ProjectionUtils {
    public static Vector3 perspective(Vector3 v, int width, int height) {
        double aspect = (double) width / height;
        double x = v.x() / v.z();
        double y = v.y() / v.z();
        if (aspect > 1) {
            x /= aspect;
        } else {
            y *= aspect;
        }
        return new Vector3(x, y, 0);
    }

    public static Point ndcToScreenCoordinates(Vector3 v, int width, int height) {
        int x = (int) ((v.x() + 1) / 2 * width);
        int y = (int) ((1 - (v.y() + 1) / 2) * height);
        return new Point(x, y);
    }

    public static Point projectToScreen(Vector3 v, int width, int height) {
        Vector3 projected = perspective(v, width, height);
        return ndcToScreenCoordinates(projected, width, height);
    }
}

