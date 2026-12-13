package dev.shapescraft.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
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
                    break;
                }
            }
            if (found == null) {
                for (BlockStateModelPart part : parts) {
                    for (BakedQuad quad : part.getQuads(null)) {
                        if (quad.direction() == dir) {
                            found = quad.materialInfo();
                            break;
                        }
                    }
                    if (found != null) break;
                }
            }
            sides[dir.get3DDataValue()] = found;
            layers.add(collectLayers(parts, dir));
            if (any == null) any = found;
        }
        if (any == null) {
            for (BlockStateModelPart part : parts) {
                List<BakedQuad> all = part.getQuads(null);
                if (!all.isEmpty()) {
                    any = all.getFirst().materialInfo();
                    break;
                }
            }
        }
        if (any == null) {
            any = BakedQuad.MaterialInfo.of(particle, particle.sprite().transparency(), -1, null, 0, true);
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
    private static List<BakedQuad.MaterialInfo> collectLayers(List<BlockStateModelPart> parts, Direction dir) {
        List<BakedQuad.MaterialInfo> out = new ArrayList<>();
        for (BlockStateModelPart part : parts) {
            for (BakedQuad quad : part.getQuads(dir)) {
                BakedQuad.MaterialInfo info = quad.materialInfo();
                if (!out.contains(info) && out.size() < MAX_LAYERS) out.add(info);
            }
        }
        return out;
    }

    public List<BakedQuad.MaterialInfo> layers(Direction dir) {
        return layers.get(dir.get3DDataValue());
    }

    public BakedQuad.MaterialInfo side(Direction dir) {
        return sides[dir.get3DDataValue()];
    }

    public Material.Baked particle() {
        return particle;
    }
}
