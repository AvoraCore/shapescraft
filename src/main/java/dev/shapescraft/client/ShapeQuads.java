package dev.shapescraft.client;

//? if neoforge && >=26.1.2 {
//?} else {
/*import dev.shapescraft.geom.CurvedUV;
*///?}
import dev.shapescraft.geom.Face;
import dev.shapescraft.geom.Mesh;
import dev.shapescraft.geom.Orientation;
//? if forge {
/*import dev.shapescraft.geom.SmoothNormals;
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
import net.minecraftforge.client.model.pipeline.QuadBakingVertexConsumer;

/^* Turns shape meshes into baked quads textured with a material, with caching. ^/
*///?} elif >=26.1.2 <26.3 {
/*import dev.shapescraft.geom.CurvedUV;
import dev.shapescraft.geom.SmoothNormals;
import dev.shapescraft.item.ShapeData;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.model.geom.builders.UVPair;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.SimpleModelWrapper;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.geometry.QuadCollection;
import net.minecraft.core.Direction;
import net.neoforged.neoforge.client.model.quad.BakedColors;
import net.neoforged.neoforge.client.model.quad.BakedNormals;
import org.joml.Vector3f;
import org.joml.Vector3fc;

/^* Turns shape meshes into baked quads textured with a material, with caching. ^/
*///?} elif fabric && >=26.3 {
/*import dev.shapescraft.geom.SmoothNormals;
import dev.shapescraft.item.ShapeData;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.fabric.api.client.renderer.v1.Renderer;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.MutableMesh;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadEmitter;
import net.fabricmc.fabric.api.util.TriState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.Direction;
import org.joml.Vector3f;
import org.joml.Vector3fc;

/^* Turns shape meshes into Fabric render meshes textured with a material, with caching. ^/
*///?} elif >=26.3 {
import dev.shapescraft.geom.CurvedUV;
import dev.shapescraft.geom.SmoothNormals;
import dev.shapescraft.item.ShapeData;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.model.geom.builders.UVPair;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.SimpleModelWrapper;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.geometry.ItemQuads;
import net.minecraft.client.resources.model.geometry.QuadCollection;
import net.minecraft.core.Direction;
import net.neoforged.neoforge.client.model.quad.BakedColors;
import net.neoforged.neoforge.client.model.quad.BakedNormals;
import org.joml.Vector3f;
import org.joml.Vector3fc;

/** Turns shape meshes into baked quads textured with a material, with caching. */
//?} elif >=1.21.6 <1.21.11 {
/*import dev.shapescraft.geom.SmoothNormals;
import dev.shapescraft.item.ShapeData;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BlockModelPart;
import net.minecraft.client.renderer.block.model.SimpleModelWrapper;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.QuadCollection;
import net.minecraft.core.Direction;
import net.neoforged.neoforge.client.model.pipeline.QuadBakingVertexConsumer;
import org.joml.Vector3f;

/^* Turns shape meshes into baked quads textured with a material, with caching. ^/
*///?} elif fabric && <1.21.4 {
/*import dev.shapescraft.geom.SmoothNormals;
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

/^* Turns shape meshes into Fabric render meshes textured with a material, with caching. ^/
*///?} elif fabric && <1.21.11 {
/*import dev.shapescraft.geom.SmoothNormals;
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

/^* Turns shape meshes into Fabric render meshes textured with a material, with caching. ^/
*///?} elif fabric {
/*import dev.shapescraft.geom.SmoothNormals;
import dev.shapescraft.item.ShapeData;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.fabric.api.renderer.v1.Renderer;
import net.fabricmc.fabric.api.renderer.v1.mesh.MutableMesh;
import net.fabricmc.fabric.api.renderer.v1.mesh.QuadEmitter;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.fabricmc.fabric.api.util.TriState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import org.joml.Vector3f;
import org.joml.Vector3fc;

/^* Turns shape meshes into Fabric render meshes textured with a material, with caching. ^/
*///?} elif <1.21.5 {
/*import dev.shapescraft.geom.SmoothNormals;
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

/^* Turns shape meshes into baked quads textured with a material, with caching. ^/
*///?} elif <1.21.11 {
/*import dev.shapescraft.geom.SmoothNormals;
import dev.shapescraft.item.ShapeData;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BlockModelPart;
import net.minecraft.client.renderer.block.model.SimpleModelWrapper;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.QuadCollection;
import net.minecraft.core.Direction;
import net.neoforged.neoforge.client.model.pipeline.QuadBakingVertexConsumer;
import org.joml.Vector3f;

/^* Turns shape meshes into baked quads textured with a material, with caching. ^/
*///?} else {
/*import dev.shapescraft.geom.SmoothNormals;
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

/^* Turns shape meshes into baked quads textured with a material, with caching. ^/
*///?}
public final class ShapeQuads {
    public static final Orientation ITEM_ORIENTATION = new Orientation(Direction.EAST, false);
    private static final int MAX_CACHE = 8192;
    private static final float EPS = 1e-4f;

