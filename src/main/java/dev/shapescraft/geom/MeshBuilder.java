package dev.shapescraft.geom;

import java.util.ArrayList;
import java.util.List;

/**
 * Builds meshes out of closed solids. Every helper takes care of face winding itself,
 * so shape definitions only describe outlines and positions.
 *
 * <p>Profiles are 2D outlines in (a, b) coordinates. How they map into the block depends
 * on the extrusion axis:
 * <ul>
 *     <li>{@link Axis#X}: a = z, b = y (a side view looking along X)</li>
 *     <li>{@link Axis#Z}: a = x, b = y (a front view looking along Z)</li>
 *     <li>{@link Axis#Y}: a = x, b = z (a top view)</li>
 * </ul>
 */
public final class MeshBuilder {
    public enum Axis { X, Y, Z }

    private static final float EPS = 1e-6f;

    private final List<Face> faces = new ArrayList<>();
    private int solids;

    public static MeshBuilder create() {
        return new MeshBuilder();
    }

    public Mesh build() {
        return new Mesh(faces, solids);
    }

    /** Axis-aligned cuboid, coordinates in sixteenths of a block. */
    public MeshBuilder box16(float x0, float y0, float z0, float x1, float y1, float z1) {
        return box(x0 / 16f, y0 / 16f, z0 / 16f, x1 / 16f, y1 / 16f, z1 / 16f);
    }

    public MeshBuilder box(float x0, float y0, float z0, float x1, float y1, float z1) {
        return prism(Axis.Y, y0, y1, new float[]{x0, z0, x1, z0, x1, z1, x0, z1});
    }

    /**
     * Extrudes a simple polygon (no self intersections, any winding, may be concave)
     * along an axis between {@code from} and {@code to}.
     */
    public MeshBuilder prism(Axis axis, float from, float to, float... profile) {
        float[] p = withoutDuplicates(profile);
        if (signedArea(p) < 0) {
            p = reversed(p);
        }
        int n = p.length / 2;
        int solid = solids++;
        float mid = (from + to) / 2f;
        // sides: outward normal of edge (i -> j) in a CCW outline points to its right
        for (int i = 0; i < n; i++) {
            int j = (i + 1) % n;
            float a0 = p[i * 2], b0 = p[i * 2 + 1], a1 = p[j * 2], b1 = p[j * 2 + 1];
            float[] quad = new float[12];
            put(axis, a0, b0, from, quad, 0);
            put(axis, a1, b1, from, quad, 3);
            put(axis, a1, b1, to, quad, 6);
            put(axis, a0, b0, to, quad, 9);
            float[] out = new float[3];
            put(axis, b1 - b0, -(a1 - a0), 0, out, 0);
            addOriented(quad, out, solid);
        }
        // caps
        for (int[] tri : triangulate(p)) {
            float[] bottom = new float[9];
            float[] top = new float[9];
            for (int k = 0; k < 3; k++) {
                put(axis, p[tri[k] * 2], p[tri[k] * 2 + 1], from, bottom, k * 3);
                put(axis, p[tri[k] * 2], p[tri[k] * 2 + 1], to, top, k * 3);
            }
            float[] down = new float[3];
            float[] up = new float[3];
            put(axis, 0, 0, from - mid, down, 0);
            put(axis, 0, 0, to - mid, up, 0);
            addOriented(bottom, down, solid);
            addOriented(top, up, solid);
        }
        return this;
    }

    /**
     * Adds a polyhedron given as a list of planar faces. {@code inside} must be a point that
     * lies on the inner side of every face plane (true for convex and star shaped solids).
     */
    public MeshBuilder polyhedron(float[] inside, float[]... polygonFaces) {
        SolidBuilder solid = solid();
        for (float[] poly : polygonFaces) {
            float[] c = centroid(poly);
            solid.face(new float[]{c[0] - inside[0], c[1] - inside[1], c[2] - inside[2]}, poly);
        }
        return solid.end();
    }

