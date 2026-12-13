package dev.shapescraft.geom;

import java.util.ArrayList;
import java.util.List;

/**
 * An immutable list of faces grouped into closed solids. Solids may overlap; a point
 * is inside the mesh when it is inside at least one solid.
 */
public final class Mesh {
    private final List<Face> faces;
    private final int solids;

    Mesh(List<Face> faces, int solids) {
        this.faces = List.copyOf(faces);
        this.solids = solids;
    }

    public List<Face> faces() {
        return faces;
    }

    public int solids() {
        return solids;
    }

    /** Returns a copy with every corner transformed; winding is reversed when the transform mirrors. */
    public Mesh transform(Orientation o) {
        List<Face> out = new ArrayList<>(faces.size());
        for (Face f : faces) {
            int n = f.corners();
            float[] src = f.xyz();
            float[] dst = new float[src.length];
            for (int i = 0; i < n; i++) {
                int k = o.mirrors() ? (n - i) % n : i;
                o.apply(src[i * 3], src[i * 3 + 1], src[i * 3 + 2], dst, k * 3);
            }
            out.add(new Face(dst, f.solid()));
        }
        return new Mesh(out, solids);
    }
}