    private record PartKey(ShapeData data, int orientation) {
    }

    //? if >=26.1.2 <26.3 {
    /*public record ItemGeometry(List<BakedQuad> quads, Vector3fc[] extents) {
    }

    private static final Map<PartKey, BlockStateModelPart> PARTS = new ConcurrentHashMap<>();
    private static final Map<ShapeData, ItemGeometry> ITEMS = new ConcurrentHashMap<>();
    *///?} elif fabric && >=26.3 {
    /*/^* The quads of one piece, plus the material flags (translucent, animated) they add up to. ^/
    public record Geometry(net.fabricmc.fabric.api.client.renderer.v1.mesh.Mesh mesh, int materialFlags, Vector3fc[] extents) {
    }

    private static final Map<PartKey, Geometry> PARTS = new ConcurrentHashMap<>();
    private static final Map<ShapeData, Geometry> ITEMS = new ConcurrentHashMap<>();
    *///?} elif >=26.3 {
    public record ItemGeometry(ItemQuads quads, Vector3fc[] extents) {
    }

    private static final Map<PartKey, BlockStateModelPart> PARTS = new ConcurrentHashMap<>();
    private static final Map<ShapeData, ItemGeometry> ITEMS = new ConcurrentHashMap<>();
    //?} elif fabric && <1.21.4 {
    /*private record MaterialKey(RenderType layer, boolean shade, boolean ao) {
    }

    private static final Map<PartKey, net.fabricmc.fabric.api.renderer.v1.mesh.Mesh> BLOCKS = new ConcurrentHashMap<>();
    private static final Map<ShapeData, net.fabricmc.fabric.api.renderer.v1.mesh.Mesh> ITEMS = new ConcurrentHashMap<>();
    private static final Map<MaterialKey, RenderMaterial> MATERIALS = new ConcurrentHashMap<>();
    *///?} elif fabric && <1.21.11 {
    /*/^* The quads of one piece, plus whether any of them is translucent. ^/
    public record Geometry(net.fabricmc.fabric.api.renderer.v1.mesh.Mesh mesh, boolean translucent, Vector3f[] extents) {
    }

    private static final Map<PartKey, Geometry> PARTS = new ConcurrentHashMap<>();
    private static final Map<ShapeData, Geometry> ITEMS = new ConcurrentHashMap<>();
    *///?} elif fabric {
    /*/^* The quads of one piece, plus whether any of them is translucent. ^/
    public record Geometry(net.fabricmc.fabric.api.renderer.v1.mesh.Mesh mesh, boolean translucent, Vector3fc[] extents) {
    }

    private static final Map<PartKey, Geometry> PARTS = new ConcurrentHashMap<>();
    private static final Map<ShapeData, Geometry> ITEMS = new ConcurrentHashMap<>();
    *///?} elif <1.21.5 {
    /*/^* Item quads plus whether any of them needs translucent rendering. ^/
    public record ItemGeometry(List<BakedQuad> quads, boolean translucent) {
    }

    private static final Map<PartKey, Map<RenderType, LayerQuads>> BLOCKS = new ConcurrentHashMap<>();
    private static final Map<ShapeData, ItemGeometry> ITEMS = new ConcurrentHashMap<>();
    *///?} elif <1.21.11 {
    /*/^* Item quads plus whether any of them needs translucent rendering. ^/
    public record ItemGeometry(List<BakedQuad> quads, Vector3f[] extents, boolean translucent) {
    }

    private static final Map<PartKey, List<BlockModelPart>> PARTS = new ConcurrentHashMap<>();
    private static final Map<ShapeData, ItemGeometry> ITEMS = new ConcurrentHashMap<>();
    *///?} else {
    /*/^* Item quads plus whether any of them needs translucent rendering. ^/
    public record ItemGeometry(List<BakedQuad> quads, Vector3fc[] extents, boolean translucent) {
    }

    private static final Map<PartKey, List<BlockModelPart>> PARTS = new ConcurrentHashMap<>();
    private static final Map<ShapeData, ItemGeometry> ITEMS = new ConcurrentHashMap<>();
    *///?}

