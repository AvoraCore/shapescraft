package dev.shapescraft.client;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import dev.shapescraft.block.ShapedBlock;
import dev.shapescraft.item.ShapeData;
import java.util.List;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.client.model.loading.v1.UnbakedModelDeserializer;
import net.fabricmc.fabric.api.renderer.v1.mesh.QuadEmitter;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.block.model.TextureSlots;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** Block model that builds its geometry from the block entity's shape and material. */
public final class ShapedBlockModel implements BakedModel {
    private final TextureAtlasSprite particle;

    private ShapedBlockModel(TextureAtlasSprite particle) {
        this.particle = particle;
    }

    @Override
    public boolean isVanillaAdapter() {
        return false;
    }

    @Override
    public void emitBlockQuads(QuadEmitter emitter, BlockAndTintGetter level, BlockState state, BlockPos pos,
                               Supplier<RandomSource> random, Predicate<@Nullable Direction> cullTest) {
        if (!(state.getBlock() instanceof ShapedBlock)) return;
        if (!(level.getBlockEntityRenderData(pos) instanceof ShapeData data)) return;
        ShapeQuads.part(data, ShapedBlock.orientation(state)).mesh().outputTo(emitter);
    }

    @Override
    public void emitItemQuads(QuadEmitter emitter, Supplier<RandomSource> random) {
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource rand) {
        return List.of();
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
    public TextureAtlasSprite getParticleIcon() {
        return particle;
    }

    @Override
    public ItemTransforms getTransforms() {
        return ItemTransforms.NO_TRANSFORMS;
    }

    public static final class Geometry implements UnbakedModel {
        @Override
        public void resolveDependencies(Resolver resolver) {
        }

        @Override
        public BakedModel bake(TextureSlots slots, ModelBaker baker, ModelState state, boolean ambientOcclusion,
                               boolean blockLight, ItemTransforms transforms) {
            MaterialFaces.clearCache();
            ShapeQuads.clearCache();
            return new ShapedBlockModel(baker.sprites().get(new Material(TextureAtlas.LOCATION_BLOCKS,
                    ResourceLocation.withDefaultNamespace("block/oak_planks"))));
        }
    }

    public static final class Deserializer implements UnbakedModelDeserializer {
        public static final Deserializer INSTANCE = new Deserializer();

        private Deserializer() {
        }

        @Override
        public UnbakedModel deserialize(JsonObject json, JsonDeserializationContext context) {
            return new Geometry();
        }
    }
}
