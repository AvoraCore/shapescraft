package dev.shapescraft.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BlockModelPart;
import net.minecraft.client.renderer.block.model.BlockStateModel;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The texture, render layer and tint of each side of a material block, looked up once
 * from the material's own baked model.
 */
public final class MaterialFaces {
    private static final Map<BlockState, MaterialFaces> CACHE = new ConcurrentHashMap<>();

    private static final int MAX_LAYERS = 3;

    private final FaceMaterial[] sides = new FaceMaterial[6];
    /** Every texture layer of each side, e.g. dirt plus the tinted grass edge of a grass block. */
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
                    break;
                }
            }
            if (found == null) {
                for (BlockModelPart part : parts) {
                    for (BakedQuad quad : part.getQuads(null)) {
                        if (quad.direction() == dir) {
                            found = FaceMaterial.of(quad, ItemBlockRenderTypes.getChunkRenderType(state), part.useAmbientOcclusion());
                            break;
                        }
                    }
                    if (found != null) break;
                }
            }
            sides[dir.get3DDataValue()] = found;
            layers.add(collectLayers(parts, state, dir));
            if (any == null) any = found;
        }
        if (any == null) {
            for (BlockModelPart part : parts) {
                List<BakedQuad> all = part.getQuads(null);
                if (!all.isEmpty()) {
                    any = FaceMaterial.of(all.getFirst(), ItemBlockRenderTypes.getChunkRenderType(state), part.useAmbientOcclusion());
                    break;
                }
            }
        }
        if (any == null) {
            ChunkSectionLayer layer = ItemBlockRenderTypes.getChunkRenderType(state);
            any = new FaceMaterial(particle, layer, -1, true, 0, true);
        }
        for (int i = 0; i < 6; i++) {
            if (sides[i] == null) sides[i] = any;
            if (layers.get(i).isEmpty()) layers.set(i, List.of(sides[i]));
        }
    }

    public static MaterialFaces of(BlockState state) {
        return CACHE.computeIfAbsent(state, MaterialFaces::new);
    }

    public static void clearCache() {
        CACHE.clear();
    }

    /** The full-face quads a material draws on one side, in drawing order, without repeats. */
    private static List<FaceMaterial> collectLayers(List<BlockModelPart> parts, BlockState state, Direction dir) {
        List<FaceMaterial> out = new ArrayList<>();
        for (BlockModelPart part : parts) {
            ChunkSectionLayer layer = ItemBlockRenderTypes.getChunkRenderType(state);
            for (BakedQuad quad : part.getQuads(dir)) {
                FaceMaterial info = FaceMaterial.of(quad, layer, part.useAmbientOcclusion());
                if (!out.contains(info) && out.size() < MAX_LAYERS) out.add(info);
            }
        }
        return out;
    }

    public List<FaceMaterial> layers(Direction dir) {
        return layers.get(dir.get3DDataValue());
    }

    public FaceMaterial side(Direction dir) {
        return sides[dir.get3DDataValue()];
    }

    public TextureAtlasSprite particle() {
        return particle;
    }
}
