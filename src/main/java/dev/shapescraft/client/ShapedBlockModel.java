package dev.shapescraft.client;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import dev.shapescraft.block.ShapedBlock;
import dev.shapescraft.block.ShapedBlockEntity;
import dev.shapescraft.item.ShapeData;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BakedOverrides;
import net.minecraft.client.renderer.block.model.ItemOverride;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.ChunkRenderTypeSet;
import net.neoforged.neoforge.client.model.IDynamicBakedModel;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.geometry.IGeometryBakingContext;
import net.neoforged.neoforge.client.model.geometry.IGeometryLoader;
import net.neoforged.neoforge.client.model.geometry.IUnbakedGeometry;
import org.jetbrains.annotations.Nullable;

/**
 * Block and item model that builds its geometry from the shape and material: for blocks
 * from the block entity's model data, for items from the stack (through the item overrides).
 */
public final class ShapedBlockModel implements IDynamicBakedModel {
    private final TextureAtlasSprite fallbackParticle;
    private final ItemTransforms transforms;
    private final BakedOverrides overrides;

    private ShapedBlockModel(TextureAtlasSprite fallbackParticle, ItemTransforms transforms) {
        this.fallbackParticle = fallbackParticle;
        this.transforms = transforms;
        this.overrides = new ShapedItemModel.Overrides(transforms);
    }

    private static Map<RenderType, ShapeQuads.LayerQuads> geometry(@Nullable BlockState state, ModelData extraData) {
        ShapeData data = extraData.get(ShapedBlockEntity.SHAPE_PROPERTY);
        if (data == null || state == null || !(state.getBlock() instanceof ShapedBlock)) return Map.of();
        return ShapeQuads.block(data, ShapedBlock.orientation(state));
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource rand,
                                    ModelData extraData, @Nullable RenderType renderType) {
        Map<RenderType, ShapeQuads.LayerQuads> geometry = geometry(state, extraData);
        if (geometry.isEmpty()) return List.of();
        if (renderType != null) {
            ShapeQuads.LayerQuads layer = geometry.get(renderType);
            return layer == null ? List.of() : layer.get(side);
        }
        List<BakedQuad> all = new ArrayList<>();
        geometry.values().forEach(layer -> all.addAll(layer.get(side)));
        return all;
    }

    @Override
    public ChunkRenderTypeSet getRenderTypes(BlockState state, RandomSource rand, ModelData data) {
        Map<RenderType, ShapeQuads.LayerQuads> geometry = geometry(state, data);
        return geometry.isEmpty() ? ChunkRenderTypeSet.none() : ChunkRenderTypeSet.of(geometry.keySet());
    }

    @Override
    public TextureAtlasSprite getParticleIcon(ModelData data) {
        ShapeData shape = data.get(ShapedBlockEntity.SHAPE_PROPERTY);
        return shape != null ? MaterialFaces.of(shape.material()).particle() : fallbackParticle;
    }

    @Override
    public boolean useAmbientOcclusion() {
        return true;
    }

    @Override
    public boolean isGui3d() {
        return true;
    }

    @Override
    public boolean usesBlockLight() {
        return true;
    }

    @Override
    public boolean isCustomRenderer() {
        return false;
    }

    @Override
    public TextureAtlasSprite getParticleIcon() {
        return fallbackParticle;
    }

    @Override
    public ItemTransforms getTransforms() {
        return transforms;
    }

    @Override
    public BakedOverrides overrides() {
        return overrides;
    }

    public static final class Geometry implements IUnbakedGeometry<Geometry> {
        @Override
        public BakedModel bake(IGeometryBakingContext context, ModelBaker baker, Function<Material, TextureAtlasSprite> spriteGetter,
                               ModelState modelState, List<ItemOverride> overrides) {
            TextureAtlasSprite particle = spriteGetter.apply(context.getMaterial("particle"));
            return new ShapedBlockModel(particle, context.getTransforms());
        }
    }

    public static final class Loader implements IGeometryLoader<Geometry> {
        public static final Loader INSTANCE = new Loader();

        private Loader() {
        }

        @Override
        public Geometry read(JsonObject json, JsonDeserializationContext context) {
            return new Geometry();
        }
    }
}
