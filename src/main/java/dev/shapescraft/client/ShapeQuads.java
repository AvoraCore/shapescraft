package dev.shapescraft.client;

import dev.shapescraft.geom.CurvedUV;
import dev.shapescraft.geom.Face;
import dev.shapescraft.geom.Mesh;
import dev.shapescraft.geom.Orientation;
import dev.shapescraft.geom.SmoothNormals;
import dev.shapescraft.item.ShapeData;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.neoforged.neoforge.client.model.pipeline.QuadBakingVertexConsumer;

/** Turns shape meshes into baked quads textured with a material, with caching. */
public final class ShapeQuads {
    public static final Orientation ITEM_ORIENTATION = new Orientation(Direction.EAST, false);
    private static final int MAX_CACHE = 8192;
    private static final float EPS = 1e-4f;

    private record PartKey(ShapeData data, int orientation) {
    }

    /** Item quads plus whether any of them needs translucent rendering. */
    public record ItemGeometry(List<BakedQuad> quads, boolean translucent) {
    }

    private static final Map<PartKey, Map<RenderType, LayerQuads>> BLOCKS = new ConcurrentHashMap<>();
    private static final Map<ShapeData, ItemGeometry> ITEMS = new ConcurrentHashMap<>();

    private ShapeQuads() {
    }

    public static void clearCache() {
        BLOCKS.clear();
        ITEMS.clear();
    }

    /** The quads of one render layer, split by the side they get culled against ({@code null} = never culled). */
    public record LayerQuads(Map<Direction, List<BakedQuad>> culled, List<BakedQuad> unculled) {
        public List<BakedQuad> get(Direction side) {
            return side == null ? unculled : culled.getOrDefault(side, List.of());
        }
    }

    /** The quads per render layer the material uses, e.g. solid dirt plus a cutout grass overlay. */
    public static Map<RenderType, LayerQuads> block(ShapeData data, Orientation orientation) {
        if (BLOCKS.size() > MAX_CACHE) BLOCKS.clear();
        return BLOCKS.computeIfAbsent(new PartKey(data, orientation.index()), key -> {
            MaterialFaces faces = MaterialFaces.of(data.material());
            Map<RenderType, Map<Direction, List<BakedQuad>>> culled = new LinkedHashMap<>();
            Map<RenderType, List<BakedQuad>> unculled = new LinkedHashMap<>();
            Mesh mesh = data.shape().mesh(orientation);
            float[][] smooth = SmoothNormals.compute(mesh);
            float[][] wrapped = CurvedUV.compute(mesh, smooth);
            List<Face> list = mesh.faces();
            for (int f = 0; f < list.size(); f++) {
                Face face = list.get(f);
                Direction cull = cullDirection(face);
                for (FaceMaterial layer : faces.layers(dominant(face.normal()))) {
                    BakedQuad quad = bake(face, layer, smooth[f], wrapped[f], false);
                    Map<Direction, List<BakedQuad>> sides = culled.computeIfAbsent(layer.layer(), l -> new EnumMap<>(Direction.class));
                    List<BakedQuad> plain = unculled.computeIfAbsent(layer.layer(), l -> new ArrayList<>());
                    if (cull != null) sides.computeIfAbsent(cull, d -> new ArrayList<>()).add(quad);
                    else plain.add(quad);
                }
            }
            Map<RenderType, LayerQuads> out = new LinkedHashMap<>();
            culled.forEach((layer, sides) -> {
                Map<Direction, List<BakedQuad>> frozen = new EnumMap<>(Direction.class);
                sides.forEach((dir, quads) -> frozen.put(dir, List.copyOf(quads)));
                out.put(layer, new LayerQuads(frozen, List.copyOf(unculled.get(layer))));
            });
            return out;
        });
    }

    public static ItemGeometry item(ShapeData data) {
        if (ITEMS.size() > MAX_CACHE) ITEMS.clear();
        return ITEMS.computeIfAbsent(data, d -> {
            MaterialFaces faces = MaterialFaces.of(d.material());
            Mesh mesh = d.shape().mesh(ITEM_ORIENTATION);
            List<BakedQuad> quads = new ArrayList<>();
            boolean translucent = false;
            float[][] smooth = SmoothNormals.compute(mesh);
            float[][] wrapped = CurvedUV.compute(mesh, smooth);
            List<Face> list = mesh.faces();
            for (int f = 0; f < list.size(); f++) {
                Face face = list.get(f);
                for (FaceMaterial layer : faces.layers(dominant(face.normal()))) {
                    quads.add(bake(face, layer, smooth[f], wrapped[f], true));
                    translucent |= layer.layer() == RenderType.translucent();
                }
            }
            return new ItemGeometry(List.copyOf(quads), translucent);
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

    /**
     * Bakes one face. On curved surfaces each corner gets its smoothed normal; block quads
     * also carry the matching brightness in their vertex colour (with direction shading and
     * block AO switched off), while item quads keep shading on so the item lighting reads the
     * smoothed normals instead.
     */
    private static BakedQuad bake(Face face, FaceMaterial info, float[] smooth, float[] wrapped, boolean item) {
        Direction dir = dominant(face.normal());
        TextureAtlasSprite sprite = info.sprite();
        boolean curvedBlock = smooth != null && !item;
        FaceMaterial m = curvedBlock ? info.curved() : info;
        QuadBakingVertexConsumer out = new QuadBakingVertexConsumer();
        out.setTintIndex(m.tintIndex());
        out.setDirection(dir);
        out.setSprite(sprite);
        out.setShade(m.shade());
        out.setLightEmission(m.lightEmission());
        out.setHasAmbientOcclusion(m.ambientOcclusion());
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
            out.addVertex(x, y, z);
            out.setColor(color);
            out.setUv(sprite.getU(clamp(u)), sprite.getV(clamp(v)));
            out.setNormal(nx, ny, nz);
        }
        return out.bakeQuad();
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