    private ShapeQuads() {
    }

    public static void clearCache() {
        //? if >=26.1.2 <26.3 {
        /*PARTS.clear();
        ITEMS.clear();
        CURVED.clear();
    }

    public static BlockStateModelPart part(ShapeData data, Orientation orientation) {
        if (PARTS.size() > MAX_CACHE) PARTS.clear();
        return PARTS.computeIfAbsent(new PartKey(data, orientation.index()), key -> {
            MaterialFaces faces = MaterialFaces.of(data.material());
            QuadCollection.Builder builder = new QuadCollection.Builder();
            Mesh mesh = data.shape().mesh(orientation);
            float[][] smooth = SmoothNormals.compute(mesh);
            float[][] wrapped = CurvedUV.compute(mesh, smooth);
            List<Face> list = mesh.faces();
            for (int f = 0; f < list.size(); f++) {
                Face face = list.get(f);
                Direction cull = cullDirection(face);
                for (BakedQuad.MaterialInfo layer : faces.layers(dominant(face.normal()))) {
                    BakedQuad quad = bake(face, layer, smooth[f], wrapped[f]);
                    if (cull != null) builder.addCulledFace(cull, quad);
                    else builder.addUnculledFace(quad);
                }
            }
            return new SimpleModelWrapper(builder.build(), true, faces.particle());
        });
    }

    public static ItemGeometry item(ShapeData data) {
        if (ITEMS.size() > MAX_CACHE) ITEMS.clear();
        return ITEMS.computeIfAbsent(data, d -> {
            MaterialFaces faces = MaterialFaces.of(d.material());
            Mesh mesh = d.shape().mesh(ITEM_ORIENTATION);
            List<BakedQuad> quads = new ArrayList<>();
            Set<Vector3fc> extents = new HashSet<>();
            float[][] smooth = SmoothNormals.compute(mesh);
            float[][] wrapped = CurvedUV.compute(mesh, smooth);
            List<Face> list = mesh.faces();
            for (int f = 0; f < list.size(); f++) {
                Face face = list.get(f);
                for (BakedQuad.MaterialInfo layer : faces.layers(dominant(face.normal()))) {
                    BakedQuad quad = bake(face, layer, smooth[f], wrapped[f]);
                    quads.add(quad);
                    for (int i = 0; i < 4; i++) extents.add(quad.position(i));
                }
            }
            return new ItemGeometry(List.copyOf(quads), extents.toArray(Vector3fc[]::new));
        });
        *///?} elif fabric && >=26.3 {
        /*PARTS.clear();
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
        Set<Vector3fc> extents = item ? new HashSet<>() : null;
        int flags = 0;
        float[][] smooth = SmoothNormals.compute(mesh);
        float[][] wrapped = CurvedUV.compute(mesh, smooth);
        List<Face> list = mesh.faces();
        for (int f = 0; f < list.size(); f++) {
            Face face = list.get(f);
            Direction cull = item ? null : cullDirection(face);
            for (BakedQuad.MaterialInfo layer : faces.layers(dominant(face.normal()))) {
                emit(emitter, face, layer, smooth[f], wrapped[f], cull);
                flags |= layer.flags();
            }
            if (extents != null) {
                for (int i = 0; i < face.corners(); i++) extents.add(new Vector3f(face.x(i), face.y(i), face.z(i)));
            }
        }
        Vector3fc[] ext = extents == null ? new Vector3fc[0] : extents.toArray(Vector3fc[]::new);
        return new Geometry(out.immutableCopy(), flags, ext);
        *///?} elif >=26.3 {
        PARTS.clear();
        ITEMS.clear();
        CURVED.clear();
    }

