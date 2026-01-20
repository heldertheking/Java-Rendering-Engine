package polyhedron;

import util.Vector3;

public class Sphere extends Polyhedron {
    public Sphere(Vector3[] vertices, int[] faces) {
        super(vertices, faces);
    }

    public static Vector3[] generateVertices(Vector3 center, double radius, int stacks, int sectors) {
        Vector3[] vertices = new Vector3[(stacks + 1) * (sectors + 1)];
        int vertexIndex = 0;

        for (int stackLevel = 0; stackLevel <= stacks; stackLevel++) {
            double latitudeAngle = Math.PI / 2 - stackLevel * Math.PI / stacks;

            double ringRadius = radius * Math.cos(latitudeAngle);  // radius of horizontal circle at this height
            double yPosition = radius * Math.sin(latitudeAngle);   // vertical position (height)

            for (int sectorStep = 0; sectorStep <= sectors; sectorStep++) {
                double longitudeAngle = sectorStep * 2 * Math.PI / sectors;

                double xPosition = ringRadius * Math.cos(longitudeAngle);
                double zPosition = ringRadius * Math.sin(longitudeAngle);

                vertices[vertexIndex++] = new Vector3(
                        center.x() + xPosition,
                        center.y() + yPosition,
                        center.z() + zPosition
                );
            }
        }

        return vertices;
    }

    public static int[] generateFaces(int stacks, int sectors) {
        // Each quad (stack-sector cell) = 2 triangles = 6 indices
        int totalIndices = stacks * sectors * 6;
        int[] indices = new int[totalIndices];

        int indexPosition = 0;

        // Loop through each horizontal band between adjacent stack levels
        for (int stackLevel = 0; stackLevel < stacks; stackLevel++) {
            int currentRingStart = stackLevel * (sectors + 1);

            int nextRingStart = currentRingStart + sectors + 1;

            for (int sectorStep = 0; sectorStep < sectors; sectorStep++) {

                int topLeft = currentRingStart + sectorStep;
                int bottomLeft = nextRingStart + sectorStep;
                int topRight = topLeft + 1;
                int bottomRight = bottomLeft + 1;

                indices[indexPosition++] = topLeft;
                indices[indexPosition++] = bottomLeft;
                indices[indexPosition++] = topRight;

                indices[indexPosition++] = topRight;
                indices[indexPosition++] = bottomLeft;
                indices[indexPosition++] = bottomRight;
            }
        }

        return indices;
    }
}
