package dev.shapescraft.client;

import dev.shapescraft.geom.CurvedUV;
import dev.shapescraft.geom.Face;
import dev.shapescraft.geom.Mesh;
import dev.shapescraft.geom.Orientation;
import dev.shapescraft.geom.SmoothNormals;
import dev.shapescraft.item.ShapeData;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.fabric.api.renderer.v1.Renderer;
import net.fabricmc.fabric.api.renderer.v1.RendererAccess;
import net.fabricmc.fabric.api.renderer.v1.material.BlendMode;
import net.fabricmc.fabric.api.renderer.v1.material.RenderMaterial;
import net.fabricmc.fabric.api.renderer.v1.mesh.MeshBuilder;
import net.fabricmc.fabric.api.renderer.v1.mesh.QuadEmitter;
import net.fabricmc.fabric.api.util.TriState;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;

/** Turns shape meshes into Fabric render meshes textured with a material, with caching. */
public final class ShapeQuads {
    public static final Orientation ITEM_ORIENTATION = new Orientation(Direction.EAST, false);
    private static final int MAX_CACHE = 8192;
    private static final float EPS = 1e-4f;

    private record PartKey(ShapeData data, int orientation) {
    }

    private record MaterialKey(RenderType layer, boolean shade, boolean ao) {
    }

    private static final Map<PartKey, net.fabricmc.fabric.api.renderer.v1.mesh.Mesh> BLOCKS = new ConcurrentHashMap<>();
    private static final Map<ShapeData, net.fabricmc.fabric.api.renderer.v1.mesh.Mesh> ITEMS = new ConcurrentHashMap<>();
    private static final Map<MaterialKey, RenderMaterial> MATERIALS = new ConcurrentHashMap<>();

    private ShapeQuads() {
    }

    public static void clearCache() {
        BLOCKS.clear();
        ITEMS.clear();
        MATERIALS.clear();
    }

    private static Renderer renderer() {
        return RendererAccess.INSTANCE.getRenderer();
    }

    private static RenderMaterial material(FaceMaterial m) {
        return MATERIALS.computeIfAbsent(new MaterialKey(m.layer(), m.shade(), m.ambientOcclusion()),
                k -> renderer().materialFinder()
                        .blendMode(BlendMode.fromRenderLayer(k.layer()))
                        .disableDiffuse(!k.shade())
                        .ambientOcclusion(k.ao() ? TriState.DEFAULT : TriState.FALSE)
                        .find());
    }

    /** The mesh of a placed piece, e.g. solid dirt plus a cutout grass overlay. */
    public static net.fabricmc.fabric.api.renderer.v1.mesh.Mesh block(ShapeData data, Orientation orientation) {
        if (BLOCKS.size() > MAX_CACHE) BLOCKS.clear();
        return BLOCKS.computeIfAbsent(new PartKey(data, orientation.index()),
                key -> build(data, data.shape().mesh(orientation), false));
    }

    public static net.fabricmc.fabric.api.renderer.v1.mesh.Mesh item(ShapeData data) {
        if (ITEMS.size() > MAX_CACHE) ITEMS.clear();
        return ITEMS.computeIfAbsent(data, d -> build(d, d.shape().mesh(ITEM_ORIENTATION), true));
    }

    private static net.fabricmc.fabric.api.renderer.v1.mesh.Mesh build(ShapeData data, Mesh mesh, boolean item) {
        MaterialFaces faces = MaterialFaces.of(data.material());
        MeshBuilder builder = renderer().meshBuilder();
        QuadEmitter emitter = builder.getEmitter();
        float[][] smooth = SmoothNormals.compute(mesh);
        float[][] wrapped = CurvedUV.compute(mesh, smooth);
        List<Face> list = mesh.faces();
        for (int f = 0; f < list.size(); f++) {
            Face face = list.get(f);
            Direction cull = item ? null : cullDirection(face);
            for (FaceMaterial layer : faces.layers(dominant(face.normal()))) {
                emit(emitter, face, layer, smooth[f], wrapped[f], item, cull);
            }
        }
        return builder.build();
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
     * Emits one face. On curved surfaces each corner gets its smoothed normal; block quads
     * also carry the matching brightness in their vertex colour (with direction shading and
     * block AO switched off), while item quads keep shading on so the item lighting reads the
     * smoothed normals instead.
     */
    private static void emit(QuadEmitter out, Face face, FaceMaterial info, float[] smooth, float[] wrapped,
                             boolean item, Direction cull) {
        Direction dir = dominant(face.normal());
        TextureAtlasSprite sprite = info.sprite();
        boolean curvedBlock = smooth != null && !item;
        FaceMaterial m = curvedBlock ? info.curved() : info;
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
            float nx, ny, nz;
            if (smooth != null) {
                nx = smooth[k * 3]; ny = smooth[k * 3 + 1]; nz = smooth[k * 3 + 2];
            } else {
                nx = n[0] / nl; ny = n[1] / nl; nz = n[2] / nl;
            }
            int color = curvedBlock ? gray(directionalShade(nx, ny, nz)) : 0xFFFFFFFF;
            out.pos(i, x, y, z);
            out.color(i, color);
            out.uv(i, sprite.getU0() + (sprite.getU1() - sprite.getU0()) * clamp(u), sprite.getV0() + (sprite.getV1() - sprite.getV0()) * clamp(v));
            out.normal(i, nx, ny, nz);
        }
        out.nominalFace(dir);
        out.cullFace(cull);
        out.colorIndex(m.tintIndex());
        out.material(material(m));
        out.emit();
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
