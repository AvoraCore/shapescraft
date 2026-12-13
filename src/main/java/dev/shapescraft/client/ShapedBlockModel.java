package dev.shapescraft.client;

import com.mojang.serialization.MapCodec;
import dev.shapescraft.block.ShapedBlock;
import dev.shapescraft.item.ShapeData;
import java.util.List;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.client.model.loading.v1.CustomUnbakedBlockStateModel;
import net.fabricmc.fabric.api.renderer.v1.mesh.QuadEmitter;
import net.minecraft.client.renderer.block.model.BlockModelPart;
import net.minecraft.client.renderer.block.model.BlockStateModel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** Block model that builds its geometry from the block entity's shape and material. */
public final class ShapedBlockModel implements BlockStateModel {
    private static final Object NO_DATA = new Object();

    private record GeometryKey(ShapeData data, int orientation) {
    }

    private final TextureAtlasSprite fallbackParticle;

    private ShapedBlockModel(TextureAtlasSprite fallbackParticle) {
        this.fallbackParticle = fallbackParticle;
    }

    private static @Nullable ShapeData data(BlockAndTintGetter level, BlockPos pos, BlockState state) {
        if (!(state.getBlock() instanceof ShapedBlock)) return null;
        return level.getBlockEntityRenderData(pos) instanceof ShapeData data ? data : null;
    }

    @Override
    public void emitQuads(QuadEmitter emitter, BlockAndTintGetter level, BlockPos pos, BlockState state,
                          RandomSource random, Predicate<@Nullable Direction> cullTest) {
        ShapeData data = data(level, pos, state);
        if (data != null) ShapeQuads.part(data, ShapedBlock.orientation(state)).mesh().outputTo(emitter);
    }

    @Override
    public Object createGeometryKey(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random) {
        ShapeData data = data(level, pos, state);
        return data == null ? NO_DATA : new GeometryKey(data, ShapedBlock.orientation(state).index());
    }

    @Override
    public TextureAtlasSprite particleSprite(BlockAndTintGetter level, BlockPos pos, BlockState state) {
        ShapeData data = data(level, pos, state);
        return data != null ? MaterialFaces.of(data.material()).particle() : fallbackParticle;
    }

    @Override
    public void collectParts(RandomSource random, List<BlockModelPart> parts) {
    }

    @Override
    public TextureAtlasSprite particleIcon() {
        return fallbackParticle;
    }

    public record Unbaked() implements CustomUnbakedBlockStateModel {
        public static final MapCodec<Unbaked> CODEC = MapCodec.unit(new Unbaked());

        @Override
        public MapCodec<? extends CustomUnbakedBlockStateModel> codec() {
            return CODEC;
        }

        @Override
        public void resolveDependencies(ResolvableModel.Resolver resolver) {
        }

        @Override
        public BlockStateModel bake(ModelBaker baker) {
            MaterialFaces.clearCache();
            ShapeQuads.clearCache();
            return new ShapedBlockModel(baker.sprites().get(new Material(TextureAtlas.LOCATION_BLOCKS, MissingTextureAtlasSprite.getLocation()), () -> "shapescraft:shaped"));
        }
    }
}
