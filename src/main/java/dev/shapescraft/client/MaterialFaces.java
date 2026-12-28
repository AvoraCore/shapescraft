package dev.shapescraft.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.Minecraft;
//? if forge {
/*import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.model.data.ModelData;
*///?} elif >=26.1.2 {
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
//?} elif fabric && <1.21.5 {
/*import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
*///?} elif <1.21.5 {
/*import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;
*///?} elif fabric && <1.21.11 {
/*import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BlockModelPart;
import net.minecraft.client.renderer.block.model.BlockStateModel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
*///?} elif fabric {
/*import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BlockModelPart;
import net.minecraft.client.renderer.block.model.BlockStateModel;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
*///?} elif <1.21.6 {
/*import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BlockModelPart;
import net.minecraft.client.renderer.block.model.BlockStateModel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.EmptyBlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
*///?} else {
/*import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BlockModelPart;
import net.minecraft.client.renderer.block.model.BlockStateModel;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.EmptyBlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
*///?}

/**
 * The texture, render layer and tint of each side of a material block, looked up once
 * from the material's own baked model.
 */
public final class MaterialFaces {
    private static final Map<BlockState, MaterialFaces> CACHE = new ConcurrentHashMap<>();

    private static final int MAX_LAYERS = 3;
    //? if forge {
    /*private static final long SEED = 42L;

    private final FaceMaterial[] sides = new FaceMaterial[6];
    /^* Every texture layer of each side, e.g. dirt plus the tinted grass edge of a grass block. ^/
    private final List<List<FaceMaterial>> layers = new ArrayList<>();
    private final TextureAtlasSprite particle;

    private MaterialFaces(BlockState state) {
        BakedModel model = Minecraft.getInstance().getModelManager().getBlockModelShaper().getBlockModel(state);
        List<RenderType> renderTypes = List.copyOf(model.getRenderTypes(state, RandomSource.create(SEED), ModelData.EMPTY).asList());
        this.particle = model.getParticleIcon(ModelData.EMPTY);

        FaceMaterial any = null;
        for (Direction dir : Direction.values()) {
            FaceMaterial found = null;
            for (RenderType type : renderTypes) {
                List<BakedQuad> culled = quads(model, state, dir, type);
                if (!culled.isEmpty()) {
                    found = FaceMaterial.of(culled.get(0), type);
    *///?} elif fabric && >=26.3 {
/*
    private final BakedQuad.MaterialInfo[] sides = new BakedQuad.MaterialInfo[6];
    /^* Every texture layer of each side, e.g. dirt plus the tinted grass edge of a grass block. ^/
    private final List<List<BakedQuad.MaterialInfo>> layers = new ArrayList<>();
    private final Material.Baked particle;

    private MaterialFaces(BlockState state) {
        BlockStateModel model = Minecraft.getInstance().getModelManager().getBlockStateModelSet().get(state);
        List<BlockStateModelPart> parts = new ArrayList<>();
        model.collectParts(RandomSource.create(42L), parts);
        this.particle = model.particleMaterial();

        BakedQuad.MaterialInfo any = null;
        for (Direction dir : Direction.values()) {
            BakedQuad.MaterialInfo found = null;
            for (BlockStateModelPart part : parts) {
                List<BakedQuad> culled = part.getQuads(dir);
                if (!culled.isEmpty()) {
                    found = culled.getFirst().materialInfo();
    *///?} elif >=26.1.2 {

    private final BakedQuad.MaterialInfo[] sides = new BakedQuad.MaterialInfo[6];
    /** Every texture layer of each side, e.g. dirt plus the tinted grass edge of a grass block. */
    private final List<List<BakedQuad.MaterialInfo>> layers = new ArrayList<>();
    private final Material.Baked particle;

