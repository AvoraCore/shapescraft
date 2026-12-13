package dev.shapescraft.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;

/**
 * The texture, render layer and tint of each side of a material block, looked up once
 * from the material's own baked model.
 */
public final class MaterialFaces {
    private static final Map<BlockState, MaterialFaces> CACHE = new ConcurrentHashMap<>();

    private static final int MAX_LAYERS = 3;
    private static final long SEED = 42L;

    private final FaceMaterial[] sides = new FaceMaterial[6];
    /** Every texture layer of each side, e.g. dirt plus the tinted grass edge of a grass block. */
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
                    break;
                }
            }
            if (found == null) {
                for (RenderType type : renderTypes) {
                    for (BakedQuad quad : quads(model, state, null, type)) {
                        if (quad.getDirection() == dir) {
                            found = FaceMaterial.of(quad, type);
                            break;
                        }
                    }
                    if (found != null) break;
                }
            }
            sides[dir.get3DDataValue()] = found;
            layers.add(collectLayers(model, renderTypes, state, dir));
            if (any == null) any = found;
        }
        if (any == null) {
            for (RenderType type : renderTypes) {
                List<BakedQuad> all = quads(model, state, null, type);
                if (!all.isEmpty()) {
                    any = FaceMaterial.of(all.getFirst(), type);
                    break;
                }
            }
        }
        if (any == null) {
            RenderType layer = ItemBlockRenderTypes.getChunkRenderType(state);
            any = new FaceMaterial(particle, layer, -1, true, 0, true);
        }
        for (int i = 0; i < 6; i++) {
            if (sides[i] == null) sides[i] = any;
            if (layers.get(i).isEmpty()) layers.set(i, List.of(sides[i]));
        }
    }

    private static List<BakedQuad> quads(BakedModel model, BlockState state, Direction dir, RenderType type) {
        return model.getQuads(state, dir, RandomSource.create(SEED), ModelData.EMPTY, type);
    }

    public static MaterialFaces of(BlockState state) {
        return CACHE.computeIfAbsent(state, MaterialFaces::new);
    }

    public static void clearCache() {
        CACHE.clear();
    }

    /** The full-face quads a material draws on one side, in drawing order, without repeats. */
    private static List<FaceMaterial> collectLayers(BakedModel model, List<RenderType> renderTypes, BlockState state, Direction dir) {
        List<FaceMaterial> out = new ArrayList<>();
        for (RenderType type : renderTypes) {
            for (BakedQuad quad : quads(model, state, dir, type)) {
                FaceMaterial info = FaceMaterial.of(quad, type);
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
