package polyhedron;

import util.Vector3;

public class Cuboid extends Polyhedron {
    public Cuboid(Vector3[] vertices, int[] faces) {
        super(vertices, faces);
    }

    public static Vector3[] generateVertices(Vector3 position, double width, double height, double depth) {
        double w = width / 2.0, h = height / 2.0, d = depth / 2.0;
        return new Vector3[]{
                new Vector3(position.x() - w, position.y() - h, position.z() - d),
                new Vector3(position.x() + w, position.y() - h, position.z() - d),
                new Vector3(position.x() + w, position.y() + h, position.z() - d),
                new Vector3(position.x() - w, position.y() + h, position.z() - d),
                new Vector3(position.x() - w, position.y() - h, position.z() + d),
                new Vector3(position.x() + w, position.y() - h, position.z() + d),
                new Vector3(position.x() + w, position.y() + h, position.z() + d),
                new Vector3(position.x() - w, position.y() + h, position.z() + d)
        };
    }

    public static int[] generateFaces() {
        return new int[]{
                0, 1, 2, 2, 3, 0,  // front
                4, 6, 5, 4, 7, 6,  // back
                0, 4, 5, 0, 5, 1,  // bottom
                2, 6, 7, 2, 7, 3,  // top
                0, 3, 7, 0, 7, 4,  // left
                1, 5, 6, 1, 6, 2   // right
        };
    }
}
