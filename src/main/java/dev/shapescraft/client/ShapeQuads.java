package dev.shapescraft.client;

import dev.shapescraft.geom.CurvedUV;
import dev.shapescraft.geom.Face;
import dev.shapescraft.geom.Mesh;
import dev.shapescraft.geom.Orientation;
import dev.shapescraft.geom.SmoothNormals;
import dev.shapescraft.item.ShapeData;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.fabric.api.renderer.v1.Renderer;
import net.fabricmc.fabric.api.renderer.v1.material.BlendMode;
import net.fabricmc.fabric.api.renderer.v1.material.RenderMaterial;
import net.fabricmc.fabric.api.renderer.v1.mesh.MutableMesh;
import net.fabricmc.fabric.api.renderer.v1.mesh.QuadEmitter;
import net.minecraft.client.renderer.RenderType;
import net.fabricmc.fabric.api.util.TriState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import org.joml.Vector3f;

/** Turns shape meshes into Fabric render meshes textured with a material, with caching. */
public final class ShapeQuads {
    public static final Orientation ITEM_ORIENTATION = new Orientation(Direction.EAST, false);
    private static final int MAX_CACHE = 8192;
    private static final float EPS = 1e-4f;

    private record PartKey(ShapeData data, int orientation) {
    }

    /** The quads of one piece, plus whether any of them is translucent. */
    public record Geometry(net.fabricmc.fabric.api.renderer.v1.mesh.Mesh mesh, boolean translucent, Vector3f[] extents) {
    }

    private static final Map<PartKey, Geometry> PARTS = new ConcurrentHashMap<>();
    private static final Map<ShapeData, Geometry> ITEMS = new ConcurrentHashMap<>();

    private ShapeQuads() {
    }

    public static void clearCache() {
        PARTS.clear();
        ITEMS.clear();
    }

    public static Geometry part(ShapeData data, Orientation orientation) {
        if (PARTS.size() > MAX_CACHE) PARTS.clear();
        return PARTS.computeIfAbsent(new PartKey(data, orientation.index()),
                key -> build(data, data.shape().mesh(orientation), false));
    }

    public static Geometry item(ShapeData data) {
        if (ITEMS.size() > MAX_CACHE) ITEMS.clear();
        return ITEMS.computeIfAbsent(data, d -> build(d, d.shape().mesh(ITEM_ORIENTATION), true));
    }

    private static Geometry build(ShapeData data, Mesh mesh, boolean item) {
        MaterialFaces faces = MaterialFaces.of(data.material());
        MutableMesh out = Renderer.get().mutableMesh();
        QuadEmitter emitter = out.emitter();
        Set<Vector3f> extents = item ? new HashSet<>() : null;
        boolean translucent = false;
        float[][] smooth = SmoothNormals.compute(mesh);
        float[][] wrapped = CurvedUV.compute(mesh, smooth);
        List<Face> list = mesh.faces();
        for (int f = 0; f < list.size(); f++) {
            Face face = list.get(f);
            Direction cull = item ? null : cullDirection(face);
            for (FaceMaterial layer : faces.layers(dominant(face.normal()))) {
                emit(emitter, face, layer, smooth[f], wrapped[f], cull);
                translucent |= layer.layer() == RenderType.translucent();
            }
            if (extents != null) {
                for (int i = 0; i < face.corners(); i++) extents.add(new Vector3f(face.x(i), face.y(i), face.z(i)));
            }
        }
        Vector3f[] ext = extents == null ? new Vector3f[0] : extents.toArray(Vector3f[]::new);
        return new Geometry(out.immutableCopy(), translucent, ext);
    }

    /** Nearest axis direction of a face; ties go to up/down so slopes use top textures. */
    static Direction dominant(float[] n) {
        float ax = Math.abs(n[0]), ay = Math.abs(n[1]), az = Math.abs(n[2]);
        if (ay + EPS >= ax && ay + EPS >= az) return n[1] >= 0 ? Direction.UP : Direction.DOWN;
        if (ax >= az) return n[0] >= 0 ? Direction.EAST : Direction.WEST;
        return n[2] >= 0 ? Direction.SOUTH : Direction.NORTH;
    }

