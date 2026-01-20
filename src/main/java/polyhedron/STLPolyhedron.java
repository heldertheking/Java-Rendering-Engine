package polyhedron;

import util.Vector3;

import java.io.*;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class STLPolyhedron extends Polyhedron {

    public STLPolyhedron(File file, Vector3 startPos, Vector3 startRot, double targetSize) throws IOException {
        // We pass the parsed data to the super constructor
        super(loadAndScaleSTL(file, targetSize).vertices, loadAndScaleSTL(file, targetSize).faces);

        // Set the initial transformation state
        this.offset = startPos;
        this.rotation = startRot;
    }

    private static class MeshData {
        Vector3[] vertices;
        int[] faces;

        MeshData(Vector3[] v, int[] f) {
            this.vertices = v;
            this.faces = f;
        }
    }

    private static MeshData loadAndScaleSTL(File file, double targetSize) throws IOException {
        List<Vector3> uniqueVertices = new ArrayList<>();
        Map<Vector3, Integer> vertexToIndexMap = new HashMap<>();
        List<Integer> faceIndices = new ArrayList<>();

        try (DataInputStream ds = new DataInputStream(new BufferedInputStream(new FileInputStream(file)))) {
            ds.skipBytes(80);
            byte[] countBytes = new byte[4];
            ds.readFully(countBytes);
            int numTriangles = ByteBuffer.wrap(countBytes).order(ByteOrder.LITTLE_ENDIAN).getInt();

            for (int i = 0; i < numTriangles; i++) {
                ds.skipBytes(12); // Normal
                for (int v = 0; v < 3; v++) {
                    Vector3 vertex = readVector3(ds);
                    if (!vertexToIndexMap.containsKey(vertex)) {
                        vertexToIndexMap.put(vertex, uniqueVertices.size());
                        uniqueVertices.add(vertex);
                    }
                    faceIndices.add(vertexToIndexMap.get(vertex));
                }
                ds.skipBytes(2);
            }
        }

        Vector3[] vArray = uniqueVertices.toArray(new Vector3[0]);
        int[] fArray = faceIndices.stream().mapToInt(i -> i).toArray();

        // --- AUTOMATIC RESIZING LOGIC ---
        rescaleModel(vArray, targetSize);

        return new MeshData(vArray, fArray);
    }

    private static void rescaleModel(Vector3[] vertices, double targetSize) {
        if (vertices.length == 0) return;

        // 1. Find the current bounds of the model
        double minX = Double.MAX_VALUE, maxX = -Double.MAX_VALUE;
        double minY = Double.MAX_VALUE, maxY = -Double.MAX_VALUE;
        double minZ = Double.MAX_VALUE, maxZ = -Double.MAX_VALUE;

        for (Vector3 v : vertices) {
            minX = Math.min(minX, v.x());
            maxX = Math.max(maxX, v.x());
            minY = Math.min(minY, v.y());
            maxY = Math.max(maxY, v.y());
            minZ = Math.min(minZ, v.z());
            maxZ = Math.max(maxZ, v.z());
        }

        // 2. Calculate current max dimension (to keep aspect ratio)
        double currentWidth = maxX - minX;
        double currentHeight = maxY - minY;
        double currentDepth = maxZ - minZ;
        double maxDim = Math.max(currentWidth, Math.max(currentHeight, currentDepth));

        // 3. Calculate scale factor
        double scaleFactor = targetSize / maxDim;

        // 4. Center the model at (0,0,0) and scale it
        double midX = (minX + maxX) / 2;
        double midY = (minY + maxY) / 2;
        double midZ = (minZ + maxZ) / 2;

        for (int i = 0; i < vertices.length; i++) {
            vertices[i] = new Vector3(
                    (vertices[i].x() - midX) * scaleFactor,
                    (vertices[i].y() - midY) * scaleFactor,
                    (vertices[i].z() - midZ) * scaleFactor
            );
        }
    }

    private static Vector3 readVector3(DataInputStream ds) throws IOException {
        byte[] data = new byte[12];
        ds.readFully(data);
        FloatBuffer fb = ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN).asFloatBuffer();
        return new Vector3(fb.get(), fb.get(), fb.get());
    }
}