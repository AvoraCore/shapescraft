package dev.shapescraft.client;

import dev.shapescraft.geom.Face;
import dev.shapescraft.geom.Mesh;

/**
 * Draws a shape as a small "blueprint" picture: a software rasteriser with a depth buffer,
 * upward faces in coral red, walls in blue, and dark ink lines along the silhouette and creases.
 * Pure Java so it can be tried outside the game.
 */
public final class IconRasterizer {
    private static final int SUPERSAMPLE = 3;
    // view direction towards the viewer: front (+Z) and right (+X) side, from above
    private static final float[] VIEW = unit(0.62f, 0.68f, 1f);
    private static final float[] RIGHT = unit(VIEW[2], 0, -VIEW[0]);
    private static final float[] UP = cross(VIEW, RIGHT);
    private static final float[] LIGHT = unit(0.35f, 1f, 0.55f);

    private static final int[] TOP = {232, 84, 72};
    private static final int[] SIDE = {70, 138, 226};
    private static final int[] UNDER = {150, 48, 52};
    private static final int INK = 0x1C2E5C;

    private IconRasterizer() {
    }

    /** Renders the mesh into a {@code size}×{@code size} ARGB picture with a transparent background. */
    public static int[] render(Mesh mesh, int size) {
        int s = size * SUPERSAMPLE;
        float[] depth = new float[s * s];
        int[] color = new int[s * s];
        int[] face = new int[s * s];
        java.util.Arrays.fill(depth, Float.NEGATIVE_INFINITY);
        java.util.Arrays.fill(face, -1);

        // one scale for every shape, so a full block always fills the same area
        float min = Float.MAX_VALUE, max = -Float.MAX_VALUE;
        float minY = Float.MAX_VALUE, maxY = -Float.MAX_VALUE;
        for (int c = 0; c < 8; c++) {
            float x = (c & 1) - 0.5f, y = ((c >> 1) & 1) - 0.5f, z = ((c >> 2) & 1) - 0.5f;
            float sx = x * RIGHT[0] + y * RIGHT[1] + z * RIGHT[2];
            float sy = x * UP[0] + y * UP[1] + z * UP[2];
            min = Math.min(min, sx);
            max = Math.max(max, sx);
            minY = Math.min(minY, sy);
            maxY = Math.max(maxY, sy);
        }
        float scale = s * 0.92f / Math.max(max - min, maxY - minY);
        float half = s / 2f;

        int index = 0;
        float[] px = new float[3], py = new float[3], pz = new float[3];
        for (Face f : mesh.faces()) {
            float[] n = f.normal();
            float len = (float) Math.sqrt(n[0] * n[0] + n[1] * n[1] + n[2] * n[2]);
            if (len < 1e-7f) {
                index++;
                continue;
            }
            float nx = n[0] / len, ny = n[1] / len, nz = n[2] / len;
            if (nx * VIEW[0] + ny * VIEW[1] + nz * VIEW[2] < 0) {
                // a back face only shows through thin sheets; shade it as seen from this side
                nx = -nx;
                ny = -ny;
                nz = -nz;
            }
            int rgb = shade(nx, ny, nz);
            int corners = f.corners();
            for (int t = 1; t + 1 < corners; t++) {
                int[] ids = {0, t, t + 1};
                for (int k = 0; k < 3; k++) {
                    float x = f.x(ids[k]) - 0.5f, y = f.y(ids[k]) - 0.5f, z = f.z(ids[k]) - 0.5f;
                    px[k] = half + scale * (x * RIGHT[0] + y * RIGHT[1] + z * RIGHT[2]);
                    py[k] = half - scale * (x * UP[0] + y * UP[1] + z * UP[2]);
                    pz[k] = x * VIEW[0] + y * VIEW[1] + z * VIEW[2];
                }
                triangle(px, py, pz, s, depth, color, face, rgb, index);
            }
            index++;
        }

        // ink: covered pixels next to empty space or next to a face turned differently
        boolean[] ink = new boolean[s * s];
        float[][] normals = normals(mesh);
        for (int y = 0; y < s; y++) {
            for (int x = 0; x < s; x++) {
                int i = y * s + x;
                if (face[i] < 0) continue;
                ink[i] = differs(face, depth, normals, s, i, x + 1, y) || differs(face, depth, normals, s, i, x, y + 1)
                        || differs(face, depth, normals, s, i, x - 1, y) || differs(face, depth, normals, s, i, x, y - 1);
            }
        }

        int[] out = new int[size * size];
        int samples = SUPERSAMPLE * SUPERSAMPLE;
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                int a = 0, r = 0, g = 0, b = 0;
                for (int dy = 0; dy < SUPERSAMPLE; dy++) {
                    for (int dx = 0; dx < SUPERSAMPLE; dx++) {
                        int i = (y * SUPERSAMPLE + dy) * s + x * SUPERSAMPLE + dx;
                        if (face[i] < 0) continue;
                        int c = ink[i] ? INK : color[i];
                        a++;
                        r += (c >> 16) & 255;
                        g += (c >> 8) & 255;
                        b += c & 255;
                    }
                }
                if (a > 0) {
                    out[y * size + x] = ((a * 255 / samples) << 24) | ((r / a) << 16) | ((g / a) << 8) | (b / a);
                }
            }
        }
        return out;
    }

    private static boolean differs(int[] face, float[] depth, float[][] normals, int s, int i, int x, int y) {
        if (x < 0 || y < 0 || x >= s || y >= s) return true;
        int j = y * s + x;
        if (face[j] < 0) return true;
        if (face[j] == face[i]) return false;
        // only the nearer pixel of a depth step gets ink, so lines stay one sample wide there
        if (Math.abs(depth[i] - depth[j]) > 0.04f) return depth[i] > depth[j];
        float[] a = normals[face[i]], b = normals[face[j]];
        return a[0] * b[0] + a[1] * b[1] + a[2] * b[2] < 0.9f;
    }

    private static float[][] normals(Mesh mesh) {
        float[][] out = new float[mesh.faces().size()][];
        int i = 0;
        for (Face f : mesh.faces()) {
            float[] n = f.normal();
            float len = (float) Math.sqrt(n[0] * n[0] + n[1] * n[1] + n[2] * n[2]);
            out[i++] = len < 1e-7f ? new float[]{0, 0, 0} : new float[]{n[0] / len, n[1] / len, n[2] / len};
        }
        return out;
    }

    private static int shade(float nx, float ny, float nz) {
        int[] base;
        float[] mix;
        if (ny < -0.3f) {
            base = UNDER;
            mix = null;
        } else {
            float t = Math.max(0, Math.min(1, (ny - 0.2f) / 0.12f));
            mix = new float[]{
                    SIDE[0] + (TOP[0] - SIDE[0]) * t,
                    SIDE[1] + (TOP[1] - SIDE[1]) * t,
                    SIDE[2] + (TOP[2] - SIDE[2]) * t};
            base = null;
        }
        float light = 0.62f + 0.38f * Math.max(0, nx * LIGHT[0] + ny * LIGHT[1] + nz * LIGHT[2]);
        float r = (mix != null ? mix[0] : base[0]) * light;
        float g = (mix != null ? mix[1] : base[1]) * light;
        float b = (mix != null ? mix[2] : base[2]) * light;
        return (clamp(r) << 16) | (clamp(g) << 8) | clamp(b);
    }

    private static int clamp(float v) {
        return Math.max(0, Math.min(255, Math.round(v)));
    }

    private static void triangle(float[] px, float[] py, float[] pz, int s, float[] depth, int[] color, int[] face,
                                 int rgb, int id) {
        float area = (px[1] - px[0]) * (py[2] - py[0]) - (px[2] - px[0]) * (py[1] - py[0]);
        if (Math.abs(area) < 1e-6f) return;
        int x0 = Math.max(0, (int) Math.floor(Math.min(px[0], Math.min(px[1], px[2]))));
        int x1 = Math.min(s - 1, (int) Math.ceil(Math.max(px[0], Math.max(px[1], px[2]))));
        int y0 = Math.max(0, (int) Math.floor(Math.min(py[0], Math.min(py[1], py[2]))));
        int y1 = Math.min(s - 1, (int) Math.ceil(Math.max(py[0], Math.max(py[1], py[2]))));
        for (int y = y0; y <= y1; y++) {
            float cy = y + 0.5f;
            for (int x = x0; x <= x1; x++) {
                float cx = x + 0.5f;
                float w0 = ((px[1] - cx) * (py[2] - cy) - (px[2] - cx) * (py[1] - cy)) / area;
                float w1 = ((px[2] - cx) * (py[0] - cy) - (px[0] - cx) * (py[2] - cy)) / area;
                float w2 = 1 - w0 - w1;
                if (w0 < -1e-4f || w1 < -1e-4f || w2 < -1e-4f) continue;
                float z = w0 * pz[0] + w1 * pz[1] + w2 * pz[2];
                int i = y * s + x;
                if (z > depth[i] + 1e-5f) {
                    depth[i] = z;
                    color[i] = rgb;
                    face[i] = id;
                }
            }
        }
    }

    private static float[] unit(float x, float y, float z) {
        float l = (float) Math.sqrt(x * x + y * y + z * z);
        return new float[]{x / l, y / l, z / l};
    }

    private static float[] cross(float[] a, float[] b) {
        return unit(a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]);
    }
}
