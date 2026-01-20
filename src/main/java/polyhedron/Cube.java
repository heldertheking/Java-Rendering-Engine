package polyhedron;

import util.Vector3;

public class Cube extends Polyhedron {
    public Cube(Vector3[] vertices, int[] faces) {
        super(vertices, faces);
    }

    public static Vector3[] generateVertices(Vector3 position, double size) {
        return new Vector3[]{
                new Vector3(-size, -size, -size).add(position),
                new Vector3(size, -size, -size).add(position),
                new Vector3(size, size, -size).add(position),
                new Vector3(-size, size, -size).add(position),

                new Vector3(-size, -size, size).add(position),
                new Vector3(size, -size, size).add(position),
                new Vector3(size, size, size).add(position),
                new Vector3(-size, size, size).add(position),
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