    /** Starts a solid whose faces are given with an explicit outward direction hint. */
    public SolidBuilder solid() {
        return new SolidBuilder(solids++);
    }

    public final class SolidBuilder {
        private final int solid;

        private SolidBuilder(int solid) {
            this.solid = solid;
        }

        /** Adds a planar polygon (any size, may be concave) facing roughly along {@code outward}. */
        public SolidBuilder face(float[] outward, float[] poly) {
            addPolygon(poly, outward, solid);
            return this;
        }

        public MeshBuilder end() {
            return MeshBuilder.this;
        }
    }

    private static float[] centroid(float[] poly) {
        int n = poly.length / 3;
        float cx = 0, cy = 0, cz = 0;
        for (int i = 0; i < n; i++) {
            cx += poly[i * 3];
            cy += poly[i * 3 + 1];
            cz += poly[i * 3 + 2];
        }
        return new float[]{cx / n, cy / n, cz / n};
    }

    /** Triangulates a planar polygon by projecting it onto its dominant plane. */
    private void addPolygon(float[] poly, float[] outward, int solid) {
        int n = poly.length / 3;
        if (n <= 4 && isConvex(poly)) {
            addOriented(poly, outward, solid);
            return;
        }
        float[] nrm = new Face(poly, solid).normal();
        float ax = Math.abs(nrm[0]), ay = Math.abs(nrm[1]), az = Math.abs(nrm[2]);
        int u = ax >= ay && ax >= az ? 1 : 0;
        int v = ax >= ay && ax >= az ? 2 : (ay >= az ? 2 : 1);
        float[] flat = new float[n * 2];
        for (int i = 0; i < n; i++) {
            flat[i * 2] = poly[i * 3 + u];
            flat[i * 2 + 1] = poly[i * 3 + v];
        }
        int[] order = new int[n];
        for (int i = 0; i < n; i++) order[i] = i;
        if (signedArea(flat) < 0) {
            for (int i = 0; i < n; i++) order[i] = n - 1 - i;
            float[] rev = new float[flat.length];
            for (int i = 0; i < n; i++) {
                rev[i * 2] = flat[order[i] * 2];
                rev[i * 2 + 1] = flat[order[i] * 2 + 1];
            }
            flat = rev;
        }
        for (int[] tri : triangulate(flat)) {
            float[] t = new float[9];
            for (int k = 0; k < 3; k++) {
                System.arraycopy(poly, order[tri[k]] * 3, t, k * 3, 3);
            }
            addOriented(t, outward, solid);
        }
    }

    private static boolean isConvex(float[] poly) {
        int n = poly.length / 3;
        if (n == 3) return true;
        float[] ref = new Face(poly, 0).normal();
        for (int i = 0; i < n; i++) {
            int a = i, b = (i + 1) % n, c = (i + 2) % n;
            float e1x = poly[b * 3] - poly[a * 3], e1y = poly[b * 3 + 1] - poly[a * 3 + 1], e1z = poly[b * 3 + 2] - poly[a * 3 + 2];
            float e2x = poly[c * 3] - poly[b * 3], e2y = poly[c * 3 + 1] - poly[b * 3 + 1], e2z = poly[c * 3 + 2] - poly[b * 3 + 2];
            float cx = e1y * e2z - e1z * e2y, cy = e1z * e2x - e1x * e2z, cz = e1x * e2y - e1y * e2x;
            if (cx * ref[0] + cy * ref[1] + cz * ref[2] < -EPS) return false;
        }
        return true;
    }


    /** Points of a circular arc in the (a, b) plane, from angle a0 to a1 (degrees, inclusive). */
    public static float[] arc(float ca, float cb, float r, float a0, float a1, int segments) {
        segments = Math.max(segments, smoothSegments(r, a1 - a0));
        float[] out = new float[(segments + 1) * 2];
        for (int i = 0; i <= segments; i++) {
            double t = Math.toRadians(a0 + (a1 - a0) * i / segments);
            out[i * 2] = snap(ca + (float) (Math.cos(t) * r));
            out[i * 2 + 1] = snap(cb + (float) (Math.sin(t) * r));
        }
        return out;
    }

