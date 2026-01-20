package polyhedron;

import util.Vector3;

public abstract class Polyhedron {
    public final Vector3[] vertices;
    public final int[] faces;
    public Vector3 rotation;
    public Vector3 offset;

    public Polyhedron(Vector3[] vertices, int[] faces) {
        this.vertices = vertices;
        this.faces = faces;
        this.rotation = new Vector3(0, 0, 0);
        this.offset = new Vector3(0, 0, 0);
    }

    // Handle Rotation Setters

    /**
     * Sets the rotation angle around the X-axis.
     *
     * @param angle The rotation angle in degrees.
     * @return The updated rotation vector.
     */
    public Polyhedron setRotationX(double angle) {
        this.rotation = new Vector3(angle, this.rotation.y(), this.rotation.z());
        return this;
    }

    /**
     * Sets the rotation angle around the Y-axis.
     *
     * @param angle The rotation angle in degrees.
     * @return The updated rotation vector.
     */
    public Polyhedron setRotationY(double angle) {
        rotation = new Vector3(this.rotation.x(), angle, this.rotation.z());
        return this;
    }

    /**
     * Sets the rotation angle around the Z-axis.
     *
     * @param angle The rotation angle in degrees.
     * @return The updated rotation vector.
     */
    public Polyhedron setRotationZ(double angle) {
        this.rotation = new Vector3(this.rotation.x(), this.rotation.y(), angle);
        return this;
    }

    /**
     * Sets the rotation vector.
     *
     * @param rotation The new rotation vector.
     * @return The updated rotation vector.
     */
    public Polyhedron setRotation(Vector3 rotation) {
        this.rotation = rotation;
        return this;
    }

    // Handle Offset Setters

    /**
     * Sets the offset along the X-axis.
     *
     * @param dx The offset value.
     * @return The updated offset vector.
     */
    public Polyhedron setOffsetX(double dx) {
        this.offset = new Vector3(dx, this.offset.y(), this.offset.z());
        return this;
    }

    /**
     * Sets the offset along the Y-axis.
     *
     * @param dy The offset value.
     * @return The updated offset vector.
     */
    public Polyhedron setOffsetY(double dy) {
        this.offset = new Vector3(this.offset.x(), dy, this.offset.z());
        return this;
    }

    /**
     * Sets the offset along the Z-axis.
     *
     * @param dz The offset value.
     * @return The updated offset vector.
     */
    public Polyhedron setOffsetZ(double dz) {
        this.offset = new Vector3(this.offset.x(), this.offset.y(), dz);
        return this;
    }

    /**
     * Sets the offset vector.
     *
     * @param offset The new offset vector.
     * @return The updated offset vector.
     */
    public Polyhedron setOffset(Vector3 offset) {
        this.offset = offset;
        return this;
    }

    protected Vector3 calculateCenter() {
        Vector3 center = new Vector3(0, 0, 0);
        for (Vector3 v : vertices) {
            center = new Vector3(center.x() + v.x(), center.y() + v.y(), center.z() + v.z());
        }
        return new Vector3(center.x() / vertices.length, center.y() / vertices.length, center.z() / vertices.length);
    }

    public Vector3[] getTransformedVertices() {
        Vector3[] transformed = new Vector3[vertices.length];
        Vector3 center = calculateCenter();

        double cosX = Math.cos(rotation.x());
        double sinX = Math.sin(rotation.x());
        double cosY = Math.cos(rotation.y());
        double sinY = Math.sin(rotation.y());
        double cosZ = Math.cos(rotation.z());
        double sinZ = Math.sin(rotation.z());

        for (int i = 0; i < vertices.length; i++) {
            Vector3 vertex = vertices[i];
            double x = vertex.x() - center.x();
            double y = vertex.y() - center.y();
            double z = vertex.z() - center.z();

            double y1 = y * cosX - z * sinX;
            double z1 = y * sinX + z * cosX;
            double z2 = z1 * cosY - x * sinY;
            double x2 = z1 * sinY + x * cosY;
            double x3 = x2 * cosZ - y1 * sinZ;
            double y3 = x2 * sinZ + y1 * cosZ;

            transformed[i] = new Vector3(
                    x3 + center.x() + offset.x(),
                    y3 + center.y() + offset.y(),
                    z2 + center.z() + offset.z()
            );
        }
        return transformed;
    }

    public Vector3[][] getEdges() {
        Vector3[] transformedVertices = getTransformedVertices();
        java.util.Set<String> seen = new java.util.HashSet<>();
        java.util.List<Vector3[]> edges = new java.util.ArrayList<>();

        for (int f = 0; f < faces.length; f += 3) {
            for (int i = 0; i < 3; i++) {
                int a = faces[f + i];
                int b = faces[f + (i + 1) % 3];

                int min = Math.min(a, b);
                int max = Math.max(a, b);
                String key = min + "," + max;

                if (seen.add(key)) {
                    edges.add(new Vector3[]{transformedVertices[a], transformedVertices[b]});
                }
            }
        }
        return edges.toArray(new Vector3[0][0]);
    }

    public Vector3[][] getFaces() {
        Vector3[] transformedVertices = getTransformedVertices();
        java.util.List<Vector3[]> faceList = new java.util.ArrayList<>();

        for (int f = 0; f < faces.length; f += 3) {
            Vector3[] face = new Vector3[3];
            face[0] = transformedVertices[faces[f]];
            face[1] = transformedVertices[faces[f + 1]];
            face[2] = transformedVertices[faces[f + 2]];
            faceList.add(face);
        }
        return faceList.toArray(new Vector3[0][0]);
    }
}
