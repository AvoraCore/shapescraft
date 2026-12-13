package dev.shapescraft.geom;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Texture coordinates that run continuously around round surfaces. Projecting each facet of a
 * cylinder onto its nearest block side makes the texture jump where that side changes; here a
 * smooth surface that turns around an axis is unrolled instead, so the texture follows the curve.
 * The number of texture tiles around is picked close to the true circumference and so that tile
 * borders fall on facet edges.
 */
public final class CurvedUV {
    private static final float SMOOTH_COS = (float) Math.cos(Math.toRadians(22));
    /** How far (in blocks) a corner may sit off the line from the axis along its normal. */
    private static final float RADIAL_TOLERANCE = 0.02f;
    private static final double TAU = Math.PI * 2;

    private CurvedUV() {
    }

    /**
     * For each face, u and v per corner (already inside 0..1), or {@code null} where the face
     * keeps the usual projection. {@code smooth} is the result of {@link SmoothNormals#compute}.
     */
    public static float[][] compute(Mesh mesh, float[][] smooth) {
        List<Face> faces = mesh.faces();
        int n = faces.size();
        float[][] out = new float[n][];
        float[][] unit = new float[n][];
        int[] parent = new int[n];
        Map<Long, List<Integer>> byCorner = new HashMap<>();
        for (int f = 0; f < n; f++) {
            parent[f] = f;
            if (smooth[f] == null) continue;
            Face face = faces.get(f);
            unit[f] = normalize(face.normal());
            for (int i = 0; i < face.corners(); i++) {
                byCorner.computeIfAbsent(key(face.x(i), face.y(i), face.z(i)), k -> new ArrayList<>()).add(f);
            }
        }
        for (List<Integer> group : byCorner.values()) {
            for (int a : group) {
                for (int b : group) {
                    if (a < b && unit[a] != null && unit[b] != null && dot(unit[a], unit[b]) >= SMOOTH_COS) {
                        parent[find(parent, a)] = find(parent, b);
                    }
                }
            }
        }
        Map<Integer, List<Integer>> components = new HashMap<>();
        for (int f = 0; f < n; f++) {
            if (unit[f] != null) components.computeIfAbsent(find(parent, f), k -> new ArrayList<>()).add(f);
        }
        for (List<Integer> component : components.values()) {
            unroll(faces, smooth, unit, component, out);
        }
        return out;
    }

    private static void unroll(List<Face> faces, float[][] smooth, float[][] unit, List<Integer> component, float[][] out) {
        // try a vertical axis first so pillars, domes and balls wrap their sides like a barrel
        for (int axis : new int[]{1, 0, 2}) {
            int a = (axis + 1) % 3, b = (axis + 2) % 3; // turning about the axis takes a towards b
            float[] center = center(faces, unit, component, a, b);
            if (center == null) continue;

            double radius = 0, minSpan = Double.MAX_VALUE;
            int count = 0;
            for (int f : component) {
                Face face = faces.get(f);
                double first = angle(face, 0, a, b, center), lo = 0, hi = 0;
                for (int i = 0; i < face.corners(); i++) {
                    radius += Math.hypot(face.xyz()[i * 3 + a] - center[0], face.xyz()[i * 3 + b] - center[1]);
                    count++;
                    double d = wrap(angle(face, i, a, b, center) - first);
                    lo = Math.min(lo, d);
                    hi = Math.max(hi, d);
                }
                if (hi - lo > 1e-3) minSpan = Math.min(minSpan, hi - lo);
            }
            if (minSpan == Double.MAX_VALUE) return;
            radius /= count;
            int tiles = tilesAround((int) Math.round(TAU / minSpan), TAU * radius);
            double tile = TAU / tiles;
            Face anchor = faces.get(component.get(0));
            double start = angle(anchor, 0, a, b, center);

            for (int f : component) {
                Face face = faces.get(f);
                // on an upright axis, faces turned mostly up or down keep the flat top projection,
                // which already runs on without seams across them
                if (axis == 1 && Math.abs(unit[f][1]) >= Math.max(Math.abs(unit[f][0]), Math.abs(unit[f][2]))) continue;
                int corners = face.corners();
                float[] uv = new float[corners * 2];
                double base = wrapPositive(angle(face, 0, a, b, center) - start);
                double[] arc = new double[corners];
                double low = Double.MAX_VALUE;
                for (int i = 0; i < corners; i++) {
                    arc[i] = (base + wrap(angle(face, i, a, b, center) - angle(face, 0, a, b, center))) / tile;
                    low = Math.min(low, arc[i]);
                }
                double shift = Math.floor(low + 1e-4);
                boolean fits = true;
                for (int i = 0; i < corners; i++) {
                    float around = (float) (arc[i] - shift);
                    if (around > 1.001f) fits = false;
                    float along = face.xyz()[i * 3 + axis];
                    if (axis == 1) {
                        uv[i * 2] = around;
                        uv[i * 2 + 1] = 1 - along;
                    } else {
                        uv[i * 2] = along;
                        uv[i * 2 + 1] = around;
                    }
                }
                if (fits) out[f] = uv;
            }
            return;
        }
    }

