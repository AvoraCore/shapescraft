package dev.shapescraft.client;

import dev.shapescraft.geom.CurvedUV;
import dev.shapescraft.geom.Face;
import dev.shapescraft.geom.Mesh;
import dev.shapescraft.geom.Orientation;
import dev.shapescraft.geom.SmoothNormals;
import dev.shapescraft.item.ShapeData;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.model.geom.builders.UVPair;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BlockModelPart;
import net.minecraft.client.renderer.block.model.SimpleModelWrapper;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.QuadCollection;
import net.minecraft.core.Direction;
import net.neoforged.neoforge.client.model.quad.BakedColors;
import net.neoforged.neoforge.client.model.quad.BakedNormals;
import org.joml.Vector3f;
import org.joml.Vector3fc;

/** Turns shape meshes into baked quads textured with a material, with caching. */
public final class ShapeQuads {
    public static final Orientation ITEM_ORIENTATION = new Orientation(Direction.EAST, false);
    private static final int MAX_CACHE = 8192;
    private static final float EPS = 1e-4f;

    private record PartKey(ShapeData data, int orientation) {
    }

    /** Item quads plus whether any of them needs translucent rendering. */
    public record ItemGeometry(List<BakedQuad> quads, Vector3fc[] extents, boolean translucent) {
    }

    private static final Map<PartKey, List<BlockModelPart>> PARTS = new ConcurrentHashMap<>();
    private static final Map<ShapeData, ItemGeometry> ITEMS = new ConcurrentHashMap<>();

    private ShapeQuads() {
    }

    public static void clearCache() {
        PARTS.clear();
        ITEMS.clear();
    }

    /** One model part per render layer the material uses, e.g. solid dirt plus a cutout grass overlay. */
    public static List<BlockModelPart> parts(ShapeData data, Orientation orientation) {
        if (PARTS.size() > MAX_CACHE) PARTS.clear();
        return PARTS.computeIfAbsent(new PartKey(data, orientation.index()), key -> {
            MaterialFaces faces = MaterialFaces.of(data.material());
            Map<ChunkSectionLayer, QuadCollection.Builder> builders = new EnumMap<>(ChunkSectionLayer.class);
            Mesh mesh = data.shape().mesh(orientation);
            float[][] smooth = SmoothNormals.compute(mesh);
            float[][] wrapped = CurvedUV.compute(mesh, smooth);
            List<Face> list = mesh.faces();
            for (int f = 0; f < list.size(); f++) {
                Face face = list.get(f);
                Direction cull = cullDirection(face);
                for (FaceMaterial layer : faces.layers(dominant(face.normal()))) {
                    BakedQuad quad = bake(face, layer, smooth[f], wrapped[f]);
                    QuadCollection.Builder builder = builders.computeIfAbsent(layer.layer(), l -> new QuadCollection.Builder());
                    if (cull != null) builder.addCulledFace(cull, quad);
                    else builder.addUnculledFace(quad);
                }
            }
            List<BlockModelPart> parts = new ArrayList<>();
            builders.forEach((layer, builder) -> parts.add(new SimpleModelWrapper(builder.build(), true, faces.particle(), layer)));
            return List.copyOf(parts);
        });
    }

    public static ItemGeometry item(ShapeData data) {
        if (ITEMS.size() > MAX_CACHE) ITEMS.clear();
        return ITEMS.computeIfAbsent(data, d -> {
            MaterialFaces faces = MaterialFaces.of(d.material());
            Mesh mesh = d.shape().mesh(ITEM_ORIENTATION);
            List<BakedQuad> quads = new ArrayList<>();
            Set<Vector3fc> extents = new HashSet<>();
            boolean translucent = false;
            float[][] smooth = SmoothNormals.compute(mesh);
            float[][] wrapped = CurvedUV.compute(mesh, smooth);
            List<Face> list = mesh.faces();
            for (int f = 0; f < list.size(); f++) {
                Face face = list.get(f);
                for (FaceMaterial layer : faces.layers(dominant(face.normal()))) {
                    BakedQuad quad = bake(face, layer, smooth[f], wrapped[f]);
                    quads.add(quad);
                    translucent |= layer.layer() == ChunkSectionLayer.TRANSLUCENT;
                    for (int i = 0; i < 4; i++) extents.add(quad.position(i));
                }
            }
            return new ItemGeometry(List.copyOf(quads), extents.toArray(Vector3fc[]::new), translucent);
        });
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

    private static BakedQuad bake(Face face, FaceMaterial info, float[] smooth, float[] wrapped) {
        Direction dir = dominant(face.normal());
        TextureAtlasSprite sprite = info.sprite();
        Vector3f[] pos = new Vector3f[4];
        long[] uv = new long[4];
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
            pos[i] = new Vector3f(x, y, z);
            uv[i] = UVPair.pack(sprite.getU(clamp(u)), sprite.getV(clamp(v)));
        }
        if (smooth == null) {
            return new BakedQuad(pos[0], pos[1], pos[2], pos[3], uv[0], uv[1], uv[2], uv[3], info.tintIndex(), dir, sprite,
                    info.shade(), info.lightEmission(), BakedNormals.UNSPECIFIED, BakedColors.DEFAULT, info.ambientOcclusion());
        }
        // curved surface: light each corner by its smoothed normal instead of the whole facet by
        // its nearest axis, which would give visible bands; block AO is left out for the same reason
        int[] colors = new int[4];
        int[] normals = new int[4];
        for (int i = 0; i < 4; i++) {
            int k = Math.min(i, corners - 1);
            float nx = smooth[k * 3], ny = smooth[k * 3 + 1], nz = smooth[k * 3 + 2];
            colors[i] = gray(directionalShade(nx, ny, nz));
            normals[i] = BakedNormals.pack(nx, ny, nz);
        }
        FaceMaterial c = info.curved();
        return new BakedQuad(pos[0], pos[1], pos[2], pos[3], uv[0], uv[1], uv[2], uv[3], c.tintIndex(), dir, sprite,
                c.shade(), c.lightEmission(), BakedNormals.of(normals[0], normals[1], normals[2], normals[3]),
                BakedColors.of(colors[0], colors[1], colors[2], colors[3]), c.ambientOcclusion());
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
