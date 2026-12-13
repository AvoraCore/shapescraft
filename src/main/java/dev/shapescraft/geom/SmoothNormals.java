package dev.shapescraft.geom;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Per-corner normals for the curved parts of a mesh. Round shapes are made of many flat
 * facets; averaging the normals of neighbouring facets that meet at a shallow angle lets them
 * be lit as one smooth surface. Real edges (like the rim of a cylinder or a roof crease) meet
 * at a steeper angle and stay sharp.
 */
public final class SmoothNormals {
    /** Facets meeting at less than this many degrees belong to the same smooth surface. */
    private static final double SMOOTH_DEGREES = 22;
    private static final float SMOOTH_COS = (float) Math.cos(Math.toRadians(SMOOTH_DEGREES));
    /** A face counts as curved when one of its corner normals leans more than this from the face. */
    private static final float FLAT_COS = (float) Math.cos(Math.toRadians(1));

    private SmoothNormals() {
    }

    /**
     * For each face, the unit normal of each corner as x, y, z triples, or {@code null} for a
     * face that is flat on its own (all its corners keep the face normal).
     */
    public static float[][] compute(Mesh mesh) {
        List<Face> faces = mesh.faces();
        float[][] unit = new float[faces.size()][];
        Map<Long, List<Integer>> byCorner = new HashMap<>();
        for (int f = 0; f < faces.size(); f++) {
            Face face = faces.get(f);
            unit[f] = normalize(face.normal());
            for (int i = 0; i < face.corners(); i++) {
                byCorner.computeIfAbsent(key(face.x(i), face.y(i), face.z(i)), k -> new ArrayList<>()).add(f);
            }
        }

        float[][] out = new float[faces.size()][];
        for (int f = 0; f < faces.size(); f++) {
            Face face = faces.get(f);
            float[] n = unit[f];
            if (n == null) continue;
            float[] corners = new float[face.corners() * 3];
            boolean curved = false;
            for (int i = 0; i < face.corners(); i++) {
                float sx = 0, sy = 0, sz = 0;
                for (int other : byCorner.get(key(face.x(i), face.y(i), face.z(i)))) {
                    float[] m = unit[other];
                    if (m == null || dot(n, m) < SMOOTH_COS) continue;
                    // weight by the facet's area so thin slivers do not tilt the result
                    float w = area(faces.get(other));
                    sx += m[0] * w;
                    sy += m[1] * w;
                    sz += m[2] * w;
                }
                float[] avg = normalize(new float[]{sx, sy, sz});
                if (avg == null) avg = n;
                corners[i * 3] = avg[0];
                corners[i * 3 + 1] = avg[1];
                corners[i * 3 + 2] = avg[2];
                if (dot(avg, n) < FLAT_COS) curved = true;
            }
            out[f] = curved ? corners : null;
        }
        return out;
    }

    private static long key(float x, float y, float z) {
        long qx = Math.round(x * 4096), qy = Math.round(y * 4096), qz = Math.round(z * 4096);
        return (qx & 0x1FFFFF) << 42 | (qy & 0x1FFFFF) << 21 | (qz & 0x1FFFFF);
    }

    private static float area(Face f) {
        float[] n = f.normal();
        return (float) Math.sqrt(n[0] * n[0] + n[1] * n[1] + n[2] * n[2]);
    }

    private static float dot(float[] a, float[] b) {
        return a[0] * b[0] + a[1] * b[1] + a[2] * b[2];
    }

    private static float[] normalize(float[] v) {
        float len = (float) Math.sqrt(v[0] * v[0] + v[1] * v[1] + v[2] * v[2]);
        return len < 1e-9f ? null : new float[]{v[0] / len, v[1] / len, v[2] / len};
    }
}
