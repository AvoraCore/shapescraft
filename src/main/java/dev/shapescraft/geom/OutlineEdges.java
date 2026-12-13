package dev.shapescraft.geom;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Finds the visible outline of a mesh: the creases where the surface bends sharply.
 * Seams between overlapping solids, triangle diagonals on flat or gently curved surfaces
 * and edges hidden inside the shape are left out, so a cylinder only shows its two rims.
 *
 * <p>Each candidate edge is cut into short pieces and every piece is classified by
 * sampling a small circle around it: if the solid around the piece forms a flat half
 * plane (or fills everything, or nothing) it is not part of the outline.
 */
public final class OutlineEdges {
    /** Edges between faces whose normals differ less than this are smooth. */
    private static final double SMOOTH_COS = Math.cos(Math.toRadians(25));
    /** A sampled opening angle this close to 180 degrees counts as flat. */
    private static final int FLAT_TOLERANCE_DEG = 25;
    private static final int SAMPLES = 36;
    private static final float RADIUS = 0.004f;
    private static final float PIECE = 1f / 32f;

    private OutlineEdges() {
    }

    /**
     * The outline of a mesh.
     *
     * @param creases    fixed line segments as x1, y1, z1, x2, y2, z2 tuples
     * @param silhouette edges on smooth surfaces that become part of the outline when the
     *                   surface turns away from the viewer there: x1, y1, z1, x2, y2, z2 and
     *                   the normals of both adjacent faces, 12 floats per edge
     */
    public record Outline(float[] creases, float[] silhouette) {
        public static final int SILHOUETTE_STRIDE = 12;

        /** The same outline with every point and normal transformed. */
        public Outline transform(Orientation o) {
            float[] c = new float[creases.length];
            for (int k = 0; k < c.length; k += 3) {
                o.apply(creases[k], creases[k + 1], creases[k + 2], c, k);
            }
            float[] s = new float[silhouette.length];
            float[] zero = new float[3];
            o.apply(0, 0, 0, zero, 0);
            for (int k = 0; k < s.length; k += SILHOUETTE_STRIDE) {
                o.apply(silhouette[k], silhouette[k + 1], silhouette[k + 2], s, k);
                o.apply(silhouette[k + 3], silhouette[k + 4], silhouette[k + 5], s, k + 3);
                for (int nOff = 6; nOff < 12; nOff += 3) {
                    o.apply(silhouette[k + nOff], silhouette[k + nOff + 1], silhouette[k + nOff + 2], s, k + nOff);
                    s[k + nOff] -= zero[0];
                    s[k + nOff + 1] -= zero[1];
                    s[k + nOff + 2] -= zero[2];
                }
            }
            return new Outline(c, s);
        }
    }

    /** Returns line segments as x1, y1, z1, x2, y2, z2 tuples. */
    public static Outline compute(Mesh mesh) {
        Inside inside = new Inside(mesh);
        boolean single = mesh.solids() == 1;
        Map<String, Edge> edges = new HashMap<>();
        for (Face f : mesh.faces()) {
            float[] n = unit(f.normal());
            int c = f.corners();
            for (int i = 0; i < c; i++) {
                int j = (i + 1) % c;
                float ax = f.x(i), ay = f.y(i), az = f.z(i), bx = f.x(j), by = f.y(j), bz = f.z(j);
                if (Math.abs(ax - bx) + Math.abs(ay - by) + Math.abs(az - bz) < 1e-5f) continue;
                String ka = key(ax, ay, az), kb = key(bx, by, bz);
                String k = ka.compareTo(kb) < 0 ? ka + "|" + kb : kb + "|" + ka;
                Edge e = edges.computeIfAbsent(k, x -> new Edge(ax, ay, az, bx, by, bz));
                e.normals.add(n);
                e.solids.add(f.solid());
            }
        }

        List<Float> out = new ArrayList<>();
        List<Float> sil = new ArrayList<>();
        for (Edge e : edges.values()) {
            if (e.isSmoothSeam()) {
                float[] a = e.normals.get(0), b = e.normals.get(1);
                float nx = a[0] + b[0], ny = a[1] + b[1], nz = a[2] + b[2];
                float nl = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
                float mx = (e.ax + e.bx) / 2, my = (e.ay + e.by) / 2, mz = (e.az + e.bz) / 2;
                // skip seams buried inside another solid
                if (single || !inside.test(mx + nx / nl * RADIUS, my + ny / nl * RADIUS, mz + nz / nl * RADIUS)) {
                    for (float v : new float[]{e.ax, e.ay, e.az, e.bx, e.by, e.bz, a[0], a[1], a[2], b[0], b[1], b[2]}) {
                        sil.add(v);
                    }
                }
                continue;
            }
            if (single && e.normals.size() == 2) {
                // a sharp edge of a closed solid is always a crease
                out.add(e.ax); out.add(e.ay); out.add(e.az);
                out.add(e.bx); out.add(e.by); out.add(e.bz);
                continue;
            }
            float dx = e.bx - e.ax, dy = e.by - e.ay, dz = e.bz - e.az;
            float len = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
            int pieces = Math.max(1, (int) Math.ceil(len / PIECE));
            float[] basis = basis(dx / len, dy / len, dz / len);
            int runStart = -1;
            for (int p = 0; p <= pieces; p++) {
                boolean visible = p < pieces && isCrease(inside, e, (p + 0.5f) / pieces, basis);
                if (visible && runStart < 0) {
                    runStart = p;
                } else if (!visible && runStart >= 0) {
                    float t0 = (float) runStart / pieces, t1 = (float) p / pieces;
                    out.add(e.ax + dx * t0); out.add(e.ay + dy * t0); out.add(e.az + dz * t0);
                    out.add(e.ax + dx * t1); out.add(e.ay + dy * t1); out.add(e.az + dz * t1);
                    runStart = -1;
                }
            }
        }
        return new Outline(toArray(out), toArray(sil));
    }

