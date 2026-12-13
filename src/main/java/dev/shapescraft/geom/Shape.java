package dev.shapescraft.geom;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A decorative shape: an id, a mesh in the default orientation and how many pieces one
 * block of material yields at the Shaping Table.
 */
public final class Shape {
    private final String id;
    private final ShapeCategory category;
    private final int yield;
    private final Mesh mesh;
    private final Mesh[] oriented = new Mesh[Orientation.COUNT];
    private final Map<Integer, VoxelShape> collision = new ConcurrentHashMap<>();
    private volatile OutlineEdges.Outline outline;
    private final OutlineEdges.Outline[] orientedOutline = new OutlineEdges.Outline[Orientation.COUNT];

    public Shape(String id, ShapeCategory category, int yield, Mesh mesh) {
        this.id = id;
        this.category = category;
        this.yield = yield;
        this.mesh = mesh;
    }

    public String id() {
        return id;
    }

    public ShapeCategory category() {
        return category;
    }

    public int yield() {
        return yield;
    }

    public String translationKey() {
        return "shape.shapescraft." + id;
    }

    public Mesh mesh(Orientation o) {
        int i = o.index();
        Mesh m = oriented[i];
        if (m == null) {
            m = mesh.transform(o);
            oriented[i] = m;
        }
        return m;
    }

    /** The visible outline of the shape, computed once and then turned for each orientation. */
    public OutlineEdges.Outline outline(Orientation o) {
        int i = o.index();
        OutlineEdges.Outline cached = orientedOutline[i];
        if (cached == null) {
            cached = baseOutline().transform(o);
            orientedOutline[i] = cached;
        }
        return cached;
    }

    /** Whether {@link #outline} can answer without a noticeable pause. */
    public boolean outlineReady() {
        return outline != null;
    }

    private OutlineEdges.Outline baseOutline() {
        OutlineEdges.Outline base = outline;
        if (base == null) {
            base = OutlineEdges.compute(mesh);
            outline = base;
        }
        return base;
    }

    public VoxelShape collision(Orientation o) {
        return collision.computeIfAbsent(o.index(), i -> Voxelizer.voxelize(mesh(o)));
    }
}