    private MaterialFaces(BlockState state) {
        BlockStateModel model = Minecraft.getInstance().getModelManager().getBlockStateModelSet().get(state);
        List<BlockStateModelPart> parts = new ArrayList<>();
        model.collectParts(BlockAndTintGetter.EMPTY, BlockPos.ZERO, state, RandomSource.create(42L), parts);
        this.particle = model.particleMaterial();

        BakedQuad.MaterialInfo any = null;
        for (Direction dir : Direction.values()) {
            BakedQuad.MaterialInfo found = null;
            for (BlockStateModelPart part : parts) {
                List<BakedQuad> culled = part.getQuads(dir);
                if (!culled.isEmpty()) {
                    found = culled.getFirst().materialInfo();
    //?} elif fabric && <1.21.4 {
    /*private static final long SEED = 42L;

    private final FaceMaterial[] sides = new FaceMaterial[6];
    /^* Every texture layer of each side, e.g. dirt plus the tinted grass edge of a grass block. ^/
    private final List<List<FaceMaterial>> layers = new ArrayList<>();
    private final TextureAtlasSprite particle;

    private MaterialFaces(BlockState state) {
        BakedModel model = Minecraft.getInstance().getModelManager().getBlockModelShaper().getBlockModel(state);
        List<RenderType> renderTypes = List.of(ItemBlockRenderTypes.getChunkRenderType(state));
        this.particle = model.getParticleIcon();

        FaceMaterial any = null;
        for (Direction dir : Direction.values()) {
            FaceMaterial found = null;
            for (RenderType type : renderTypes) {
                List<BakedQuad> culled = quads(model, state, dir, type);
                if (!culled.isEmpty()) {
                    found = FaceMaterial.of(culled.get(0), type);
    *///?} elif fabric && <1.21.5 {
    /*private static final long SEED = 42L;

    private final FaceMaterial[] sides = new FaceMaterial[6];
    /^* Every texture layer of each side, e.g. dirt plus the tinted grass edge of a grass block. ^/
    private final List<List<FaceMaterial>> layers = new ArrayList<>();
    private final TextureAtlasSprite particle;

    private MaterialFaces(BlockState state) {
        BakedModel model = Minecraft.getInstance().getModelManager().getBlockModelShaper().getBlockModel(state);
        List<RenderType> renderTypes = List.of(ItemBlockRenderTypes.getChunkRenderType(state));
        this.particle = model.getParticleIcon();

        FaceMaterial any = null;
        for (Direction dir : Direction.values()) {
            FaceMaterial found = null;
            for (RenderType type : renderTypes) {
                List<BakedQuad> culled = quads(model, state, dir, type);
                if (!culled.isEmpty()) {
                    found = FaceMaterial.of(culled.getFirst(), type, model.useAmbientOcclusion());
    *///?} elif fabric {
/*
    private final FaceMaterial[] sides = new FaceMaterial[6];
    /^* Every texture layer of each side, e.g. dirt plus the tinted grass edge of a grass block. ^/
    private final List<List<FaceMaterial>> layers = new ArrayList<>();
    private final TextureAtlasSprite particle;

    private MaterialFaces(BlockState state) {
        BlockStateModel model = Minecraft.getInstance().getModelManager().getBlockModelShaper().getBlockModel(state);
        List<BlockModelPart> parts = new ArrayList<>();
        model.collectParts(RandomSource.create(42L), parts);
        this.particle = model.particleIcon();

        FaceMaterial any = null;
        for (Direction dir : Direction.values()) {
            FaceMaterial found = null;
            for (BlockModelPart part : parts) {
                List<BakedQuad> culled = part.getQuads(dir);
                if (!culled.isEmpty()) {
                    found = FaceMaterial.of(culled.getFirst(), ItemBlockRenderTypes.getChunkRenderType(state), part.useAmbientOcclusion());
    *///?} elif <1.21.5 {
    /*private static final long SEED = 42L;

    private final FaceMaterial[] sides = new FaceMaterial[6];
    /^* Every texture layer of each side, e.g. dirt plus the tinted grass edge of a grass block. ^/
    private final List<List<FaceMaterial>> layers = new ArrayList<>();
    private final TextureAtlasSprite particle;

    private MaterialFaces(BlockState state) {
        BakedModel model = Minecraft.getInstance().getModelManager().getBlockModelShaper().getBlockModel(state);
        List<RenderType> renderTypes = List.copyOf(model.getRenderTypes(state, RandomSource.create(SEED), ModelData.EMPTY).asList());
        this.particle = model.getParticleIcon(ModelData.EMPTY);

        FaceMaterial any = null;
        for (Direction dir : Direction.values()) {
            FaceMaterial found = null;
            for (RenderType type : renderTypes) {
                List<BakedQuad> culled = quads(model, state, dir, type);
                if (!culled.isEmpty()) {
                    found = FaceMaterial.of(culled.getFirst(), type);
    *///?} else {
/*
    private final FaceMaterial[] sides = new FaceMaterial[6];
    /^* Every texture layer of each side, e.g. dirt plus the tinted grass edge of a grass block. ^/
    private final List<List<FaceMaterial>> layers = new ArrayList<>();
    private final TextureAtlasSprite particle;

    private MaterialFaces(BlockState state) {
        BlockStateModel model = Minecraft.getInstance().getModelManager().getBlockModelShaper().getBlockModel(state);
        List<BlockModelPart> parts = new ArrayList<>();
        model.collectParts(EmptyBlockAndTintGetter.INSTANCE, BlockPos.ZERO, state, RandomSource.create(42L), parts);
        this.particle = model.particleIcon();

        FaceMaterial any = null;
        for (Direction dir : Direction.values()) {
            FaceMaterial found = null;
            for (BlockModelPart part : parts) {
                List<BakedQuad> culled = part.getQuads(dir);
                if (!culled.isEmpty()) {
                    found = FaceMaterial.of(culled.getFirst(), part.getRenderType(state));
    *///?}
                    break;
                }
            }
            if (found == null) {
                //? if >=26.1.2 {
                for (BlockStateModelPart part : parts) {
                    for (BakedQuad quad : part.getQuads(null)) {
                        if (quad.direction() == dir) {
                            found = quad.materialInfo();
                //?} elif fabric && >=1.21.5 {
                /*for (BlockModelPart part : parts) {
                    for (BakedQuad quad : part.getQuads(null)) {
                        if (quad.direction() == dir) {
                            found = FaceMaterial.of(quad, ItemBlockRenderTypes.getChunkRenderType(state), part.useAmbientOcclusion());
                *///?} elif >=1.21.5 {
                /*for (BlockModelPart part : parts) {
                    for (BakedQuad quad : part.getQuads(null)) {
                        if (quad.direction() == dir) {
                            found = FaceMaterial.of(quad, part.getRenderType(state));
                *///?} elif fabric && >=1.21.4 {
                /*for (RenderType type : renderTypes) {
                    for (BakedQuad quad : quads(model, state, null, type)) {
                        if (quad.getDirection() == dir) {
                            found = FaceMaterial.of(quad, type, model.useAmbientOcclusion());
                *///?} else {
                /*for (RenderType type : renderTypes) {
                    for (BakedQuad quad : quads(model, state, null, type)) {
                        if (quad.getDirection() == dir) {
                            found = FaceMaterial.of(quad, type);
                *///?}
                            break;
                        }
                    }
                    if (found != null) break;
                }
            }
            sides[dir.get3DDataValue()] = found;
            //? if <1.21.5 {
            /*layers.add(collectLayers(model, renderTypes, state, dir));
            *///?} elif <26.1.2 {
            /*layers.add(collectLayers(parts, state, dir));
            *///?} else {
            layers.add(collectLayers(parts, dir));
            //?}
            if (any == null) any = found;
        }
        if (any == null) {
            //? if >=26.1.2 {
            for (BlockStateModelPart part : parts) {
                List<BakedQuad> all = part.getQuads(null);
                if (!all.isEmpty()) {
                    any = all.getFirst().materialInfo();
            //?} elif fabric && >=1.21.5 {
            /*for (BlockModelPart part : parts) {
                List<BakedQuad> all = part.getQuads(null);
                if (!all.isEmpty()) {
                    any = FaceMaterial.of(all.getFirst(), ItemBlockRenderTypes.getChunkRenderType(state), part.useAmbientOcclusion());
            *///?} elif >=1.21.5 {
            /*for (BlockModelPart part : parts) {
                List<BakedQuad> all = part.getQuads(null);
                if (!all.isEmpty()) {
                    any = FaceMaterial.of(all.getFirst(), part.getRenderType(state));
            *///?} elif neoforge {
            /*for (RenderType type : renderTypes) {
                List<BakedQuad> all = quads(model, state, null, type);
                if (!all.isEmpty()) {
                    any = FaceMaterial.of(all.getFirst(), type);
            *///?} elif <1.21.4 {
            /*for (RenderType type : renderTypes) {
                List<BakedQuad> all = quads(model, state, null, type);
                if (!all.isEmpty()) {
                    any = FaceMaterial.of(all.get(0), type);
            *///?} else {
            /*for (RenderType type : renderTypes) {
                List<BakedQuad> all = quads(model, state, null, type);
                if (!all.isEmpty()) {
                    any = FaceMaterial.of(all.getFirst(), type, model.useAmbientOcclusion());
            *///?}
                    break;
                }
            }
        }
        if (any == null) {
            //? if <1.21.6 {
            /*RenderType layer = ItemBlockRenderTypes.getChunkRenderType(state);
            any = new FaceMaterial(particle, layer, -1, true, 0, true);
            *///?} elif <26.1.2 {
            /*ChunkSectionLayer layer = ItemBlockRenderTypes.getChunkRenderType(state);
            any = new FaceMaterial(particle, layer, -1, true, 0, true);
            *///?} elif <26.3 {
            /*any = BakedQuad.MaterialInfo.of(particle, particle.sprite().transparency(), -1, true, 0, true);
            *///?} elif fabric {
            /*any = BakedQuad.MaterialInfo.of(particle, particle.sprite().transparency(), -1, null, 0);
            *///?} else {
            any = BakedQuad.MaterialInfo.of(particle, particle.sprite().transparency(), -1, null, 0, true);
            //?}
        }
        for (int i = 0; i < 6; i++) {
            if (sides[i] == null) sides[i] = any;
            if (layers.get(i).isEmpty()) layers.set(i, List.of(sides[i]));
        }
    //? if >=1.21.5 {
    //?} elif fabric {
    /*}

    private static List<BakedQuad> quads(BakedModel model, BlockState state, Direction dir, RenderType type) {
        return model.getQuads(state, dir, RandomSource.create(SEED));
    *///?} else {
    /*}

    private static List<BakedQuad> quads(BakedModel model, BlockState state, Direction dir, RenderType type) {
        return model.getQuads(state, dir, RandomSource.create(SEED), ModelData.EMPTY, type);
    *///?}
    }