    private static float[] unit(float[] n) {
        float l = (float) Math.sqrt(n[0] * n[0] + n[1] * n[1] + n[2] * n[2]);
        return l < 1e-12f ? n : new float[]{n[0] / l, n[1] / l, n[2] / l};
    }

    private static float[] toArray(List<Float> list) {
        float[] arr = new float[list.size()];
        for (int i = 0; i < arr.length; i++) arr[i] = list.get(i);
        return arr;
    }

    /**
     * Adds the silhouette edges seen from the given point (block-local coordinates) to the
     * sink. An edge is on the silhouette when one adjacent face looks towards the viewer
     * and the other one away.
     */
    public static void forSilhouette(float[] silhouette, double cx, double cy, double cz, SegmentSink sink) {
        for (int k = 0; k < silhouette.length; k += Outline.SILHOUETTE_STRIDE) {
            double vx = silhouette[k] - cx, vy = silhouette[k + 1] - cy, vz = silhouette[k + 2] - cz;
            double d1 = vx * silhouette[k + 6] + vy * silhouette[k + 7] + vz * silhouette[k + 8];
            double d2 = vx * silhouette[k + 9] + vy * silhouette[k + 10] + vz * silhouette[k + 11];
            if ((d1 < 0) != (d2 < 0)) {
                sink.accept(silhouette[k], silhouette[k + 1], silhouette[k + 2], silhouette[k + 3], silhouette[k + 4], silhouette[k + 5]);
            }
        }
    }

    @FunctionalInterface
    public interface SegmentSink {
        void accept(float x1, float y1, float z1, float x2, float y2, float z2);
    }

    private static boolean isCrease(Inside inside, Edge e, float t, float[] b) {
        float mx = e.ax + (e.bx - e.ax) * t, my = e.ay + (e.by - e.ay) * t, mz = e.az + (e.bz - e.az) * t;
        boolean[] in = new boolean[SAMPLES];
        int count = 0;
        for (int k = 0; k < SAMPLES; k++) {
            // the odd offset keeps samples off axis-aligned and 45 degree planes
            double a = Math.toRadians((k + 0.37) * 360.0 / SAMPLES);
            float cu = (float) Math.cos(a) * RADIUS, sv = (float) Math.sin(a) * RADIUS;
            in[k] = inside.test(mx + b[0] * cu + b[3] * sv, my + b[1] * cu + b[4] * sv, mz + b[2] * cu + b[5] * sv);
            if (in[k]) count++;
        }
        if (count == 0 || count == SAMPLES) return false;
        int transitions = 0;
        for (int k = 0; k < SAMPLES; k++) {
            if (in[k] != in[(k + 1) % SAMPLES]) transitions++;
        }
        if (transitions != 2) return true;
        int opening = count * 360 / SAMPLES;
        return Math.abs(opening - 180) > FLAT_TOLERANCE_DEG;
    }

    /** Two unit vectors perpendicular to the direction and to each other. */
    private static float[] basis(float dx, float dy, float dz) {
        float ax, ay, az;
        if (Math.abs(dx) <= Math.abs(dy) && Math.abs(dx) <= Math.abs(dz)) { ax = 1; ay = 0; az = 0; }
        else if (Math.abs(dy) <= Math.abs(dz)) { ax = 0; ay = 1; az = 0; }
        else { ax = 0; ay = 0; az = 1; }
        float ux = dy * az - dz * ay, uy = dz * ax - dx * az, uz = dx * ay - dy * ax;
        float ul = (float) Math.sqrt(ux * ux + uy * uy + uz * uz);
        ux /= ul; uy /= ul; uz /= ul;
        float vx = dy * uz - dz * uy, vy = dz * ux - dx * uz, vz = dx * uy - dy * ux;
        return new float[]{ux, uy, uz, vx, vy, vz};
    }