    public static BlockStateModelPart part(ShapeData data, Orientation orientation) {
        if (PARTS.size() > MAX_CACHE) PARTS.clear();
        return PARTS.computeIfAbsent(new PartKey(data, orientation.index()), key -> {
            MaterialFaces faces = MaterialFaces.of(data.material());
            QuadCollection.Builder builder = new QuadCollection.Builder();
            Mesh mesh = data.shape().mesh(orientation);
            float[][] smooth = SmoothNormals.compute(mesh);
            float[][] wrapped = CurvedUV.compute(mesh, smooth);
            List<Face> list = mesh.faces();
            for (int f = 0; f < list.size(); f++) {
                Face face = list.get(f);
                Direction cull = cullDirection(face);
                for (BakedQuad.MaterialInfo layer : faces.layers(dominant(face.normal()))) {
                    BakedQuad quad = bake(face, layer, smooth[f], wrapped[f]);
                    if (cull != null) builder.addCulledFace(cull, quad);
                    else builder.addUnculledFace(quad);
                }
            }
            return new SimpleModelWrapper(builder.build(), true, faces.particle());
        });
    }

    public static ItemGeometry item(ShapeData data) {
        if (ITEMS.size() > MAX_CACHE) ITEMS.clear();
        return ITEMS.computeIfAbsent(data, d -> {
            MaterialFaces faces = MaterialFaces.of(d.material());
            Mesh mesh = d.shape().mesh(ITEM_ORIENTATION);
            List<BakedQuad> quads = new ArrayList<>();
            Set<Vector3fc> extents = new HashSet<>();
            float[][] smooth = SmoothNormals.compute(mesh);
            float[][] wrapped = CurvedUV.compute(mesh, smooth);
            List<Face> list = mesh.faces();
            for (int f = 0; f < list.size(); f++) {
                Face face = list.get(f);
                for (BakedQuad.MaterialInfo layer : faces.layers(dominant(face.normal()))) {
                    BakedQuad quad = bake(face, layer, smooth[f], wrapped[f]);
                    quads.add(quad);
                    for (int i = 0; i < 4; i++) extents.add(quad.position(i));
                }
            }
            return new ItemGeometry(ItemQuads.split(quads), extents.toArray(Vector3fc[]::new));
        });
        //?} elif >=1.21.6 <1.21.11 {
        /*PARTS.clear();
        ITEMS.clear();
    }

    /^* One model part per render layer the material uses, e.g. solid dirt plus a cutout grass overlay. ^/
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
                    BakedQuad quad = bake(face, layer, smooth[f], wrapped[f], false, null);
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
            Set<Vector3f> extents = new HashSet<>();
            boolean translucent = false;
            float[][] smooth = SmoothNormals.compute(mesh);
            float[][] wrapped = CurvedUV.compute(mesh, smooth);
            List<Face> list = mesh.faces();
            for (int f = 0; f < list.size(); f++) {
                Face face = list.get(f);
                for (FaceMaterial layer : faces.layers(dominant(face.normal()))) {
                    quads.add(bake(face, layer, smooth[f], wrapped[f], true, extents));
                    translucent |= layer.layer() == ChunkSectionLayer.TRANSLUCENT;
                }
            }
            return new ItemGeometry(List.copyOf(quads), extents.toArray(Vector3f[]::new), translucent);
        });
        *///?} elif fabric && <1.21.4 {
        /*BLOCKS.clear();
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

    /^* The mesh of a placed piece, e.g. solid dirt plus a cutout grass overlay. ^/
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
        *///?} elif fabric && <1.21.11 {
        /*PARTS.clear();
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
        *///?} elif fabric {
        /*PARTS.clear();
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
        Set<Vector3fc> extents = item ? new HashSet<>() : null;
        boolean translucent = false;
        float[][] smooth = SmoothNormals.compute(mesh);
        float[][] wrapped = CurvedUV.compute(mesh, smooth);
        List<Face> list = mesh.faces();
        for (int f = 0; f < list.size(); f++) {
            Face face = list.get(f);
            Direction cull = item ? null : cullDirection(face);
            for (FaceMaterial layer : faces.layers(dominant(face.normal()))) {
                emit(emitter, face, layer, smooth[f], wrapped[f], cull);
                translucent |= layer.layer() == ChunkSectionLayer.TRANSLUCENT;
            }
            if (extents != null) {
                for (int i = 0; i < face.corners(); i++) extents.add(new Vector3f(face.x(i), face.y(i), face.z(i)));
            }
        }
        Vector3fc[] ext = extents == null ? new Vector3fc[0] : extents.toArray(Vector3fc[]::new);
        return new Geometry(out.immutableCopy(), translucent, ext);
        *///?} elif <1.21.5 {
        /*BLOCKS.clear();
        ITEMS.clear();
    }

    /^* The quads of one render layer, split by the side they get culled against ({@code null} = never culled). ^/
    public record LayerQuads(Map<Direction, List<BakedQuad>> culled, List<BakedQuad> unculled) {
        public List<BakedQuad> get(Direction side) {
            return side == null ? unculled : culled.getOrDefault(side, List.of());
        }
    }

    /^* The quads per render layer the material uses, e.g. solid dirt plus a cutout grass overlay. ^/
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
        *///?} elif <1.21.11 {
        /*PARTS.clear();
        ITEMS.clear();
    }

    /^* One model part per render layer the material uses, e.g. solid dirt plus a cutout grass overlay. ^/
    public static List<BlockModelPart> parts(ShapeData data, Orientation orientation) {
        if (PARTS.size() > MAX_CACHE) PARTS.clear();
        return PARTS.computeIfAbsent(new PartKey(data, orientation.index()), key -> {
            MaterialFaces faces = MaterialFaces.of(data.material());
            Map<RenderType, QuadCollection.Builder> builders = new LinkedHashMap<>();
            Mesh mesh = data.shape().mesh(orientation);
            float[][] smooth = SmoothNormals.compute(mesh);
            float[][] wrapped = CurvedUV.compute(mesh, smooth);
            List<Face> list = mesh.faces();
            for (int f = 0; f < list.size(); f++) {
                Face face = list.get(f);
                Direction cull = cullDirection(face);
                for (FaceMaterial layer : faces.layers(dominant(face.normal()))) {
                    BakedQuad quad = bake(face, layer, smooth[f], wrapped[f], false, null);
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
            Set<Vector3f> extents = new HashSet<>();
            boolean translucent = false;
            float[][] smooth = SmoothNormals.compute(mesh);
            float[][] wrapped = CurvedUV.compute(mesh, smooth);
            List<Face> list = mesh.faces();
            for (int f = 0; f < list.size(); f++) {
                Face face = list.get(f);
                for (FaceMaterial layer : faces.layers(dominant(face.normal()))) {
                    quads.add(bake(face, layer, smooth[f], wrapped[f], true, extents));
                    translucent |= layer.layer() == RenderType.translucent();
                }
            }
            return new ItemGeometry(List.copyOf(quads), extents.toArray(Vector3f[]::new), translucent);
        });
        *///?} else {
        /*PARTS.clear();
        ITEMS.clear();
    }

    /^* One model part per render layer the material uses, e.g. solid dirt plus a cutout grass overlay. ^/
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
        *///?}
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

    //? if forge {
    /*/^*
     * Bakes one face. On curved surfaces each corner gets its smoothed normal; block quads
     * also carry the matching brightness in their vertex colour (with direction shading and
     * block AO switched off), while item quads keep shading on so the item lighting reads the
     * smoothed normals instead.
     ^/
    private static BakedQuad bake(Face face, FaceMaterial info, float[] smooth, float[] wrapped, boolean item) {
        Direction dir = dominant(face.normal());
        TextureAtlasSprite sprite = info.sprite();
        boolean curvedBlock = smooth != null && !item;
        FaceMaterial m = curvedBlock ? info.curved() : info;
        QuadBakingVertexConsumer.Buffered out = new QuadBakingVertexConsumer.Buffered();
        out.setTintIndex(m.tintIndex());
        out.setDirection(dir);
        out.setSprite(sprite);
        out.setShade(m.shade());
        out.setHasAmbientOcclusion(m.ambientOcclusion());
        float[] n = face.normal();
        float nl = (float) Math.sqrt(n[0] * n[0] + n[1] * n[1] + n[2] * n[2]);
    *///?} elif fabric && >=26.3 {
/*
    /^*
     * Emits one face. On curved surfaces each corner is lit by its smoothed normal instead of the
     * whole facet by its nearest axis, which would give visible bands; direction shading and block
     * AO are left out there for the same reason.
     ^/
    private static void emit(QuadEmitter out, Face face, BakedQuad.MaterialInfo info, float[] smooth, float[] wrapped,
                             Direction cull) {
        Direction dir = dominant(face.normal());
        TextureAtlasSprite sprite = info.sprite();
        float[] n = face.normal();
        float nl = (float) Math.sqrt(n[0] * n[0] + n[1] * n[1] + n[2] * n[2]);
    *///?} elif >=26.1.2 {
    private static BakedQuad bake(Face face, BakedQuad.MaterialInfo info, float[] smooth, float[] wrapped) {
        Direction dir = dominant(face.normal());
        TextureAtlasSprite sprite = info.sprite();
        Vector3f[] pos = new Vector3f[4];
        long[] uv = new long[4];
    //?} elif fabric && <1.21.4 {
    /*/^*
     * Emits one face. On curved surfaces each corner gets its smoothed normal; block quads
     * also carry the matching brightness in their vertex colour (with direction shading and
     * block AO switched off), while item quads keep shading on so the item lighting reads the
     * smoothed normals instead.
     ^/
    private static void emit(QuadEmitter out, Face face, FaceMaterial info, float[] smooth, float[] wrapped,
                             boolean item, Direction cull) {
        Direction dir = dominant(face.normal());
        TextureAtlasSprite sprite = info.sprite();
        boolean curvedBlock = smooth != null && !item;
        FaceMaterial m = curvedBlock ? info.curved() : info;
        float[] n = face.normal();
        float nl = (float) Math.sqrt(n[0] * n[0] + n[1] * n[1] + n[2] * n[2]);
    *///?} elif fabric {
/*
    /^*
     * Emits one face. On curved surfaces each corner is lit by its smoothed normal instead of the
     * whole facet by its nearest axis, which would give visible bands; direction shading and block
     * AO are left out there for the same reason.
     ^/
    private static void emit(QuadEmitter out, Face face, FaceMaterial info, float[] smooth, float[] wrapped,
                             Direction cull) {
        Direction dir = dominant(face.normal());
        TextureAtlasSprite sprite = info.sprite();
        float[] n = face.normal();
        float nl = (float) Math.sqrt(n[0] * n[0] + n[1] * n[1] + n[2] * n[2]);
    *///?} elif <1.21.3 {
    /*/^*
     * Bakes one face. On curved surfaces each corner gets its smoothed normal; block quads
     * also carry the matching brightness in their vertex colour (with direction shading and
     * block AO switched off), while item quads keep shading on so the item lighting reads the
     * smoothed normals instead.
     ^/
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
        out.setHasAmbientOcclusion(m.ambientOcclusion());
        float[] n = face.normal();
        float nl = (float) Math.sqrt(n[0] * n[0] + n[1] * n[1] + n[2] * n[2]);
    *///?} elif <1.21.5 {
    /*/^*
     * Bakes one face. On curved surfaces each corner gets its smoothed normal; block quads
     * also carry the matching brightness in their vertex colour (with direction shading and
     * block AO switched off), while item quads keep shading on so the item lighting reads the
     * smoothed normals instead.
     ^/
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
    *///?} elif <1.21.11 {
    /*/^*
     * Bakes one face. On curved surfaces each corner gets its smoothed normal; block quads
     * also carry the matching brightness in their vertex colour (with direction shading and
     * block AO switched off), while item quads keep shading on so the item lighting reads the
     * smoothed normals instead.
     ^/
    private static BakedQuad bake(Face face, FaceMaterial info, float[] smooth, float[] wrapped, boolean item, Set<Vector3f> extents) {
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
    *///?} else {
    /*private static BakedQuad bake(Face face, FaceMaterial info, float[] smooth, float[] wrapped) {
        Direction dir = dominant(face.normal());
        TextureAtlasSprite sprite = info.sprite();
        Vector3f[] pos = new Vector3f[4];
        long[] uv = new long[4];
    *///?}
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
            //? if forge {
            /*float nx, ny, nz;
            if (smooth != null) {
                nx = smooth[k * 3]; ny = smooth[k * 3 + 1]; nz = smooth[k * 3 + 2];
            } else {
                nx = n[0] / nl; ny = n[1] / nl; nz = n[2] / nl;
            }
            int color = curvedBlock ? gray(directionalShade(nx, ny, nz)) : 0xFFFFFFFF;
            out.vertex(x, y, z).color(color).uv(sprite.getU0() + (sprite.getU1() - sprite.getU0()) * clamp(u), sprite.getV0() + (sprite.getV1() - sprite.getV0()) * clamp(v)).normal(nx, ny, nz).endVertex();
        }
        return out.getQuad();
            *///?} elif <1.21.1 {
            /*float nx, ny, nz;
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
            *///?} elif >=26.1.2 <26.3 {
            /*pos[i] = new Vector3f(x, y, z);
            uv[i] = UVPair.pack(sprite.getU(clamp(u)), sprite.getV(clamp(v)));
        }
        if (smooth == null) {
            return new BakedQuad(pos[0], pos[1], pos[2], pos[3], uv[0], uv[1], uv[2], uv[3], dir, info);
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
        return new BakedQuad(pos[0], pos[1], pos[2], pos[3], uv[0], uv[1], uv[2], uv[3], dir, curved(info),
                BakedNormals.of(normals[0], normals[1], normals[2], normals[3]),
                BakedColors.of(colors[0], colors[1], colors[2], colors[3]));
    }

    private static final Map<BakedQuad.MaterialInfo, BakedQuad.MaterialInfo> CURVED = new ConcurrentHashMap<>();

    /^* The same material, unshaded by direction and without block AO; the quad carries its own shading. ^/
    private static BakedQuad.MaterialInfo curved(BakedQuad.MaterialInfo info) {
        return CURVED.computeIfAbsent(info, i -> new BakedQuad.MaterialInfo(i.sprite(), i.layer(), i.itemRenderType(),
                i.tintIndex(), false, i.lightEmission(), false));
            *///?} elif fabric && >=26.3 {
            /*out.pos(i, x, y, z);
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
        out.chunkLayer(info.layer());
        out.itemRenderType(info.itemRenderType());
        out.itemGlintRenderType(info.itemGlintRenderType());
        out.itemGlintSpecialRenderType(info.itemGlintSpecialRenderType());
        out.tintIndex(info.tintIndex());
        out.animated((info.flags() & BakedQuad.FLAG_ANIMATED) != 0);
        out.emissive(info.lightEmission() >= 15);
        if (smooth != null) {
            out.shadeDirectionOverride(Direction.UP);
            out.ambientOcclusion(TriState.FALSE);
        } else {
            out.shadeDirectionOverride(info.shadeDirectionOverride());
            out.ambientOcclusion(TriState.DEFAULT);
        }
        out.emit();
            *///?} elif >=26.3 {
            pos[i] = new Vector3f(x, y, z);
            uv[i] = UVPair.pack(sprite.getU(clamp(u)), sprite.getV(clamp(v)));
        }
        if (smooth == null) {
            return new BakedQuad(pos[0], pos[1], pos[2], pos[3], uv[0], uv[1], uv[2], uv[3], dir, info);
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
        return new BakedQuad(pos[0], pos[1], pos[2], pos[3], uv[0], uv[1], uv[2], uv[3], dir, curved(info),
                BakedNormals.of(normals[0], normals[1], normals[2], normals[3]),
                BakedColors.of(colors[0], colors[1], colors[2], colors[3]));
    }

    private static final Map<BakedQuad.MaterialInfo, BakedQuad.MaterialInfo> CURVED = new ConcurrentHashMap<>();

    /** The same material, unshaded by direction and without block AO; the quad carries its own shading. */
    private static BakedQuad.MaterialInfo curved(BakedQuad.MaterialInfo info) {
        return CURVED.computeIfAbsent(info, i -> new BakedQuad.MaterialInfo(i.sprite(), i.layer(), i.itemRenderType(),
                i.itemGlintRenderType(), i.itemGlintSpecialRenderType(), i.tintIndex(), Direction.UP, i.lightEmission(), false));
            //?} elif fabric && <1.21.4 {
            /*float nx, ny, nz;
            if (smooth != null) {
                nx = smooth[k * 3]; ny = smooth[k * 3 + 1]; nz = smooth[k * 3 + 2];
            } else {
                nx = n[0] / nl; ny = n[1] / nl; nz = n[2] / nl;
            }
            int color = curvedBlock ? gray(directionalShade(nx, ny, nz)) : 0xFFFFFFFF;
            out.pos(i, x, y, z);
            out.color(i, color);
            out.uv(i, sprite.getU(clamp(u)), sprite.getV(clamp(v)));
            out.normal(i, nx, ny, nz);
        }
        out.nominalFace(dir);
        out.cullFace(cull);
        out.colorIndex(m.tintIndex());
        out.material(material(m));
        out.emit();
            *///?} elif fabric && <1.21.11 {
            /*out.pos(i, x, y, z);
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
            *///?} elif fabric {
            /*out.pos(i, x, y, z);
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
        out.renderLayer(info.layer());
        out.tintIndex(info.tintIndex());
        out.emissive(info.lightEmission() >= 15);
        if (smooth != null) {
            out.diffuseShade(false);
            out.ambientOcclusion(TriState.FALSE);
        } else {
            out.diffuseShade(info.shade());
            out.ambientOcclusion(info.ambientOcclusion() ? TriState.DEFAULT : TriState.FALSE);
        }
        out.emit();
            *///?} elif <1.21.5 {
            /*float nx, ny, nz;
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
            *///?} elif <1.21.11 {
            /*float nx, ny, nz;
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
            if (extents != null) extents.add(new Vector3f(x, y, z));
        }
        return out.bakeQuad();
            *///?} else {
            /*pos[i] = new Vector3f(x, y, z);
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
            *///?}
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