    /**
     * The point in the (a, b) plane that every corner's normal points away from (or towards, on
     * hollow curves), or {@code null} if the surface does not turn around such an axis.
     */
    private static float[] center(List<Face> faces, float[][] unit, List<Integer> component, int a, int b) {
        // the line from a facet's middle along its own normal passes exactly through the axis
        double saa = 0, sab = 0, sbb = 0, ra = 0, rb = 0;
        int used = 0;
        List<double[]> lines = new ArrayList<>();
        for (int f : component) {
            Face face = faces.get(f);
            double na = unit[f][a], nb = unit[f][b];
            double len = Math.hypot(na, nb);
            if (len < 0.3) continue;
            na /= len;
            nb /= len;
            double pa = 0, pb = 0;
            for (int i = 0; i < face.corners(); i++) {
                pa += face.xyz()[i * 3 + a];
                pb += face.xyz()[i * 3 + b];
            }
            pa /= face.corners();
            pb /= face.corners();
            lines.add(new double[]{pa, pb, na, nb});
            // projector onto the line's normal space: I - n n^T
            double maa = 1 - na * na, mab = -na * nb, mbb = 1 - nb * nb;
            saa += maa;
            sab += mab;
            sbb += mbb;
            ra += maa * pa + mab * pb;
            rb += mab * pa + mbb * pb;
            used++;
        }
        double det = saa * sbb - sab * sab;
        if (used < 3 || det < 1e-3 * used * used) return null;
        float ca = (float) ((ra * sbb - rb * sab) / det), cb = (float) ((rb * saa - ra * sab) / det);
        for (double[] l : lines) {
            if (Math.abs((l[0] - ca) * l[3] - (l[1] - cb) * l[2]) > RADIAL_TOLERANCE) return null;
        }
        return new float[]{ca, cb};
    }

    /** A divisor of {@code steps} (facets in a full turn) closest to the circumference in blocks. */
    private static int tilesAround(int steps, double circumference) {
        int best = 1;
        double target = Math.max(circumference, 1e-3);
        for (int t = 1; t <= Math.max(steps, 1); t++) {
            if (steps % t != 0) continue;
            if (Math.abs(Math.log(t / target)) < Math.abs(Math.log(best / target))) best = t;
        }
        return best;
    }

    private static double angle(Face face, int i, int a, int b, float[] center) {
        return Math.atan2(face.xyz()[i * 3 + b] - center[1], face.xyz()[i * 3 + a] - center[0]);
    }

    private static double wrap(double d) {
        while (d > Math.PI) d -= TAU;
        while (d <= -Math.PI) d += TAU;
        return d;
    }

    private static double wrapPositive(double d) {
        d %= TAU;
        return d < -1e-6 ? d + TAU : d;
    }

    private static int find(int[] parent, int i) {
        while (parent[i] != i) {
            parent[i] = parent[parent[i]];
            i = parent[i];
        }
        return i;
    }

    private static long key(float x, float y, float z) {
        long qx = Math.round(x * 4096), qy = Math.round(y * 4096), qz = Math.round(z * 4096);
        return (qx & 0x1FFFFF) << 42 | (qy & 0x1FFFFF) << 21 | (qz & 0x1FFFFF);
    }

    private static float dot(float[] p, float[] q) {
        return p[0] * q[0] + p[1] * q[1] + p[2] * q[2];
    }

    private static float[] normalize(float[] v) {
        float len = (float) Math.sqrt(v[0] * v[0] + v[1] * v[1] + v[2] * v[2]);
        return len < 1e-9f ? null : new float[]{v[0] / len, v[1] / len, v[2] / len};
    }
}
