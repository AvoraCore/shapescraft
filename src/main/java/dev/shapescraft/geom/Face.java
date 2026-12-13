package dev.shapescraft.geom;

/**
 * A convex planar face with three or four corners, stored counter-clockwise when
 * seen from outside the solid. Coordinates are in block space (0..1).
 */
public record Face(float[] xyz, int solid) {
    public int corners() {
        return xyz.length / 3;
    }

    public float x(int i) { return xyz[i * 3]; }
    public float y(int i) { return xyz[i * 3 + 1]; }
    public float z(int i) { return xyz[i * 3 + 2]; }

    /** Newell normal, not normalised. */
    public float[] normal() {
        float nx = 0, ny = 0, nz = 0;
        int n = corners();
        for (int i = 0; i < n; i++) {
            int j = (i + 1) % n;
            nx += (y(i) - y(j)) * (z(i) + z(j));
            ny += (z(i) - z(j)) * (x(i) + x(j));
            nz += (x(i) - x(j)) * (y(i) + y(j));
        }
        return new float[]{nx, ny, nz};
    }
}