    private static Direction cullDirection(Face face) {
        float[] n = face.normal();
        Direction dir = dominant(n);
        float len = (float) Math.sqrt(n[0] * n[0] + n[1] * n[1] + n[2] * n[2]);
        float along = Math.abs(n[dir.getAxis().choose(0, 1, 2)]) / len;
        if (along < 1 - EPS) return null;
        float plane = dir.getAxisDirection() == Direction.AxisDirection.POSITIVE ? 1 : 0;
        for (int i = 0; i < face.corners(); i++) {
            float c = switch (dir.getAxis()) {
                case X -> face.x(i);
                case Y -> face.y(i);
                case Z -> face.z(i);
            };
            if (Math.abs(c - plane) > EPS) return null;
        }
        return dir;
    }


    /**
     * Emits one face. On curved surfaces each corner is lit by its smoothed normal instead of the
     * whole facet by its nearest axis, which would give visible bands; direction shading and block
     * AO are left out there for the same reason.
     */
    private static void emit(QuadEmitter out, Face face, FaceMaterial info, float[] smooth, float[] wrapped,
                             Direction cull) {
        Direction dir = dominant(face.normal());
        TextureAtlasSprite sprite = info.sprite();
        float[] n = face.normal();
        float nl = (float) Math.sqrt(n[0] * n[0] + n[1] * n[1] + n[2] * n[2]);
        int corners = face.corners();
        for (int i = 0; i < 4; i++) {
            int k = Math.min(i, corners - 1);
            float x = face.x(k), y = face.y(k), z = face.z(k);
            float u, v;
            switch (dir) {
                case DOWN -> { u = x; v = 1 - z; }
                case UP -> { u = x; v = z; }
                case NORTH -> { u = 1 - x; v = 1 - y; }
                case SOUTH -> { u = x; v = 1 - y; }
                case WEST -> { u = z; v = 1 - y; }
                default -> { u = 1 - z; v = 1 - y; }
            }
            if (wrapped != null) {
                u = wrapped[k * 2];
                v = wrapped[k * 2 + 1];
            }
            out.pos(i, x, y, z);
            out.uv(i, sprite.getU(clamp(u)), sprite.getV(clamp(v)));
            if (smooth != null) {
                float nx = smooth[k * 3], ny = smooth[k * 3 + 1], nz = smooth[k * 3 + 2];
                out.normal(i, nx, ny, nz);
                out.color(i, gray(directionalShade(nx, ny, nz)));
            } else {
                out.normal(i, n[0] / nl, n[1] / nl, n[2] / nl);
                out.color(i, 0xFFFFFFFF);
            }
        }
        out.nominalFace(dir);
        out.cullFace(cull);
        out.tintIndex(info.tintIndex());
        boolean curved = smooth != null;
        out.material(material(info.layer(), info.lightEmission() >= 15, !curved && info.shade(), !curved && info.ambientOcclusion()));
        out.emit();
    }

    private record MaterialKey(RenderType layer, boolean emissive, boolean shade, boolean ao) {
    }

    private static final Map<MaterialKey, RenderMaterial> MATERIALS = new ConcurrentHashMap<>();

    private static RenderMaterial material(RenderType layer, boolean emissive, boolean shade, boolean ao) {
        return MATERIALS.computeIfAbsent(new MaterialKey(layer, emissive, shade, ao),
                k -> Renderer.get().materialFinder()
                        .blendMode(BlendMode.fromRenderLayer(k.layer()))
                        .emissive(k.emissive())
                        .disableDiffuse(!k.shade())
                        .ambientOcclusion(k.ao() ? TriState.DEFAULT : TriState.FALSE)
                        .find());
    }

    /** Minecraft's brightness for the six block sides, blended by how much the normal faces each. */
    static float directionalShade(float nx, float ny, float nz) {
        return nx * nx * 0.6f + nz * nz * 0.8f + ny * ny * (ny > 0 ? 1.0f : 0.5f);
    }

    private static int gray(float shade) {
        int g = Math.max(0, Math.min(255, Math.round(shade * 255)));
        return 0xFF000000 | g << 16 | g << 8 | g;
    }

    private static float clamp(float f) {
        return f < 0 ? 0 : (f > 1 ? 1 : f);
    }
}