    private static String key(float x, float y, float z) {
        return Math.round(x * 4096) + "," + Math.round(y * 4096) + "," + Math.round(z * 4096);
    }

    private static final class Edge {
        final float ax, ay, az, bx, by, bz;
        final List<float[]> normals = new ArrayList<>(2);
        final List<Integer> solids = new ArrayList<>(2);

        Edge(float ax, float ay, float az, float bx, float by, float bz) {
            this.ax = ax; this.ay = ay; this.az = az; this.bx = bx; this.by = by; this.bz = bz;
        }

        /** Two faces of one solid meeting at a gentle angle: never part of the outline. */
        boolean isSmoothSeam() {
            if (normals.size() != 2 || !solids.get(0).equals(solids.get(1))) return false;
            float[] a = normals.get(0), b = normals.get(1);
            return a[0] * b[0] + a[1] * b[1] + a[2] * b[2] > SMOOTH_COS;
        }
    }

    /** Point-in-mesh test with a bounding box filter per triangle. */
    private static final class Inside {
        private static final float DX = 1f, DY = 0.000731f, DZ = 0.001379f;
        private final float[] tri; // 9 floats per triangle
        private final float[] box; // minY, maxY, minZ, maxZ, maxX per triangle
        private final int[] solid;
        private final int solids;

        Inside(Mesh mesh) {
            List<float[]> tris = new ArrayList<>();
            List<Integer> owners = new ArrayList<>();
            for (Face f : mesh.faces()) {
                for (int i = 1; i + 1 < f.corners(); i++) {
                    tris.add(new float[]{f.x(0), f.y(0), f.z(0), f.x(i), f.y(i), f.z(i), f.x(i + 1), f.y(i + 1), f.z(i + 1)});
                    owners.add(f.solid());
                }
            }
            tri = new float[tris.size() * 9];
            box = new float[tris.size() * 5];
            solid = new int[tris.size()];
            for (int t = 0; t < tris.size(); t++) {
                float[] v = tris.get(t);
                System.arraycopy(v, 0, tri, t * 9, 9);
                box[t * 5] = Math.min(v[1], Math.min(v[4], v[7])) - 0.01f;
                box[t * 5 + 1] = Math.max(v[1], Math.max(v[4], v[7])) + 0.01f;
                box[t * 5 + 2] = Math.min(v[2], Math.min(v[5], v[8])) - 0.01f;
                box[t * 5 + 3] = Math.max(v[2], Math.max(v[5], v[8])) + 0.01f;
                box[t * 5 + 4] = Math.max(v[0], Math.max(v[3], v[6]));
                solid[t] = owners.get(t);
            }
            solids = mesh.solids();
        }

        boolean test(float px, float py, float pz) {
            int[] hits = new int[solids];
            int n = solid.length;
            for (int t = 0; t < n; t++) {
                int b = t * 5;
                if (py < box[b] || py > box[b + 1] || pz < box[b + 2] || pz > box[b + 3] || px > box[b + 4]) continue;
                if (hit(px, py, pz, t * 9)) hits[solid[t]]++;
            }
            for (int h : hits) {
                if ((h & 1) == 1) return true;
            }
            return false;
        }

        private boolean hit(float ox, float oy, float oz, int o) {
            float ax = tri[o], ay = tri[o + 1], az = tri[o + 2];
            float e1x = tri[o + 3] - ax, e1y = tri[o + 4] - ay, e1z = tri[o + 5] - az;
            float e2x = tri[o + 6] - ax, e2y = tri[o + 7] - ay, e2z = tri[o + 8] - az;
            float px = DY * e2z - DZ * e2y, py = DZ * e2x - DX * e2z, pz = DX * e2y - DY * e2x;
            float det = e1x * px + e1y * py + e1z * pz;
            if (Math.abs(det) < 1e-9f) return false;
            float inv = 1f / det;
            float tx = ox - ax, ty = oy - ay, tz = oz - az;
            float u = (tx * px + ty * py + tz * pz) * inv;
            if (u < 0 || u > 1) return false;
            float qx = ty * e1z - tz * e1y, qy = tz * e1x - tx * e1z, qz = tx * e1y - ty * e1x;
            float v = (DX * qx + DY * qy + DZ * qz) * inv;
            if (v < 0 || u + v > 1) return false;
            return (e2x * qx + e2y * qy + e2z * qz) * inv > 0;
        }
    }
}