    /**
     * How many segments an arc needs to look round: up to 48 per full turn for big radii,
     * at least 12 per turn for thin parts so balusters stay cheap.
     */
    public static int smoothSegments(float r, float spanDegrees) {
        float perTurn = Math.max(20f, Math.min(48f, r * 96f));
        return (int) Math.ceil(Math.abs(spanDegrees) / 360f * perTurn);
    }

    /** Concatenates point lists. */
    public static float[] pts(float[]... parts) {
        int len = 0;
        for (float[] part : parts) len += part.length;
        float[] out = new float[len];
        int at = 0;
        for (float[] part : parts) {
            System.arraycopy(part, 0, out, at, part.length);
            at += part.length;
        }
        return out;
    }

    public static float[] p(float... values) {
        return values;
    }

    /** A scalar function over the unit square, (u, v) as in the profile convention. */
    @FunctionalInterface
    public interface Field {
        float at(float u, float v);
    }

    /** A region of the unit square. */
    @FunctionalInterface
    public interface Region {
        boolean contains(float u, float v);

        Region ALL = (u, v) -> true;
    }

    /**
     * Adds a solid lying between two height functions over the unit square of the profile
     * plane of {@code axis}; the height runs along the axis. The square is sampled on an
     * n x n grid; each cell is split along the diagonal that fits the functions and the
     * region best, so creases and borders along grid lines and cell diagonals are exact.
     */
    public MeshBuilder heightfield(Axis axis, int n, Field top, Field bottom, Region region) {
        int solid = solids++;
        float[][] ft = new float[n + 1][n + 1];
        float[][] fb = new float[n + 1][n + 1];
        for (int i = 0; i <= n; i++) {
            for (int j = 0; j <= n; j++) {
                float u = (float) i / n, v = (float) j / n;
                ft[i][j] = top.at(u, v);
                fb[i][j] = Math.min(bottom.at(u, v), ft[i][j]);
            }
        }
        List<int[]> tris = new ArrayList<>(); // vertex indices i*(n+1)+j
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                int a = i * (n + 1) + j, b = (i + 1) * (n + 1) + j, c = (i + 1) * (n + 1) + j + 1, d = i * (n + 1) + j + 1;
                int[][] split1 = {{a, b, c}, {a, c, d}};
                int[][] split2 = {{a, b, d}, {b, c, d}};
                int[][] split = splitScore(split1, n, ft, fb, top, bottom, region)
                        <= splitScore(split2, n, ft, fb, top, bottom, region) ? split1 : split2;
                for (int[] t : split) {
                    float[] cen = triPoint(t, n, 1 / 3f, 1 / 3f);
                    if (!region.contains(cen[0], cen[1])) continue;
                    boolean thick = false;
                    for (int k : t) thick |= ft[k / (n + 1)][k % (n + 1)] - fb[k / (n + 1)][k % (n + 1)] > EPS;
                    if (thick) tris.add(t);
                }
            }
        }
        float[] up = new float[3];
        float[] down = new float[3];
        put(axis, 0, 0, 1, up, 0);
        put(axis, 0, 0, -1, down, 0);
        java.util.Map<Long, Integer> edges = new java.util.HashMap<>();
        for (int[] t : tris) {
            float[] topPoly = new float[9];
            float[] bottomPoly = new float[9];
            for (int k = 0; k < 3; k++) {
                int i = t[k] / (n + 1), j = t[k] % (n + 1);
                put(axis, (float) i / n, (float) j / n, ft[i][j], topPoly, k * 3);
                put(axis, (float) i / n, (float) j / n, fb[i][j], bottomPoly, k * 3);
                long key = edgeKey(t[k], t[(k + 1) % 3]);
                edges.merge(key, 1, Integer::sum);
            }
            addOriented(topPoly, up, solid);
            addOriented(bottomPoly, down, solid);
        }
        for (int[] t : tris) {
            float[] cen = triPoint(t, n, 1 / 3f, 1 / 3f);
            for (int k = 0; k < 3; k++) {
                int p0 = t[k], p1 = t[(k + 1) % 3];
                if (edges.get(edgeKey(p0, p1)) != 1) continue;
                int i0 = p0 / (n + 1), j0 = p0 % (n + 1), i1 = p1 / (n + 1), j1 = p1 % (n + 1);
                float u0 = (float) i0 / n, v0 = (float) j0 / n, u1 = (float) i1 / n, v1 = (float) j1 / n;
                List<float[]> wall = new ArrayList<>();
                wall.add(new float[]{u0, v0, fb[i0][j0]});
                wall.add(new float[]{u1, v1, fb[i1][j1]});
                wall.add(new float[]{u1, v1, ft[i1][j1]});
                wall.add(new float[]{u0, v0, ft[i0][j0]});
                List<float[]> clean = new ArrayList<>();
                for (int w = 0; w < wall.size(); w++) {
                    float[] cur = wall.get(w), next = wall.get((w + 1) % wall.size());
                    if (Math.abs(cur[0] - next[0]) + Math.abs(cur[1] - next[1]) + Math.abs(cur[2] - next[2]) > EPS) clean.add(cur);
                }
                if (clean.size() < 3) continue;
                float[] poly = new float[clean.size() * 3];
                for (int w = 0; w < clean.size(); w++) {
                    put(axis, clean.get(w)[0], clean.get(w)[1], clean.get(w)[2], poly, w * 3);
                }
                float[] out = new float[3];
                put(axis, (u0 + u1) / 2 - cen[0], (v0 + v1) / 2 - cen[1], 0, out, 0);
                addOriented(poly, out, solid);
            }
        }
        return this;
    }

    public MeshBuilder heightfield(Axis axis, int n, Field top, Field bottom) {
        return heightfield(axis, n, top, bottom, Region.ALL);
    }

    /**
     * Adds a solid standing on the unit square of the profile plane of {@code axis} whose
     * height only depends on s = a*u + b*v + c. The height follows the piecewise linear
     * {@code profile} (s0, h0, s1, h1, ... with ascending s); outside its s range there is
     * nothing. The base can be cut further by half planes given as (p, q, r) with
     * p*u + q*v + r >= 0. Every strip between two profile points is flat, so the surface
     * and its edges are exact, unlike a sampled heightfield.
     */
    public MeshBuilder stripField(Axis axis, float a, float b, float c, float[] profile, float[]... halfPlanes) {
        int solid = solids++;
        float[] up = new float[3];
        float[] down = new float[3];
        put(axis, 0, 0, 1, up, 0);
        put(axis, 0, 0, -1, down, 0);
        int strips = profile.length / 2 - 1;
        for (int k = 0; k < strips; k++) {
            float s0 = profile[k * 2], h0 = profile[k * 2 + 1], s1 = profile[k * 2 + 2], h1 = profile[k * 2 + 3];
            if (s1 - s0 < EPS) continue;
            List<float[]> poly = new ArrayList<>(List.of(new float[]{0, 0}, new float[]{1, 0}, new float[]{1, 1}, new float[]{0, 1}));
            for (float[] hp : halfPlanes) poly = clip(poly, hp[0], hp[1], hp[2]);
            poly = clip(poly, a, b, c - s0);
            poly = clip(poly, -a, -b, s1 - c);
            if (poly.size() < 3) continue;
            int n = poly.size();
            float[] h = new float[n];
            for (int i = 0; i < n; i++) {
                float s = a * poly.get(i)[0] + b * poly.get(i)[1] + c;
                h[i] = h0 + (h1 - h0) * Math.max(0, Math.min(1, (s - s0) / (s1 - s0)));
            }
            for (int i = 1; i + 1 < n; i++) {
                float[] top = new float[9];
                float[] bottom = new float[9];
                int[] idx = {0, i, i + 1};
                for (int t = 0; t < 3; t++) {
                    float[] p = poly.get(idx[t]);
                    put(axis, p[0], p[1], h[idx[t]], top, t * 3);
                    put(axis, p[0], p[1], 0, bottom, t * 3);
                }
                if (h[0] > EPS || h[i] > EPS || h[i + 1] > EPS) addOriented(top, up, solid);
                addOriented(bottom, down, solid);
            }
            for (int i = 0; i < n; i++) {
                int j = (i + 1) % n;
                float[] p = poly.get(i), q = poly.get(j);
                float sp = a * p[0] + b * p[1] + c, sq = a * q[0] + b * q[1] + c;
                // edges shared with the neighbouring strip get no wall
                if (k > 0 && Math.abs(sp - s0) < 1e-5f && Math.abs(sq - s0) < 1e-5f) continue;
                if (k < strips - 1 && Math.abs(sp - s1) < 1e-5f && Math.abs(sq - s1) < 1e-5f) continue;
                List<float[]> wall = new ArrayList<>();
                for (float[] w : new float[][]{{p[0], p[1], 0}, {q[0], q[1], 0}, {q[0], q[1], h[j]}, {p[0], p[1], h[i]}}) {
                    if (wall.isEmpty() || dist(wall.get(wall.size() - 1), w) > EPS) wall.add(w);
                }
                if (wall.size() > 1 && dist(wall.get(0), wall.get(wall.size() - 1)) <= EPS) wall.remove(wall.size() - 1);
                if (wall.size() < 3) continue;
                float[] quad = new float[wall.size() * 3];
                for (int w = 0; w < wall.size(); w++) put(axis, wall.get(w)[0], wall.get(w)[1], wall.get(w)[2], quad, w * 3);
                float[] out = new float[3];
                put(axis, q[1] - p[1], -(q[0] - p[0]), 0, out, 0);
                addOriented(quad, out, solid);
            }
        }
        return this;
    }

    private static float dist(float[] p, float[] q) {
        return Math.abs(p[0] - q[0]) + Math.abs(p[1] - q[1]) + Math.abs(p[2] - q[2]);
    }

    /** Keeps the part of a convex polygon where p*u + q*v + r >= 0. */
    private static List<float[]> clip(List<float[]> poly, float p, float q, float r) {
        List<float[]> out = new ArrayList<>();
        int n = poly.size();
        for (int i = 0; i < n; i++) {
            float[] cur = poly.get(i), next = poly.get((i + 1) % n);
            float fc = p * cur[0] + q * cur[1] + r, fn = p * next[0] + q * next[1] + r;
            boolean inC = fc >= -1e-6f, inN = fn >= -1e-6f;
            if (inC) out.add(cur);
            if (inC != inN) {
                float t = fc / (fc - fn);
                float[] x = {cur[0] + (next[0] - cur[0]) * t, cur[1] + (next[1] - cur[1]) * t};
                x[0] = snap(x[0]);
                x[1] = snap(x[1]);
                out.add(x);
            }
        }
        List<float[]> clean = new ArrayList<>();
        for (float[] v : out) {
            if (clean.isEmpty() || Math.abs(clean.get(clean.size() - 1)[0] - v[0]) + Math.abs(clean.get(clean.size() - 1)[1] - v[1]) > 1e-6f) clean.add(v);
        }
        if (clean.size() > 1 && Math.abs(clean.get(0)[0] - clean.get(clean.size() - 1)[0]) + Math.abs(clean.get(0)[1] - clean.get(clean.size() - 1)[1]) <= 1e-6f) {
            clean.remove(clean.size() - 1);
        }
        return clean;
    }

    private static long edgeKey(int a, int b) {
        return a < b ? ((long) a << 32) | b : ((long) b << 32) | a;
    }

    private static float[] triPoint(int[] t, int n, float wb, float wc) {
        float wa = 1 - wb - wc;
        float u = 0, v = 0;
        float[] w = {wa, wb, wc};
        for (int k = 0; k < 3; k++) {
            u += w[k] * (t[k] / (n + 1)) / (float) n;
            v += w[k] * (t[k] % (n + 1)) / (float) n;
        }
        return new float[]{u, v};
    }

    private static float splitScore(int[][] split, int n, float[][] ft, float[][] fb, Field top, Field bottom, Region region) {
        float score = 0;
        float[][] weights = {{1 / 3f, 1 / 3f}, {0.2f, 0.2f}, {0.6f, 0.2f}, {0.2f, 0.6f}};
        for (int[] t : split) {
            float[] cen = triPoint(t, n, 1 / 3f, 1 / 3f);
            boolean inside = region.contains(cen[0], cen[1]);
            for (float[] w : weights) {
                float[] pt = triPoint(t, n, w[0], w[1]);
                if (region.contains(pt[0], pt[1]) != inside) score += 100;
                float wa = 1 - w[0] - w[1];
                float it = 0, ib = 0;
                float[] ws = {wa, w[0], w[1]};
                for (int k = 0; k < 3; k++) {
                    it += ws[k] * ft[t[k] / (n + 1)][t[k] % (n + 1)];
                    ib += ws[k] * fb[t[k] / (n + 1)][t[k] % (n + 1)];
                }
                float tt = top.at(pt[0], pt[1]);
                score += Math.abs(tt - it) + Math.abs(Math.min(bottom.at(pt[0], pt[1]), tt) - ib);
            }
        }
        return score;
    }

    /** Clips a 2D polygon to the unit square (Sutherland-Hodgman). */
    public static float[] clipUnit(float... poly) {
        float[] p = poly;
        // each edge: component index, bound, keep side (+1 keep >= bound, -1 keep <= bound)
        int[][] planes = {{0, 0, 1}, {0, 1, -1}, {1, 0, 1}, {1, 1, -1}};
        for (int[] pl : planes) {
            int c = pl[0];
            float bound = pl[1];
            int side = pl[2];
            List<Float> out = new ArrayList<>();
            int n = p.length / 2;
            for (int i = 0; i < n; i++) {
                float ax = p[i * 2], ay = p[i * 2 + 1];
                float bx = p[((i + 1) % n) * 2], by = p[((i + 1) % n) * 2 + 1];
                float av = (c == 0 ? ax : ay) - bound, bv = (c == 0 ? bx : by) - bound;
                boolean ain = av * side >= -EPS, bin = bv * side >= -EPS;
                if (ain) {
                    out.add(ax);
                    out.add(ay);
                }
                if (ain != bin) {
                    float t = av / (av - bv);
                    out.add(ax + (bx - ax) * t);
                    out.add(ay + (by - ay) * t);
                }
            }
            p = new float[out.size()];
            for (int i = 0; i < p.length; i++) p[i] = out.get(i);
            if (p.length < 6) return new float[0];
        }
        return p;
    }

    // ---- internals -------------------------------------------------------------------

    private static float snap(float v) {
        float r = Math.round(v * 16f) / 16f;
        return Math.abs(r - v) < 1e-4f ? r : v;
    }

    private static void put(Axis axis, float a, float b, float c, float[] out, int at) {
        switch (axis) {
            case X -> { out[at] = c; out[at + 1] = b; out[at + 2] = a; }
            case Z -> { out[at] = a; out[at + 1] = b; out[at + 2] = c; }
            case Y -> { out[at] = a; out[at + 1] = c; out[at + 2] = b; }
        }
    }

    private void addOriented(float[] poly, float[] outward, int solid) {
        Face face = new Face(poly, solid);
        float[] n = face.normal();
        float len = (float) Math.sqrt(n[0] * n[0] + n[1] * n[1] + n[2] * n[2]);
        if (len < EPS) {
            return; // degenerate
        }
        float dot = n[0] * outward[0] + n[1] * outward[1] + n[2] * outward[2];
        if (dot < 0) {
            int c = poly.length / 3;
            float[] rev = new float[poly.length];
            for (int i = 0; i < c; i++) {
                System.arraycopy(poly, ((c - i) % c) * 3, rev, i * 3, 3);
            }
            face = new Face(rev, solid);
        }
        faces.add(face);
    }

    private static float[] withoutDuplicates(float[] p) {
        List<Float> out = new ArrayList<>();
        int n = p.length / 2;
        for (int i = 0; i < n; i++) {
            int j = (i + 1) % n;
            if (Math.abs(p[i * 2] - p[j * 2]) < EPS && Math.abs(p[i * 2 + 1] - p[j * 2 + 1]) < EPS) {
                continue;
            }
            out.add(p[i * 2]);
            out.add(p[i * 2 + 1]);
        }
        float[] r = new float[out.size()];
        for (int i = 0; i < r.length; i++) r[i] = out.get(i);
        return r;
    }

    private static float signedArea(float[] p) {
        int n = p.length / 2;
        float s = 0;
        for (int i = 0; i < n; i++) {
            int j = (i + 1) % n;
            s += p[i * 2] * p[j * 2 + 1] - p[j * 2] * p[i * 2 + 1];
        }
        return s / 2f;
    }

    private static float[] reversed(float[] p) {
        int n = p.length / 2;
        float[] r = new float[p.length];
        for (int i = 0; i < n; i++) {
            r[i * 2] = p[(n - 1 - i) * 2];
            r[i * 2 + 1] = p[(n - 1 - i) * 2 + 1];
        }
        return r;
    }

    /** Ear clipping for a counter-clockwise simple polygon. */
    private static List<int[]> triangulate(float[] p) {
        int n = p.length / 2;
        List<Integer> idx = new ArrayList<>();
        for (int i = 0; i < n; i++) idx.add(i);
        List<int[]> tris = new ArrayList<>();
        int guard = 0;
        while (idx.size() > 3 && guard++ < 10000) {
            boolean clipped = false;
            for (int k = 0; k < idx.size(); k++) {
                int i0 = idx.get((k + idx.size() - 1) % idx.size());
                int i1 = idx.get(k);
                int i2 = idx.get((k + 1) % idx.size());
                if (cross(p, i0, i1, i2) <= EPS) {
                    continue; // reflex or flat corner
                }
                boolean empty = true;
                for (int other : idx) {
                    if (other == i0 || other == i1 || other == i2) continue;
                    if (inTriangle(p, other, i0, i1, i2)) {
                        empty = false;
                        break;
                    }
                }
                if (empty) {
                    tris.add(new int[]{i0, i1, i2});
                    idx.remove(k);
                    clipped = true;
                    break;
                }
            }
            if (!clipped) {
                // drop a collinear point and continue
                for (int k = 0; k < idx.size(); k++) {
                    int i0 = idx.get((k + idx.size() - 1) % idx.size());
                    int i1 = idx.get(k);
                    int i2 = idx.get((k + 1) % idx.size());
                    if (Math.abs(cross(p, i0, i1, i2)) <= EPS) {
                        idx.remove(k);
                        clipped = true;
                        break;
                    }
                }
                if (!clipped) break;
            }
        }
        if (idx.size() == 3) {
            tris.add(new int[]{idx.get(0), idx.get(1), idx.get(2)});
        }
        return tris;
    }

    private static float cross(float[] p, int a, int b, int c) {
        return (p[b * 2] - p[a * 2]) * (p[c * 2 + 1] - p[a * 2 + 1]) - (p[b * 2 + 1] - p[a * 2 + 1]) * (p[c * 2] - p[a * 2]);
    }

    private static boolean inTriangle(float[] p, int q, int a, int b, int c) {
        return cross(p, a, b, q) >= -EPS && cross(p, b, c, q) >= -EPS && cross(p, c, a, q) >= -EPS
                && !(same(p, q, a) || same(p, q, b) || same(p, q, c));
    }

    private static boolean same(float[] p, int i, int j) {
        return Math.abs(p[i * 2] - p[j * 2]) < EPS && Math.abs(p[i * 2 + 1] - p[j * 2 + 1]) < EPS;
    }
}