    public static MaterialFaces of(BlockState state) {
        return CACHE.computeIfAbsent(state, MaterialFaces::new);
    }

    public static void clearCache() {
        CACHE.clear();
    }

    /** The full-face quads a material draws on one side, in drawing order, without repeats. */
    //? if >=26.1.2 {
    private static List<BakedQuad.MaterialInfo> collectLayers(List<BlockStateModelPart> parts, Direction dir) {
        List<BakedQuad.MaterialInfo> out = new ArrayList<>();
        for (BlockStateModelPart part : parts) {
            for (BakedQuad quad : part.getQuads(dir)) {
                BakedQuad.MaterialInfo info = quad.materialInfo();
    //?} elif fabric && >=1.21.11 {
    /*private static List<FaceMaterial> collectLayers(List<BlockModelPart> parts, BlockState state, Direction dir) {
        List<FaceMaterial> out = new ArrayList<>();
        for (BlockModelPart part : parts) {
            ChunkSectionLayer layer = ItemBlockRenderTypes.getChunkRenderType(state);
            for (BakedQuad quad : part.getQuads(dir)) {
                FaceMaterial info = FaceMaterial.of(quad, layer, part.useAmbientOcclusion());
    *///?} elif >=1.21.6 {
    /*private static List<FaceMaterial> collectLayers(List<BlockModelPart> parts, BlockState state, Direction dir) {
        List<FaceMaterial> out = new ArrayList<>();
        for (BlockModelPart part : parts) {
            ChunkSectionLayer layer = part.getRenderType(state);
            for (BakedQuad quad : part.getQuads(dir)) {
                FaceMaterial info = FaceMaterial.of(quad, layer);
    *///?} elif fabric && >=1.21.5 {
    /*private static List<FaceMaterial> collectLayers(List<BlockModelPart> parts, BlockState state, Direction dir) {
        List<FaceMaterial> out = new ArrayList<>();
        for (BlockModelPart part : parts) {
            RenderType layer = ItemBlockRenderTypes.getChunkRenderType(state);
            for (BakedQuad quad : part.getQuads(dir)) {
                FaceMaterial info = FaceMaterial.of(quad, layer, part.useAmbientOcclusion());
    *///?} elif >=1.21.5 {
    /*private static List<FaceMaterial> collectLayers(List<BlockModelPart> parts, BlockState state, Direction dir) {
        List<FaceMaterial> out = new ArrayList<>();
        for (BlockModelPart part : parts) {
            RenderType layer = part.getRenderType(state);
            for (BakedQuad quad : part.getQuads(dir)) {
                FaceMaterial info = FaceMaterial.of(quad, layer);
    *///?} elif fabric && >=1.21.4 {
    /*private static List<FaceMaterial> collectLayers(BakedModel model, List<RenderType> renderTypes, BlockState state, Direction dir) {
        List<FaceMaterial> out = new ArrayList<>();
        for (RenderType type : renderTypes) {
            for (BakedQuad quad : quads(model, state, dir, type)) {
                FaceMaterial info = FaceMaterial.of(quad, type, model.useAmbientOcclusion());
    *///?} else {
    /*private static List<FaceMaterial> collectLayers(BakedModel model, List<RenderType> renderTypes, BlockState state, Direction dir) {
        List<FaceMaterial> out = new ArrayList<>();
        for (RenderType type : renderTypes) {
            for (BakedQuad quad : quads(model, state, dir, type)) {
                FaceMaterial info = FaceMaterial.of(quad, type);
    *///?}
                if (!out.contains(info) && out.size() < MAX_LAYERS) out.add(info);
            }
        }
        return out;
    }

    //? if <26.1.2 {
    /*public List<FaceMaterial> layers(Direction dir) {
    *///?} else {
    public List<BakedQuad.MaterialInfo> layers(Direction dir) {
    //?}
        return layers.get(dir.get3DDataValue());
    }

    //? if <26.1.2 {
    /*public FaceMaterial side(Direction dir) {
    *///?} else {
    public BakedQuad.MaterialInfo side(Direction dir) {
    //?}
        return sides[dir.get3DDataValue()];
    }

    //? if <26.1.2 {
    /*public TextureAtlasSprite particle() {
    *///?} else {
    public Material.Baked particle() {
    //?}
        return particle;
    }
}
